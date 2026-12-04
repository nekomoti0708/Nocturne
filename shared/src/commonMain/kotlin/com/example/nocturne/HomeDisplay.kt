package com.example.nocturne

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.materialkolor.material3.DynamicMaterialTheme
import io.github.vinceglb.filekit.dialogs.compose.rememberDirectoryPickerLauncher
import javafx.scene.paint.Material

@Composable
fun HomeScene(
    movePlayer: (
        String,
        String
    ) -> Unit
) {
    val folderStorage = rememberFolderStorage()
    var savedFolders by remember { mutableStateOf(folderStorage.getFolders()) }

    DynamicMaterialTheme(
        seedColor = getSeedColor(), isDark = isSystemInDarkTheme(), animate = false
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
                .background(color = MaterialTheme.colorScheme.background)
        ) {
            Column(

            ) {

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val launcher = rememberDirectoryPickerLauncher(
                        onResult = { directory ->
                            directory?.let { dir ->
                                val folderUri = dir.toString()
                                savedFolders = folderStorage.saveFolder(folderUri)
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
                        Text("フォルダを開く")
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
                            Text(
                                text = folder.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

        }
    }
}
