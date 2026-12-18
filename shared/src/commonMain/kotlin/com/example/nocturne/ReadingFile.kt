package com.example.nocturne

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.extension
import io.github.vinceglb.filekit.isDirectory
import io.github.vinceglb.filekit.list
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
enum class ItemType {
    FILE,
    FOLDER
}

@Serializable
data class MediaItem(
    val name: String,
    val path: String,
    val type: ItemType,
    @Transient val file: PlatformFile? = null,
    val items: List<MediaItem> = emptyList(),
    var initialIsOpen: Boolean = false,
    var initialIsLoop: Boolean = false,
) {
    @Transient private var isOpenState = mutableStateOf(initialIsOpen)
    @Transient private var isCheckState = mutableStateOf(initialIsLoop)

    var isOpen: Boolean
        get() = isOpenState.value
        set(value) {
            isOpenState.value = value
            initialIsOpen = value
        }

    var isCheck: Boolean
        get() = isCheckState.value
        set(value) {
            isCheckState.value = value
            initialIsLoop = value
        }

    val isDirectory: Boolean get() = type == ItemType.FOLDER
    val isFile: Boolean get() = type == ItemType.FILE

    val allFiles: List<MediaItem>
        get() = if (isFile) listOf(this) else items.flatMap { it.allFiles }
}

@Serializable
data class MusicMediaList(
    val name: String,
    val items: List<MediaItem> = emptyList(),
    var lastTime: Float = 0f                       // 最後に再生された音楽の時間
) {
    val allFiles: List<MediaItem>
        get() = items.flatMap { it.allFiles }
}

@Composable
fun rememberMusicMediaList(musicsUrl: String, refreshTrigger: Int = 0): MusicMediaList? {
    var mediaFiles by remember(musicsUrl, refreshTrigger) {
        mutableStateOf<MusicMediaList?>(null)
    }

    LaunchedEffect(musicsUrl, refreshTrigger) {
        if (musicsUrl.isNotEmpty()) {
            withContext(Dispatchers.IO) {
                // 1. まず JSON から読み込み（即座にUIへ反映）
                val loadedProfile = try {
                    loadProfileFromPath(musicsUrl, "Nocturne.json")
                } catch (_: Exception) {
                    null
                }

                if (loadedProfile != null) {
                    mediaFiles = loadedProfile

                    // 2. バックグラウンドでスキャンし、追加または削除の差分がある場合のみ更新
                    try {
                        val scannedProfile = scanDirectory(PlatformFile(musicsUrl))
                        if (hasMediaListChanged(loadedProfile, scannedProfile)) {
                            val mergedProfile = mergeMediaList(loadedProfile, scannedProfile)
                            mediaFiles = mergedProfile
                            saveProfileToPath(musicsUrl, mergedProfile)
                        }
                    } catch (_: Exception) {
                        // スキャン失敗時はJSONのデータをそのまま保持
                    }
                } else {
                    // JSONが存在しない初回のみフルスキャンを実行して保存
                    val scannedProfile = scanDirectory(PlatformFile(musicsUrl))
                    mediaFiles = scannedProfile
                    saveProfileToPath(musicsUrl, scannedProfile)
                }
            }
        }
    }

    return mediaFiles
}

/**
 * ディスク上のスキャン結果(scanned)と既存データ(existing)を比較し、
 * ファイル・フォルダの追加または削除の変更があるかチェック
 */
fun hasMediaListChanged(existing: MusicMediaList, scanned: MusicMediaList): Boolean {
    val existingPaths = HashSet<String>()
    fun collectExisting(items: List<MediaItem>) {
        for (item in items) {
            existingPaths.add(item.path)
            if (item.isDirectory) {
                collectExisting(item.items)
            }
        }
    }
    collectExisting(existing.items)

    val scannedPaths = HashSet<String>()
    fun collectScanned(items: List<MediaItem>) {
        for (item in items) {
            scannedPaths.add(item.path)
            if (item.isDirectory) {
                collectScanned(item.items)
            }
        }
    }
    collectScanned(scanned.items)

    return existingPaths != scannedPaths
}

/**
 * 既存データ(existing)の並び順・状態(isOpen, isCheck等)を完全に保持したまま、
 * ディスク上の追加(新規ファイル)および削除(削除されたファイル)を完全同期(マージ)する
 */
