package com.example.nocturne

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

class AndroidFolderStorage(private val context: Context) : FolderStorage {
    private val PREF_NAME = "folder_storage"
    private val KEY_FOLDERS = "saved_folders"
    private val KEY_VOLUME = "saved_volume"

    override fun getFolders(): List<FolderInfo> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_FOLDERS, "") ?: ""
        if (raw.isEmpty()) return emptyList()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split("|", limit = 2)
            if (parts.size == 2) {
                val displayName = parts[0].trim('/').substringAfterLast('/')
                FolderInfo(if (displayName.isBlank()) parts[0] else displayName, parts[1])
            } else null
        }
    }

    override fun saveFolder(uriString: String, name: String?): List<FolderInfo> {
        val uri = Uri.parse(uriString)
        try {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val decodedSegment = Uri.decode(uri.lastPathSegment ?: "")
        val afterColon = if (decodedSegment.contains(":")) decodedSegment.substringAfterLast(":") else decodedSegment
        val extractedName = afterColon.trim('/').substringAfterLast('/')

        val folderName = if (!name.isNullOrBlank()) {
            name.trim('/').substringAfterLast('/')
        } else if (extractedName.isNotBlank()) {
            extractedName
        } else {
            "Folder"
        }

        val current = getFolders().toMutableList()
        current.removeAll { it.uri == uriString }
        current.add(0, FolderInfo(folderName, uriString))
        val trimmed = current.take(3)

        val raw = trimmed.joinToString(";") { "${it.name}|${it.uri}" }
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_FOLDERS, raw).apply()

        return trimmed
    }

    override fun getVolume(): Float {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_VOLUME, 1.0f)
    }

    override fun saveVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putFloat(KEY_VOLUME, clamped).apply()
    }
}

@Composable
actual fun rememberFolderStorage(): FolderStorage {
    val context = LocalContext.current
    return remember(context) { AndroidFolderStorage(context) }
}
