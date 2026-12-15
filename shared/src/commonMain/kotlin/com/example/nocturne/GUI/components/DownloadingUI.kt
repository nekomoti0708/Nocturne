package com.example.nocturne.GUI.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.nocturne.rememberTermuxLauncher


@Composable
fun DownloadingMedia(url: String = "null", path: String = "null"){

    val termuxLauncher = rememberTermuxLauncher()



    Button(
        onClick = {    termuxLauncher.runBashCommand("echo 'Hello Termux' && ls -la")
        },
        modifier = Modifier.padding(30.dp)
    ){
        Text(text = "a")
    }

}