package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Back: ImageVector
    get() {
        if (_Back != null) {
            return _Back!!
        }
        _Back = ImageVector.Builder(
            name = "Back",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0f,
                stroke = SolidColor(Color.Black),
                strokeAlpha = 0f,
                strokeLineWidth = 1f
            ) {
                moveTo(17.66f, 15.216f)
                curveTo(15.833f, 16.496f, 12.035f, 15.91f, 9.176f, 13.906f)
                curveTo(6.317f, 11.902f, 5.481f, 9.24f, 7.308f, 7.959f)
                curveTo(9.135f, 6.678f, 12.934f, 7.264f, 15.793f, 9.268f)
                curveTo(18.652f, 11.272f, 19.488f, 13.935f, 17.66f, 15.216f)
                close()
            }
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0f,
                stroke = SolidColor(Color.Black),
                strokeAlpha = 0f,
                strokeLineWidth = 1f
            ) {
                moveTo(8.482f, 12.285f)
                arcToRelative(4.269f, 1.534f, 0f, isMoreThanHalf = true, isPositiveArc = false, 8.538f, 0f)
                arcToRelative(4.269f, 1.534f, 0f, isMoreThanHalf = true, isPositiveArc = false, -8.538f, 0f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(10.187f, 12f)
                lineToRelative(6.98f, -4.738f)
                lineToRelative(0f, 9.476f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(8.149f, 7.262f)
                horizontalLineToRelative(1.049f)
                verticalLineToRelative(9.476f)
                horizontalLineToRelative(-1.049f)
                close()
            }
        }.build()

        return _Back!!
    }

@Suppress("ObjectPropertyName")
private var _Back: ImageVector? = null
