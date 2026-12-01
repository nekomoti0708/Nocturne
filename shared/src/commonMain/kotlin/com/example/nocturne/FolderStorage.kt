package com.example.nocturne

import androidx.compose.runtime.Composable

data class FolderInfo(
    val name: String,
    val uri: String
)

interface FolderStorage {
    fun getFolders(): List<FolderInfo>
    fun saveFolder(uriString: String, name: String? = null): List<FolderInfo>
}

@Composable
expect fun rememberFolderStorage(): FolderStorage
