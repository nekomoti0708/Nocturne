package com.example.nocturne.GUI.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import nocturne.shared.generated.resources.Res
import nocturne.shared.generated.resources.text_logo
import org.jetbrains.compose.resources.painterResource

/**
 * commonMain (Compose Multiplatform) から共有リソース text_logo.png を直接読み込む
 */
@Composable
fun rememberTextLogoPainter(): Painter {
    return painterResource(Res.drawable.text_logo)
}
