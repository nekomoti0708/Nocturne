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

enum class ItemType {
    FILE,
    FOLDER
}

data class MediaItem(
    val name: String,
    val path: String,
    val type: ItemType,
    val file: PlatformFile? = null,
    val items: List<MediaItem> = emptyList(),
    val initialIsOpen: Boolean = false,
    val initialIsLoop: Boolean = false
) {
    var isOpen by mutableStateOf(initialIsOpen)
    var isCheck by mutableStateOf(initialIsLoop)

    val isDirectory: Boolean get() = type == ItemType.FOLDER
    val isFile: Boolean get() = type == ItemType.FILE

    val allFiles: List<MediaItem>
        get() = if (isFile) listOf(this) else items.flatMap { it.allFiles }
}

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
fun rememberMusicMediaList(musicsUrl: String): MusicMediaList? {
    var mediaFiles by remember(musicsUrl) {
        mutableStateOf<MusicMediaList?>(null)
    }

    LaunchedEffect(musicsUrl) {
        if (musicsUrl.isNotEmpty()) {
            mediaFiles = withContext(Dispatchers.IO) {
                scanDirectory(PlatformFile(musicsUrl))
            }
        }
    }

    return mediaFiles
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
