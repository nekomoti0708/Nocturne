package com.example.nocturne

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.createDirectories
import io.github.vinceglb.filekit.exists
import io.github.vinceglb.filekit.parent
import io.github.vinceglb.filekit.readString
import io.github.vinceglb.filekit.writeString
import kotlinx.serialization.json.Json


private val jsonFormat = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
}

// パスを指定して保存
suspend fun saveProfileToPath(
    path: String,
    profile: MusicMediaList
) {
    try {
        // 1. 親フォルダ(path) と ファイル名(fileName) を結合して PlatformFile を作成
        val file = PlatformFile(PlatformFile(path), "Nocturne.json")

        // 2. 親ディレクトリがなければ作成する
        file.parent()?.createDirectories()

        // 3. クラスをJSON文字列に変換して書き込み（既存ファイルは上書き）
        val jsonString = jsonFormat.encodeToString(profile)
        file.writeString(jsonString)
        println("Profile saved successfully to: ${file}")
    } catch (e: Exception) {
        println("Failed to save profile JSON: ${e.message}")
        e.printStackTrace()
    }
}

// パスとファイル名を指定して読み込み
suspend fun loadProfileFromPath(
    path: String,
    fileName: String = "Nocturne.json"
): MusicMediaList? {
    // 1. 保存側と同じように親フォルダとファイル名を結合
    val file = PlatformFile(PlatformFile(path), fileName)

    // 2. ファイルが存在しなければ null を返す
    if (!file.exists()) return null

    // 3. 読み込んでクラスにデシリアライズ
    val jsonString = file.readString()
    return jsonFormat.decodeFromString<MusicMediaList>(jsonString)
}