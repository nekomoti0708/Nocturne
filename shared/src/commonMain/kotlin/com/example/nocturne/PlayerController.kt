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

    fun play()
    fun pause()
    fun stop()
    fun togglePlayPause()
    fun seekTo(positionMs: Long)
    fun seekToFraction(fraction: Float)
    fun formatTime(millis: Long): String
}
