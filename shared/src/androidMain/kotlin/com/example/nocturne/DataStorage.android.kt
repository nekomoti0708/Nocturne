package com.example.nocturne

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

class AndroidDataStorage(private val context: Context) : DataStorage {
    private val PREF_NAME = "app_data_storage"
    private val KEY_FOLDERS = "saved_folders"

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

    @Suppress("UNCHECKED_CAST")
    override fun <T> get(key: String, defaultValue: T): T {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return when (defaultValue) {
            is Boolean -> prefs.getBoolean(key, defaultValue) as T
            is Float -> prefs.getFloat(key, defaultValue) as T
            is Int -> prefs.getInt(key, defaultValue) as T
            is Long -> prefs.getLong(key, defaultValue) as T
            is ULong -> prefs.getLong(key, (defaultValue as ULong).toLong()).toULong() as T
            is Color -> Color(prefs.getLong(key, (defaultValue as Color).value.toLong()).toULong()) as T
            is String -> (prefs.getString(key, defaultValue) ?: defaultValue) as T
            else -> defaultValue
        }
    }

    override fun <T> save(key: String, value: T) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        when (value) {
            is Boolean -> editor.putBoolean(key, value)
            is Float -> editor.putFloat(key, value)
            is Int -> editor.putInt(key, value)
            is Long -> editor.putLong(key, value)
            is ULong -> editor.putLong(key, (value as ULong).toLong())
            is Color -> editor.putLong(key, (value as Color).value.toLong())
            is String -> editor.putString(key, value)
        }
        editor.apply()
    }
}

@Composable
actual fun rememberDataStorage(): DataStorage {
    val context = LocalContext.current
    return remember(context) { AndroidDataStorage(context) }
}
