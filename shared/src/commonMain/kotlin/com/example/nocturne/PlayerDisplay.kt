package com.example.nocturne

import androidx.compose.runtime.Composable
import com.example.nocturne.GUI.PlayerScene as GuiPlayerScene

@Composable
@Deprecated("Use com.example.nocturne.GUI.PlayerScene", ReplaceWith("com.example.nocturne.GUI.PlayerScene(musicsUrl, backHome)"))
fun PlayerScene(musicsUrl: String, backHome: () -> Unit = {}) {
    GuiPlayerScene(musicsUrl, backHome)
}
