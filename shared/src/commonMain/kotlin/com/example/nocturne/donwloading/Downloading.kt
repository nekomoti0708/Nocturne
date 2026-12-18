package com.example.nocturne.donwloading

import io.ktor.client.HttpClient
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.decodeURLQueryComponent
import io.ktor.util.encodeBase64
import io.ktor.utils.io.readUTF8Line
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

const val FASTAPI_PORT = 8976

/**
 * ダウンロード進行状況を表すデータモデル
 */
@Serializable
data class DownloadProgress(
    val status: String = "idle",       // "idle", "updating", "downloading", "finished", "error"
    val progress: Float = 0f,          // 0.0f .. 1.0f
    val speed: String = "",
    val filename: String = "",
    val errorMessage: String = ""
)

/**
 * 入力されたパス（SAF Content URI、相対パス、絶対パス等）を解析し、
 * Termuxで直接利用可能な正規化された絶対POSIXパスを生成する
 */
fun formatPosixPath(path: String): String {
    if (path.isBlank() || path == "null") {
        return "/storage/emulated/0/Download"
    }

    // 1. URLデコード (%3A -> :, %2F -> / など)
    val decoded = try {
        path.decodeURLQueryComponent().substringBefore("?")
    } catch (_: Exception) {
        path.substringBefore("?")
    }

    // 2. SAF Content URI の場合、実際の相対パス部を抽出
    val rawPath = if (decoded.startsWith("content://")) {
        when {
            decoded.contains("primary:") -> decoded.substringAfterLast("primary:")
            decoded.contains("raw:") -> decoded.substringAfterLast("raw:")
            else -> decoded.substringAfterLast("/")
        }
    } else {
        decoded
    }

    // 3. パスのトリミングと絶対POSIXパスへの整形
    val trimmed = rawPath.trim('/')
    val posixPath = when {
        trimmed.startsWith("storage/emulated/0") -> "/$trimmed"
        trimmed.startsWith("sdcard") -> "/storage/emulated/0/" + trimmed.removePrefix("sdcard").trimStart('/')
        trimmed.startsWith("data/data/com.termux") -> "/$trimmed"
        else -> "/storage/emulated/0/$trimmed"
    }

    return posixPath.trimEnd('/')
}

/**
 * Ktor HTTP Client を使って Termux 内の FastAPI SSE から進捗を受信する関数
 */
suspend fun listenToSseProgress(
    serverUrl: String = "http://127.0.0.1:$FASTAPI_PORT/events",
    onProgressUpdate: (DownloadProgress) -> Unit
) {
    withContext(Dispatchers.IO) {
        val client = HttpClient()
        val json = Json { ignoreUnknownKeys = true }
        try {
            client.prepareGet(serverUrl).execute { response ->
                val channel = response.bodyAsChannel()
                while (!channel.isClosedForRead) {
                    val line = channel.readUTF8Line() ?: break
                    if (line.startsWith("data:")) {
                        val jsonText = line.removePrefix("data:").trim()
                        if (jsonText.isNotEmpty()) {
                            try {
                                val progressObj = json.decodeFromString<DownloadProgress>(jsonText)
                                withContext(Dispatchers.Main) {
                                    onProgressUpdate(progressObj)
                                }
                            } catch (_: Exception) {
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            throw e
        } finally {
            client.close()
        }
    }
}

/**
 * Termux で python -c から FastAPI + yt-dlp + SSE を起動するためのコマンド文字列を生成
 * SyntaxErrorを防ぐためBase64エンコードで安全に実行
 * FFmpegでの動画・音声結合(postprocess)完了後にfinishedイベントを発行
 */
fun buildFastApiPythonCommand(
    youtubeUrl: String,
    saveDir: String,
    extraArgs: String = ""
): String {
    val posixDir = formatPosixPath(saveDir)
    val escapedUrl = youtubeUrl.replace("\"", "\\\"")
    val escapedDir = posixDir.replace("\"", "\\\"")
    val parsedExtraArgs = if (extraArgs.isNotBlank()) {
        extraArgs.split(" ").filter { it.isNotBlank() }
            .joinToString(", ") { "\"${it.replace("\"", "\\\"")}\"" }
    } else ""

    val pyCode = """
import sys, json, asyncio, threading, os, re
try:
    import uvicorn, fastapi, yt_dlp
    from fastapi.responses import StreamingResponse
except Exception as e:
    sys.exit(1)

app = fastapi.FastAPI()
queue = asyncio.Queue()
loop = None

def push_event(data):
    if loop and not loop.is_closed():
        asyncio.run_coroutine_threadsafe(queue.put(data), loop)

async def auto_shutdown():
    await asyncio.sleep(0.5)
    os._exit(0)

def progress_hook(d):
    if d.get('status') == 'downloading':
        total = d.get('total_bytes') or d.get('total_bytes_estimate') or 1
        downloaded = d.get('downloaded_bytes', 0)
        p = min(0.99, max(0.0, downloaded / float(total)))
        speed = d.get('_speed_str', '').strip()
        fn = d.get('filename', '')
        push_event({"status": "downloading", "progress": p, "speed": speed, "filename": fn})

def postprocessor_hook(d):
    if d.get('status') == 'finished':
        fn = d.get('info_dict', {}).get('_filename', '')
        push_event({"status": "finished", "progress": 1.0, "filename": fn})

@app.get("/events")
async def events():
    async def event_generator():
        while True:
            data = await queue.get()
            yield f"data: {json.dumps(data)}\n\n"
            if data.get("status") in ["finished", "error"]:
                asyncio.create_task(auto_shutdown())
                break
    return StreamingResponse(event_generator(), media_type="text/event-stream")

def run_dl():
    save_dir = "$escapedDir"
    os.makedirs(save_dir, exist_ok=True)
    ydl_opts = {
        'outtmpl': os.path.join(save_dir, '%(title)s.%(ext)s'),
        'windowsfilenames': False,
        'progress_hooks': [progress_hook],
        'postprocessor_hooks': [postprocessor_hook],
    }
    try:
        with yt_dlp.YoutubeDL(ydl_opts) as ydl:
            ydl.download(["$escapedUrl"]${if (parsedExtraArgs.isNotEmpty()) ", $parsedExtraArgs" else ""})
    except Exception as e:
        clean_err = re.sub(r'\x1b\[[0-9;]*m', '', str(e))
        push_event({"status": "error", "errorMessage": clean_err})

@app.on_event("startup")
def startup():
    global loop
    loop = asyncio.get_running_loop()
    threading.Thread(target=run_dl, daemon=True).start()

uvicorn.run(app, host="127.0.0.1", port=$FASTAPI_PORT, log_level="error")
""".trimIndent()

    val base64Code = pyCode.encodeToByteArray().encodeBase64()

    return "python -c \"import base64; exec(base64.b64decode('$base64Code').decode('utf-8'))\""
}
