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

                    // 2. バックグラウンドでスキャンし、新ファイル/新フォルダが存在する場合のみ増分追加して更新
                    try {
                        val scannedProfile = scanDirectory(PlatformFile(musicsUrl))
                        if (hasNewMediaItems(loadedProfile, scannedProfile)) {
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
 * スキャン結果(scanned)の中に、既存データ(existing)に含まれていない新規ファイル/フォルダが存在するかチェック
 */
fun hasNewMediaItems(existing: MusicMediaList, scanned: MusicMediaList): Boolean {
    val existingPaths = HashSet<String>()
    fun collectPaths(items: List<MediaItem>) {
        for (item in items) {
            existingPaths.add(item.path)
            if (item.isDirectory) {
                collectPaths(item.items)
            }
        }
    }
    collectPaths(existing.items)

    fun containsNew(items: List<MediaItem>): Boolean {
        for (item in items) {
            if (item.path !in existingPaths) return true
            if (item.isDirectory && containsNew(item.items)) return true
        }
        return false
    }
    return containsNew(scanned.items)
}

/**
 * 既存データ(existing)の並び順・状態(isOpen, isCheck等)を完全に保持したまま、
 * 新しく発見されたファイル/フォルダのみを増分追加(インクリメンタルマージ)する
 */
fun mergeMediaList(
    existing: MusicMediaList,
    scanned: MusicMediaList
): MusicMediaList {
    val scannedMap = mutableMapOf<String, MediaItem>()
    fun collectScanned(items: List<MediaItem>) {
        for (item in items) {
            scannedMap[item.path] = item
            if (item.isDirectory) {
                collectScanned(item.items)
            }
        }
    }
    collectScanned(scanned.items)

    fun mergeItems(existingItems: List<MediaItem>, scannedSubList: List<MediaItem>): List<MediaItem> {
        val existingPaths = existingItems.map { it.path }.toSet()
        val result = mutableListOf<MediaItem>()

        // 1. 既存のアイテムとその状態をそのまま維持
        for (existingItem in existingItems) {
            if (existingItem.isFile) {
                result.add(existingItem)
            } else {
                // ディレクトリの場合は子要素の差分を再帰マージ
                val scannedSub = scannedMap[existingItem.path]?.items ?: emptyList()
                val mergedChildren = mergeItems(existingItem.items, scannedSub)
                result.add(existingItem.copy(items = mergedChildren).apply {
                    isOpen = existingItem.isOpen
                    isCheck = existingItem.isCheck
                })
            }
        }

        // 2. 新しく見つかったファイル/フォルダのみを追加
        for (scannedItem in scannedSubList) {
            if (scannedItem.path !in existingPaths) {
                result.add(scannedItem)
            }
        }

        return result
    }

    val mergedItems = mergeItems(existing.items, scanned.items)
    return existing.copy(items = mergedItems)
}

/**
 * コルーチン並列（マルチスレッド）高速フォルダスキャン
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
            // ディレクトリごとに並列非同期タスク(async)を起動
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
            val ext = try { file.extension.lowercase() } catch (_: Exception) { "" }
            if (ext in supportedExtensions) {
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

    // 全ての非同期ディレクトリスキャン完了を待機
    val folderItems = dirTasks.awaitAll().filterNotNull()

    // フォルダ優先、名前順で整列
    val sortedItems = (folderItems + fileItems).sortedWith(
        compareBy<MediaItem> { it.isFile }.thenBy { it.name.lowercase() }
    )

    MusicMediaList(
        name = directory.name,
        items = sortedItems
    )
}
