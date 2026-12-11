package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Folder: ImageVector
    get() {
        if (_Folder != null) {
            return _Folder!!
        }
        _Folder = ImageVector.Builder(
            name = "Folder",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(2.732f, 6.874f)
                curveTo(3.123f, 6.484f, 3.756f, 6.484f, 4.147f, 6.874f)
                lineTo(11.862f, 14.59f)
                curveTo(12.043f, 14.767f, 12.045f, 14.769f, 12.243f, 14.6f)
                lineTo(19.969f, 6.874f)
                curveTo(20.359f, 6.484f, 20.992f, 6.484f, 21.383f, 6.874f)
                lineTo(21.415f, 6.906f)
                curveTo(21.805f, 7.297f, 21.805f, 7.93f, 21.415f, 8.32f)
                lineTo(13.504f, 16.231f)
                lineTo(13.502f, 16.229f)
                lineTo(13.472f, 16.259f)
                curveTo(12.691f, 17.04f, 11.424f, 17.04f, 10.643f, 16.259f)
                lineTo(10.614f, 16.229f)
                lineTo(10.611f, 16.231f)
                lineTo(2.7f, 8.32f)
                curveTo(2.31f, 7.93f, 2.31f, 7.297f, 2.7f, 6.906f)
                close()
            }
        }.build()

        return _Folder!!
    }

@Suppress("ObjectPropertyName")
private var _Folder: ImageVector? = null
