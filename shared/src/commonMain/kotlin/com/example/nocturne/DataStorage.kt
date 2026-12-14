package com.example.nocturne

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

data class FolderInfo(
    val name: String,
    val uri: String
)

interface DataStorage {
    fun getFolders(): List<FolderInfo>
    fun saveFolder(uriString: String, name: String? = null): List<FolderInfo>

    // 汎用キー・バリュー保存メソッド
    fun <T> get(key: String, defaultValue: T): T
    fun <T> save(key: String, value: T)

    // 既存の便利ショートカット
    fun getVolume(): Float = get("saved_volume", 1.0f)
    fun saveVolume(volume: Float) = save("saved_volume", volume)
    fun getPlaybackSpeed(): Float = get("saved_speed", 1.0f)
    fun savePlaybackSpeed(speed: Float) = save("saved_speed", speed)
    fun getIsLoop(): Boolean = get("saved_loop", false)
    fun saveIsLoop(isLoop: Boolean) = save("saved_loop", isLoop)
}

@Composable
expect fun rememberDataStorage(): DataStorage

/**
 * キー名と初期値を渡すだけで自動読み込み・自動保存される Compose State ヘルパー
 */
@Composable
fun <T> rememberSettingState(
    key: String,
    defaultValue: T,
    dataStorage: DataStorage = rememberDataStorage()
): MutableState<T> {
    val state = remember { mutableStateOf(dataStorage.get(key, defaultValue)) }
    return remember(key) {
        object : MutableState<T> by state {
            override var value: T
                get() = state.value
                set(newValue) {
                    state.value = newValue
                    dataStorage.save(key, newValue)
                }
        }
    }
}
