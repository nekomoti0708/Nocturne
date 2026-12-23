package com.example.nocturne

import io.ktor.http.decodeURLQueryComponent

/**
 * ファイルパス / content:// URI から再生中の曲名（拡張子なし）を取り出す。
 * SAF の URI（例: .../document/primary%3AMusic%2F曲.mp3）でも "primary:" を含まない名前になる。
 */
fun displayNameFromUri(uri: String): String {
    if (uri.isBlank()) return ""
    val decoded = try {
        uri.decodeURLQueryComponent().substringBefore("?")
    } catch (_: Exception) {
        uri.substringBefore("?")
    }
    val lastSegment = decoded.trimEnd('/').substringAfterLast('/')
    val name = lastSegment.substringAfterLast(':')
    val withoutExtension = if (name.contains('.')) name.substringBeforeLast('.') else name
    return withoutExtension.ifBlank { "Nocturne" }
}
