package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Reopen: ImageVector
    get() {
        if (_Reopen != null) {
            return _Reopen!!
        }
        _Reopen = ImageVector.Builder(
            name = "Reopen",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f
            ) {
                moveTo(20.813f, 12f)
                curveTo(20.813f, 8.012f, 18.134f, 4.52f, 14.281f, 3.488f)
                curveTo(10.428f, 2.455f, 6.362f, 4.14f, 4.368f, 7.594f)
                curveTo(2.374f, 11.048f, 2.948f, 15.411f, 5.769f, 18.232f)
                curveTo(8.589f, 21.052f, 12.952f, 21.627f, 16.407f, 19.632f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f
            ) {
                moveTo(18.239f, 18.361f)
                lineToRelative(-2.806f, -0.849f)
                lineToRelative(1.866f, 3.587f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.5f
            ) {
                moveTo(16.836f, 14.502f)
                lineToRelative(-4.836f, -2.208f)
                lineToRelative(0f, -7.159f)
            }
        }.build()

        return _Reopen!!
    }

@Suppress("ObjectPropertyName")
private var _Reopen: ImageVector? = null
