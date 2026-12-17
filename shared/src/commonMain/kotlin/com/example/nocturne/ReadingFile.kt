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
import kotlinx.coroutines.Dispatchers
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
    var last: String = "",                         // 最後に再生した音楽のパス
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

                    // 2. バックグラウンド（別スレッド）でフォルダをスキャンし新ファイルを探してマージ
                    try {
                        val scannedProfile = scanDirectory(PlatformFile(musicsUrl))
                        val mergedProfile = mergeMediaList(loadedProfile, scannedProfile)
                        mediaFiles = mergedProfile
                        saveProfileToPath(musicsUrl, mergedProfile)
                    } catch (_: Exception) {
                        // スキャン失敗時はJSONから読み込んだデータを保持
                    }
                } else {
                    // JSONが存在しない場合は初回スキャンを実行して保存
                    val scannedProfile = scanDirectory(PlatformFile(musicsUrl))
                    mediaFiles = scannedProfile
                    saveProfileToPath(musicsUrl, scannedProfile)
                }
            }
        }
    }

    return mediaFiles
}

fun mergeMediaList(
    existing: MusicMediaList,
    scanned: MusicMediaList
): MusicMediaList {
    // 既存のすべてのファイル・フォルダを path で検索できるようにマップ化（再帰的）
    val existingMap = mutableMapOf<String, MediaItem>()
    fun collectItems(list: List<MediaItem>) {
        for (item in list) {
            existingMap[item.path] = item
            if (item.isDirectory) {
                collectItems(item.items)
            }
        }
    }
    collectItems(existing.items)

    fun mergeItems(scannedItems: List<MediaItem>): List<MediaItem> {
        return scannedItems.map { scannedItem ->
            val found = existingMap[scannedItem.path]
            if (scannedItem.isFile) {
                found ?: scannedItem
            } else {
                val mergedSubItems = mergeItems(scannedItem.items)
                if (found != null) {
                    found.copy(items = mergedSubItems).apply {
                        isOpen = found.isOpen
                        isCheck = found.isCheck
                    }
                } else {
                    scannedItem.copy(items = mergedSubItems)
                }
            }
        }
    }

    val mergedItems = mergeItems(scanned.items)
    return existing.copy(items = mergedItems)
}

suspend fun scanDirectory(
    directory: PlatformFile
): MusicMediaList {
    val items = mutableListOf<MediaItem>()
    val supportedExtensions = setOf("webm", "m4a", "flac", "wav", "ogg", "mp4", "mp3", "mkv")

    for (file in directory.list()) {
        if (file.isDirectory()) {
            val subDirectory = scanDirectory(file)
            if (subDirectory.items.isNotEmpty()) {
                items.add(
                    MediaItem(
                        name = file.name,
                        path = file.path ?: file.toString(),
                        type = ItemType.FOLDER,
                        file = file,
                        items = subDirectory.items
                    )
                )
            }
        } else if (file.extension.lowercase() in supportedExtensions) {
            items.add(
                MediaItem(
                    name = file.name,
                    path = file.path ?: file.toString(),
                    type = ItemType.FILE,
                    file = file
                )
            )
        }
    }

    return MusicMediaList(
        name = directory.name,
        items = items
    )
}
