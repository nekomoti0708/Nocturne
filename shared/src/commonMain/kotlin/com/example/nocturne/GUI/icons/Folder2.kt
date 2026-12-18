package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Folder2: ImageVector
    get() {
        if (_Folder2 != null) {
            return _Folder2!!
        }
        _Folder2 = ImageVector.Builder(
            name = "Folder2",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.5f
            ) {
                moveTo(3.116f, 8.547f)
                lineTo(19.834f, 8.547f)
                curveTo(20.414f, 8.547f, 20.884f, 9.017f, 20.884f, 9.597f)
                lineTo(20.884f, 17.817f)
                curveTo(20.884f, 18.397f, 20.414f, 18.867f, 19.834f, 18.867f)
                lineTo(4.166f, 18.867f)
                curveTo(3.586f, 18.867f, 3.116f, 18.397f, 3.116f, 17.817f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.5f
            ) {
                moveTo(4.116f, 5.133f)
                lineTo(11.914f, 5.133f)
                curveTo(12.466f, 5.133f, 12.914f, 5.58f, 12.914f, 6.133f)
                lineTo(12.914f, 8.547f)
                lineTo(3.116f, 8.547f)
                lineTo(3.116f, 6.133f)
                curveTo(3.116f, 5.58f, 3.564f, 5.133f, 4.116f, 5.133f)
                close()
            }
        }.build()

        return _Folder2!!
    }

@Suppress("ObjectPropertyName")
private var _Folder2: ImageVector? = null
