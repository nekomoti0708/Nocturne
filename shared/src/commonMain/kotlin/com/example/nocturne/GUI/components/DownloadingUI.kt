package com.example.nocturne.GUI.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.nocturne.GUI.icons.Download
import com.example.nocturne.GUI.icons.Folder2
import com.example.nocturne.GUI.icons.Icons
import com.example.nocturne.MediaItem
import com.example.nocturne.MusicMediaList
import com.example.nocturne.TermuxLauncher
import com.example.nocturne.donwloading.DownloadProgress
import com.example.nocturne.donwloading.buildFastApiPythonCommand
import com.example.nocturne.donwloading.listenToSseProgress
import com.example.nocturne.rememberTermuxLauncher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class FolderOption(val displayName: String, val fullPath: String)

/**
 * UIの開閉にかかわらずバックグラウンドでダウンロード処理と進行状況を保持するStateクラス
 */
class DownloadState(private val termuxLauncher: TermuxLauncher) {
    var statusState by mutableStateOf("idle") // "idle", "updating", "server", "downloading", "finished", "error"
    var statusText by mutableStateOf("")
    var progressValue by mutableFloatStateOf(0f)
    var speedText by mutableStateOf("")

    private var downloadJob: Job? = null

    fun startDownload(
        url: String,
        savePath: String,
        extraArgs: String,
        scope: CoroutineScope,
        onDownloadComplete: (() -> Unit)? = null
    ) {
        if (url.isBlank() || savePath.isBlank() || statusState == "downloading") return

        downloadJob?.cancel()
        downloadJob = scope.launch {
            progressValue = 0f
            speedText = ""
            statusText = ""

            // 1. pip で yt-dlp / fastapi / uvicorn の更新確認
            statusState = "updating"
            termuxLauncher.runBashCommand("pip install -U yt-dlp fastapi uvicorn", inBackground = true)
            delay(3000L)

            // 2. Base64エンコード済みの python -c で FastAPI サーバーをバックグラウンド起動
            statusState = "server"
            val cmd = buildFastApiPythonCommand(url, savePath, extraArgs)
            termuxLauncher.runBashCommand(cmd, inBackground = true)

            // 3. サーバー起動待機後、SSE 受信開始
            statusState = "downloading"
            var connected = false
            var lastException: Exception? = null

            for (attempt in 1..10) {
                delay(1000L)
                try {
                    listenToSseProgress { pObj: DownloadProgress ->
                        connected = true
                        progressValue = pObj.progress
                        speedText = pObj.speed
                        if (pObj.status == "downloading") {
                            statusState = "downloading"
                        } else if (pObj.status == "finished") {
                            statusState = "finished"
                            progressValue = 1.0f
                            onDownloadComplete?.invoke()
                        } else if (pObj.status == "error") {
                            statusState = "error"
                            statusText = pObj.errorMessage.ifEmpty { "ダウンロードエラーが発生しました" }
                        }
                    }
                    if (connected) break
                } catch (e: Exception) {
                    lastException = e
                }
            }

            if (!connected && statusState != "finished" && statusState != "error") {
                statusState = "error"
                statusText = lastException?.message ?: "Termuxサーバーとの通信に失敗しました"
            }
        }
    }
}

/**
 * DownloadState を保持・生成する Composable 関数
 */
@Composable
fun rememberDownloadState(): DownloadState {
    val termuxLauncher = rememberTermuxLauncher()
    return remember { DownloadState(termuxLauncher) }
}

/**
 * ダウンロードボタン アイコンコンポーネント
 */
