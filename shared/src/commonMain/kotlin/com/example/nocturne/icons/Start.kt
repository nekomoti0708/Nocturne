package com.example.nocturne.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import javax.swing.Icon

val Icons.Start: ImageVector
    get() {
        if (_Start != null) {
            return _Start!!
        }
        _Start = ImageVector.Builder(
            name = "Start",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19.701f, 12f)
                lineToRelative(-13.402f, 7.664f)
                lineToRelative(0f, -15.328f)
                close()
            }
        }.build()

        return _Start!!
    }

@Suppress("ObjectPropertyName")
private var _Start: ImageVector? = null
