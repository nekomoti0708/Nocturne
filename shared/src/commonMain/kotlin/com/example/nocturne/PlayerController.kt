package com.example.nocturne

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun MediaPlayer(url: String, modifier: Modifier)

@Composable
expect fun VideoPlayer(url: String, modifier: Modifier)

expect object PlayerController {
    var currentPositionMs: Long
    var durationMs: Long
    var progress: Float
    var isPlaying: Boolean
    var isEnded: Boolean
    var volume: Float
    var playbackSpeed: Float

    // --- AudioFx (イコライザー) ---
    var isEqEnabled: Boolean
    var numberOfBands: Short
    var bandLevelRange: Pair<Short, Short>
    var presetNames: List<String>
    var currentPreset: Short
    var bandLevels: Map<Short, Short>

    // 3バンド音質調整 (低音, 中音, 高音) - dB表示 (-15f .. +15f)
    var bassLevel: Float
    var midLevel: Float
    var trebleLevel: Float

    fun play()
    fun pause()
    fun stop()
    fun togglePlayPause()
    fun seekTo(positionMs: Long)
    fun seekToFraction(fraction: Float)
    fun formatTime(millis: Long): String

    fun setEqualizerEnabled(enabled: Boolean)
    fun getCenterFreq(band: Short): Int
    fun getBandLevel(band: Short): Short
    fun setBandLevel(band: Short, level: Short)
    fun usePreset(presetIndex: Short)
    fun setBassBoostStrength(strength: Short)
    fun setVirtualizerStrength(strength: Short)
}
