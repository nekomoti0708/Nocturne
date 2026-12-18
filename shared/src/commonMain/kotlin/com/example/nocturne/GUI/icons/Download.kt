package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Download: ImageVector
    get() {
        if (_Download != null) {
            return _Download!!
        }
        _Download = ImageVector.Builder(
            name = "Download",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.3f
            ) {
                moveTo(4.25f, 19.548f)
                lineTo(19.75f, 19.548f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.3f
            ) {
                moveTo(5.108f, 14.543f)
            }
            path(
                fill = SolidColor(Color.White),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.3f
            ) {
                moveTo(12.02f, 3.513f)
                lineTo(12.02f, 16.505f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.3f
            ) {
                moveTo(6.382f, 10.822f)
                lineTo(12.385f, 16.814f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.3f
            ) {
                moveTo(17.697f, 10.752f)
                lineTo(11.834f, 16.657f)
            }
        }.build()

        return _Download!!
    }

@Suppress("ObjectPropertyName")
private var _Download: ImageVector? = null
