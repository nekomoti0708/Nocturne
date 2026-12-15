package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Next: ImageVector
    get() {
        if (_Next != null) {
            return _Next!!
        }
        _Next = ImageVector.Builder(
            name = "BandN",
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
                moveTo(7.655f, 8.784f)
                curveTo(9.482f, 7.504f, 13.281f, 8.09f, 16.14f, 10.094f)
                curveTo(18.999f, 12.098f, 19.835f, 14.76f, 18.008f, 16.041f)
                curveTo(16.18f, 17.322f, 12.382f, 16.736f, 9.523f, 14.732f)
                curveTo(6.664f, 12.728f, 5.828f, 10.065f, 7.655f, 8.784f)
                close()
            }
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 0f,
                stroke = SolidColor(Color.Black),
                strokeAlpha = 0f,
                strokeLineWidth = 1f
            ) {
                moveTo(8.296f, 11.715f)
                arcToRelative(4.269f, 1.534f, 0f, isMoreThanHalf = true, isPositiveArc = false, 8.538f, 0f)
                arcToRelative(4.269f, 1.534f, 0f, isMoreThanHalf = true, isPositiveArc = false, -8.538f, 0f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(15.128f, 12f)
                lineToRelative(-6.979f, 4.738f)
                lineToRelative(0f, -9.476f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(16.118f, 7.262f)
                horizontalLineToRelative(1.049f)
                verticalLineToRelative(9.476f)
                horizontalLineToRelative(-1.049f)
                close()
            }
        }.build()

        return _Next!!
    }

@Suppress("ObjectPropertyName")
private var _Next: ImageVector? = null
