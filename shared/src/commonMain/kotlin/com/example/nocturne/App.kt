package com.example.nocturne

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.nocturne.GUI.HomeScene
import com.example.nocturne.GUI.PlayerScene


var MusicsUrl = ""

@Composable
@Preview
fun App() {
    var scene by remember { mutableStateOf("Home") }

    when (scene){

        "Player" -> PlayerScene(MusicsUrl,{
            MusicsUrl = ""
            scene = "Home"
        })

        "Home" -> HomeScene{
            url,s ->
            MusicsUrl = url
            scene = s

        }

    }




}
