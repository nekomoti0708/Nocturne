package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Eq: ImageVector
    get() {
        if (_Eq != null) {
            return _Eq!!
        }
        _Eq = ImageVector.Builder(
            name = "Eq",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(3.621f, 12f)
                lineTo(13.819f, 12f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(15.011f, 12f)
                lineTo(20.379f, 12f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(3.621f, 6.157f)
                lineTo(7.679f, 6.157f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(8.591f, 6.157f)
                lineTo(20.379f, 6.157f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(3.621f, 17.843f)
                lineTo(11.419f, 17.843f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(12.401f, 17.843f)
                lineTo(20.379f, 17.843f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(9.599f, 3.589f)
                lineTo(9.599f, 8.724f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(16f, 9.433f)
                lineTo(16f, 14.567f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f
            ) {
                moveTo(13f, 15.276f)
                lineTo(13f, 20.411f)
            }
        }.build()

        return _Eq!!
    }

@Suppress("ObjectPropertyName")
private var _Eq: ImageVector? = null
