package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Search: ImageVector
    get() {
        if (_Search != null) {
            return _Search!!
        }
        _Search = ImageVector.Builder(
            name = "Search",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(8f, 8f)
                moveToRelative(-6.01f, 0f)
                arcToRelative(6.01f, 6.01f, 0f, isMoreThanHalf = true, isPositiveArc = true, 12.02f, 0f)
                arcToRelative(6.01f, 6.01f, 0f, isMoreThanHalf = true, isPositiveArc = true, -12.02f, 0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(12f, 12f)
                lineTo(20.115f, 20.115f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(20.115f, 20.115f)
                moveToRelative(-0.49f, 0f)
                arcToRelative(0.49f, 0.49f, 0f, isMoreThanHalf = true, isPositiveArc = true, 0.98f, 0f)
                arcToRelative(0.49f, 0.49f, 0f, isMoreThanHalf = true, isPositiveArc = true, -0.98f, 0f)
            }
        }.build()

        return _Search!!
    }

@Suppress("ObjectPropertyName")
private var _Search: ImageVector? = null
