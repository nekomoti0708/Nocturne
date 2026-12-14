package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Reset: ImageVector
    get() {
        if (_reset != null) {
            return _reset!!
        }
        _reset = ImageVector.Builder(
            name = "Reset",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.5f, 8f)
                curveTo(9.46f, 8f, 6.93f, 9.92f, 6.08f, 12.62f)
                lineTo(4.02f, 11.96f)
                curveTo(5.12f, 8.44f, 8.48f, 6f, 12.5f, 6f)
                curveTo(15.71f, 6f, 18.52f, 7.55f, 20.28f, 10f)
                lineTo(23f, 7.28f)
                verticalLineTo(14f)
                horizontalLineTo(16.28f)
                lineTo(19.04f, 11.24f)
                curveTo(17.65f, 9.27f, 15.22f, 8f, 12.5f, 8f)
                close()
            }
        }.build()

        return _reset!!
    }

private var _reset: ImageVector? = null
