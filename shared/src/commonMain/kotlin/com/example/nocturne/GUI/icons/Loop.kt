package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Loop: ImageVector
    get() {
        if (_Loop != null) {
            return _Loop!!
        }
        _Loop = ImageVector.Builder(
            name = "Loop",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5.935f, 5.635f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(17.23f, 6.378f)
                lineTo(7.209f, 6.378f)
                curveTo(6.104f, 6.378f, 5.209f, 7.273f, 5.209f, 8.378f)
                lineTo(5.209f, 13f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(18.791f, 6.378f)
                lineToRelative(-0.96f, 0.693f)
                lineToRelative(0f, -1.386f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(6.77f, 17.622f)
                lineTo(16.791f, 17.622f)
                curveTo(17.896f, 17.622f, 18.791f, 16.727f, 18.791f, 15.622f)
                lineTo(18.791f, 11f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(5.209f, 17.622f)
                lineToRelative(0.96f, -0.693f)
                lineToRelative(0f, 1.386f)
                close()
            }
        }.build()

        return _Loop!!
    }

@Suppress("ObjectPropertyName")
private var _Loop: ImageVector? = null
