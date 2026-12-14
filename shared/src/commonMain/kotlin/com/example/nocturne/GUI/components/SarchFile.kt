package com.example.nocturne.GUI.components

import com.example.nocturne.MediaItem
import com.example.nocturne.MusicMediaList

fun SarchMediaFiles(list: MusicMediaList, Sarch: String): MusicMediaList {
    val query = Sarch.trim()
    // 検索文字が空なら、そのまま元の list を返す
    if (query.isEmpty()) return list

    fun filterItem(item: MediaItem): MediaItem? {
        return if (item.isFile) {
            if (item.name.contains(query, ignoreCase = true)) {
                item
            } else {
                null
            }
        } else {
            val filteredChildren = item.items.mapNotNull { filterItem(it) }
            val folderMatches = item.name.contains(query, ignoreCase = true)

            if (folderMatches) {
                val childrenToKeep = if (filteredChildren.isNotEmpty()) filteredChildren else item.items
                item.copy(
                    items = childrenToKeep,
                    initialIsOpen = true
                ).apply {
                    isOpen = true
                    isCheck = item.isCheck
                }
            } else if (filteredChildren.isNotEmpty()) {
                item.copy(
                    items = filteredChildren,
                    initialIsOpen = true
                ).apply {
                    isOpen = true
                    isCheck = item.isCheck
                }
            } else {
                null
            }
        }
    }

    val filteredItems = list.items.mapNotNull { filterItem(it) }

    return list.copy(items = filteredItems)
}