@Composable
fun DownloadingMediaButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    FilledTonalIconButton(
        modifier = modifier
            .padding(12.dp)
            .padding(top = 35.dp)
            .size(40.dp),
        onClick = onClick,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Icon(
            imageVector = Icons.Download,
            contentDescription = "ダウンロード",
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * メディアダウンロード カードUIパネルコンポーネント
 */
@Composable
fun DownloadingMediaCard(
    url: String = "",
    path: String = "",
    mediaFiles: MusicMediaList? = null,
    downloadState: DownloadState = rememberDownloadState(),
    onDownloadComplete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var isFolderMenuExpanded by remember { mutableStateOf(false) }

    // 入力状態
    val urlState = rememberTextFieldState(initialText = if (url != "null") url else "")
    val pathState = rememberTextFieldState(initialText = if (path != "null") path else "")
    val extraArgsState = rememberTextFieldState(initialText = "")

    // フォルダ選択リストの構築（Rootを元とし、配下のサブフォルダを収集）
    val folderOptions = remember(path, mediaFiles) {
        val list = mutableListOf<FolderOption>()
        val rootPath = if (path != "null" && path.isNotEmpty()) path else (mediaFiles?.name ?: "")
        if (rootPath.isNotEmpty()) {
            list.add(FolderOption(displayName = "Root", fullPath = rootPath))
        }

        fun collectFolders(items: List<MediaItem>, parentPrefix: String = "") {
            for (item in items) {
                if (item.isDirectory) {
                    val name = if (parentPrefix.isEmpty()) item.name else "$parentPrefix / ${item.name}"
                    list.add(FolderOption(displayName = name, fullPath = item.path))
                    collectFolders(item.items, name)
                }
            }
        }
        mediaFiles?.items?.let { collectFolders(it) }
        list
    }

    // 初期値が変わったら反映
    LaunchedEffect(url, path) {
        if (url != "null" && url.isNotEmpty()) {
            urlState.setTextAndPlaceCursorAtEnd(url)
        }
        if (path != "null" && path.isNotEmpty()) {
            pathState.setTextAndPlaceCursorAtEnd(path)
        }
    }

    Column(
        modifier = modifier
            .padding(start = 12.dp)
            .width(280.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f))
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {},
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "メディアダウンロード",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // YouTube URL
        TextField(
            state = urlState,
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.SingleLine,
            placeholder = { Text("YouTube URL") }
        )

        // 保存先フォルダ選択 (Material 3 標準 DropdownMenu)
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            val currentPathText = pathState.text.toString()
            val selectedOptionName = folderOptions.firstOrNull { it.fullPath == currentPathText }?.displayName
                ?: if (currentPathText.isNotEmpty()) currentPathText else "保存先フォルダを選択"

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .clickable { isFolderMenuExpanded = !isFolderMenuExpanded }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedOptionName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (isFolderMenuExpanded) "▲" else "▼",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            DropdownMenu(
                expanded = isFolderMenuExpanded,
                onDismissRequest = { isFolderMenuExpanded = false },
                modifier = Modifier.width(248.dp)
            ) {
                folderOptions.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (option.fullPath == currentPathText) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Folder2,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            pathState.setTextAndPlaceCursorAtEnd(option.fullPath)
                            isFolderMenuExpanded = false
                        }
                    )
                }
            }
        }

        // 追加引数
        TextField(
            state = extraArgsState,
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.SingleLine,
            placeholder = { Text("追加引数 (例: -f bestaudio)") }
        )

        // 進捗表示 (DownloadState の状態を参照)
        if (downloadState.statusState != "idle") {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = when (downloadState.statusState) {
                    "updating" -> "yt-dlp & 依存ライブラリ更新中..."
                    "server" -> "サーバー起動中..."
                    "downloading" -> "ダウンロード中 ${(downloadState.progressValue * 100).toInt()}% ${downloadState.speedText}"
                    "finished" -> "ダウンロード完了！"
                    "error" -> if (downloadState.statusText.isNotEmpty()) "エラー: ${downloadState.statusText}" else "エラーが発生しました"
                    else -> downloadState.statusText
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (downloadState.statusState == "error") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )

            LinearProgressIndicator(
                progress = { if (downloadState.statusState == "updating" || downloadState.statusState == "server") 0.5f else downloadState.progressValue },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        // ダウンロードボタン
        Button(
            onClick = {
                val inputUrl = urlState.text.toString().trim()
                val inputPath = pathState.text.toString().trim()
                val inputExtraArgs = extraArgsState.text.toString().trim()

                downloadState.startDownload(
                    url = inputUrl,
                    savePath = inputPath,
                    extraArgs = inputExtraArgs,
                    scope = scope,
                    onDownloadComplete = onDownloadComplete
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(if (downloadState.statusState == "downloading") "ダウンロード中..." else "ダウンロード開始")
        }
    }
}

/**
 * 統合型ダウンロードコンポーネント (自己状態管理付き)
 */
@Composable
fun DownloadingMedia(
    url: String = "",
    path: String = "",
    mediaFiles: MusicMediaList? = null,
    onDownloadComplete: (() -> Unit)? = null
) {
    var isExpanded by remember { mutableStateOf(false) }
    val downloadState = rememberDownloadState()

    Column(
        horizontalAlignment = Alignment.Start
    ) {
        DownloadingMediaButton(
            onClick = { isExpanded = !isExpanded }
        )

        if (isExpanded) {
            DownloadingMediaCard(
                url = url,
                path = path,
                mediaFiles = mediaFiles,
                downloadState = downloadState,
                onDownloadComplete = onDownloadComplete
            )
        }
    }
}
