package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Moon: ImageVector
    get() {
        if (_Moon != null) {
            return _Moon!!
        }
        _Moon = ImageVector.Builder(
            name = "Moon",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.699f, 3.577f)
                curveTo(11.926f, 3.087f, 11.099f, 2.75f, 10.252f, 2.556f)
                curveTo(14.547f, 1.782f, 18.97f, 4.013f, 20.798f, 8.185f)
                curveTo(22.938f, 13.068f, 20.714f, 18.761f, 15.831f, 20.9f)
                curveTo(11.622f, 22.744f, 6.812f, 21.347f, 4.194f, 17.799f)
                curveTo(7.9f, 19.876f, 12.685f, 18.625f, 15.056f, 14.883f)
                curveTo(17.506f, 11.016f, 16.451f, 5.954f, 12.699f, 3.577f)
                close()
            }
        }.build()

        return _Moon!!
    }

@Suppress("ObjectPropertyName")
private var _Moon: ImageVector? = null
