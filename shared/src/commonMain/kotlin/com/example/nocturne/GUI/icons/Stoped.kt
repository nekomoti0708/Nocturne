package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Stop: ImageVector
    get() {
        if (_Stoped != null) {
            return _Stoped!!
        }
        _Stoped = ImageVector.Builder(
            name = "Stop",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5.739f, 4.988f)
                horizontalLineToRelative(4.174f)
                verticalLineToRelative(14.024f)
                horizontalLineToRelative(-4.174f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(14.087f, 4.988f)
                horizontalLineToRelative(4.174f)
                verticalLineToRelative(14.024f)
                horizontalLineToRelative(-4.174f)
                close()
            }
        }.build()

        return _Stoped!!
    }

@Suppress("ObjectPropertyName")
private var _Stoped: ImageVector? = null
