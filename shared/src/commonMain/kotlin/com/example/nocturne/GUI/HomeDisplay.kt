package com.example.nocturne.GUI

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.nocturne.GUI.icons.Folder2
import com.example.nocturne.GUI.icons.Icons
import com.example.nocturne.GUI.icons.Reopen
import com.example.nocturne.GUI.icons.rememberTextLogoPainter
import com.example.nocturne.rememberDataStorage
import com.example.nocturne.rememberSettingState
import com.example.nocturne.version.getVersion
import com.materialkolor.material3.DynamicMaterialTheme
import io.github.vinceglb.filekit.dialogs.compose.rememberDirectoryPickerLauncher

@Composable
fun HomeScene(
    movePlayer: (
        String,
        String
    ) -> Unit
) {
    val dataStorage = rememberDataStorage()
    var savedFolders by remember { mutableStateOf(dataStorage.getFolders()) }
    val seedColor by rememberSettingState("seed_color", Color(0x000000FF))
    var isDark by rememberSettingState("dark_theme", isSystemInDarkTheme())

    DynamicMaterialTheme(
        seedColor = seedColor, isDark = isDark, animate = false
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = MaterialTheme.colorScheme.background)
        ) {
            // 1. 中央レイアウト (ロゴ & ボタン群)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = rememberTextLogoPainter(),
                    contentDescription = "Nocturne",
                    modifier = Modifier.fillMaxWidth(0.65f),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
                )

                Spacer(modifier = Modifier.height(12.dp))

                val launcher = rememberDirectoryPickerLauncher(
                    onResult = { directory ->
                        directory?.let { dir ->
                            val folderUri = dir.toString()
                            savedFolders = dataStorage.saveFolder(folderUri)
                            movePlayer(folderUri, "Player")
                        }
                    }
                )

                Button(
                    onClick = {
                        launcher.launch()
                    },
                    modifier = Modifier.fillMaxWidth(0.5f).height(50.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Folder2,
                            contentDescription = "開く",
                            modifier = Modifier.padding(end = 8.dp).size(22.dp),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                        Text("フォルダを開く")
                    }
                }

                savedFolders.take(3).forEach { folder ->
                    Button(
                        onClick = {
                            movePlayer(folder.uri, "Player")
                        },
                        modifier = Modifier.fillMaxWidth(0.5f).height(50.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onBackground,
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Reopen,
                                contentDescription = "開く",
                                modifier = Modifier.padding(end = 8.dp).size(22.dp),
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = folder.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 2. 画面最下部フッター (バージョン情報)
            Text(
                text = "ver : ${getVersion()}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            )
        }
    }
}