fun mergeMediaList(
    existing: MusicMediaList,
    scanned: MusicMediaList
): MusicMediaList {
    val scannedPaths = HashSet<String>()
    val scannedMap = mutableMapOf<String, MediaItem>()

    fun collectScanned(items: List<MediaItem>) {
        for (item in items) {
            scannedPaths.add(item.path)
            scannedMap[item.path] = item
            if (item.isDirectory) {
                collectScanned(item.items)
            }
        }
    }
    collectScanned(scanned.items)

    fun syncItems(existingItems: List<MediaItem>, scannedSubList: List<MediaItem>): List<MediaItem> {
        val existingPaths = existingItems.map { it.path }.toSet()
        val scannedSubMap = scannedSubList.associateBy { it.path }
        val result = mutableListOf<MediaItem>()

        // 1. 既存アイテムのうち、ディスク上に残っているものを保持（削除されたファイルは自動除外）
        for (existingItem in existingItems) {
            if (existingItem.path in scannedPaths) {
                if (existingItem.isFile) {
                    result.add(existingItem)
                } else {
                    val scannedChildren = scannedSubMap[existingItem.path]?.items ?: emptyList()
                    val syncedChildren = syncItems(existingItem.items, scannedChildren)
                    result.add(existingItem.copy(items = syncedChildren).apply {
                        isOpen = existingItem.isOpen
                        isCheck = existingItem.isCheck
                    })
                }
            }
        }

        // 2. 新しく追加されたファイル/フォルダを最後に追加
        for (scannedItem in scannedSubList) {
            if (scannedItem.path !in existingPaths) {
                result.add(scannedItem)
            }
        }

        return result
    }

    val syncedItems = syncItems(existing.items, scanned.items)
    return existing.copy(items = syncedItems)
}

/**
 * コルーチン並列（マルチスレッド）高速フォルダスキャン
 * ※yt-dlpやFFmpegの結合中一時ファイル(.part, .ytdl, .fXXX.)を自動フィルタリングして除外
 */
suspend fun scanDirectory(
    directory: PlatformFile
): MusicMediaList = coroutineScope {
    val supportedExtensions = setOf("webm", "m4a", "flac", "wav", "ogg", "mp4", "mp3", "mkv")

    val fileList = try {
        directory.list()
    } catch (_: Exception) {
        emptyList()
    }

    val dirTasks = mutableListOf<Deferred<MediaItem?>>()
    val fileItems = mutableListOf<MediaItem>()

    for (file in fileList) {
        val isDir = try { file.isDirectory() } catch (_: Exception) { false }
        if (isDir) {
            dirTasks.add(async(Dispatchers.IO) {
                val subDirectory = scanDirectory(file)
                if (subDirectory.items.isNotEmpty()) {
                    MediaItem(
                        name = file.name,
                        path = file.path ?: file.toString(),
                        type = ItemType.FOLDER,
                        file = file,
                        items = subDirectory.items
                    )
                } else null
            })
        } else {
            val fileName = file.name.lowercase()
            val ext = try { file.extension.lowercase() } catch (_: Exception) { "" }

            // yt-dlpやFFmpegの結合中一時ファイル (.part, .ytdl, .temp, .f137. 等) を除外
            val isTempFile = fileName.endsWith(".part") ||
                    fileName.endsWith(".ytdl") ||
                    fileName.endsWith(".temp") ||
                    fileName.contains(".f1") ||
                    fileName.contains(".f2") ||
                    fileName.contains(".f3") ||
                    fileName.matches(Regex(".*\\.f[0-9]+\\.[a-zA-Z0-9]+$"))

            if (!isTempFile && ext in supportedExtensions) {
                fileItems.add(
                    MediaItem(
                        name = file.name,
                        path = file.path ?: file.toString(),
                        type = ItemType.FILE,
                        file = file
                    )
                )
            }
        }
    }

    val folderItems = dirTasks.awaitAll().filterNotNull()
    val sortedItems = (folderItems + fileItems).sortedWith(
        compareBy<MediaItem> { it.isFile }.thenBy { it.name.lowercase() }
    )

    MusicMediaList(
        name = directory.name,
        items = sortedItems
    )
}
