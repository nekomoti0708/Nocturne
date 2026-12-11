package com.example.nocturne

import androidx.compose.runtime.Composable
import com.example.nocturne.GUI.HomeScene as GuiHomeScene

@Composable
@Deprecated("Use com.example.nocturne.GUI.HomeScene", ReplaceWith("com.example.nocturne.GUI.HomeScene(onNavigate)"))
fun HomeScene(onNavigate: (String, String) -> Unit) {
    GuiHomeScene(onNavigate)
}
