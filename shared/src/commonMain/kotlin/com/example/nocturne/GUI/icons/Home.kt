package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Home: ImageVector
    get() {
        if (_Home != null) {
            return _Home!!
        }
        _Home = ImageVector.Builder(
            name = "Home",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(15.127f, 19.325f)
                lineToRelative(4.198f, 0f)
                lineToRelative(0f, -9.057f)
                lineToRelative(-14.65f, 0f)
                lineToRelative(0f, 9.057f)
                lineToRelative(4.143f, 0f)
                lineToRelative(0f, -4.21f)
                lineToRelative(6.309f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color.Black),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 0.75f
            ) {
                moveTo(12f, 2.229f)
                lineToRelative(9.329f, 8.039f)
                lineToRelative(-18.658f, 0f)
                close()
            }
        }.build()

        return _Home!!
    }

@Suppress("ObjectPropertyName")
private var _Home: ImageVector? = null
