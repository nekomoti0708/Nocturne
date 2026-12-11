package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.Settings: ImageVector
    get() {
        if (_Settings != null) {
            return _Settings!!
        }
        _Settings = ImageVector.Builder(
            name = "Settings",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 5f
            ) {
                moveTo(12f, 12f)
                moveToRelative(-5.05f, 0f)
                arcToRelative(5.05f, 5.05f, 0f, isMoreThanHalf = true, isPositiveArc = true, 10.1f, 0f)
                arcToRelative(5.05f, 5.05f, 0f, isMoreThanHalf = true, isPositiveArc = true, -10.1f, 0f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(9.995f, 2.588f)
                lineTo(14.005f, 2.588f)
                curveTo(14.558f, 2.588f, 15.005f, 3.036f, 15.005f, 3.588f)
                lineTo(15.005f, 5.511f)
                curveTo(15.005f, 6.064f, 14.558f, 6.511f, 14.005f, 6.511f)
                lineTo(9.995f, 6.511f)
                curveTo(9.442f, 6.511f, 8.995f, 6.064f, 8.995f, 5.511f)
                lineTo(8.995f, 3.588f)
                curveTo(8.995f, 3.036f, 9.442f, 2.588f, 9.995f, 2.588f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(9.995f, 17.489f)
                lineTo(14.005f, 17.489f)
                curveTo(14.558f, 17.489f, 15.005f, 17.936f, 15.005f, 18.489f)
                lineTo(15.005f, 20.412f)
                curveTo(15.005f, 20.964f, 14.558f, 21.412f, 14.005f, 21.412f)
                lineTo(9.995f, 21.412f)
                curveTo(9.442f, 21.412f, 8.995f, 20.964f, 8.995f, 20.412f)
                lineTo(8.995f, 18.489f)
                curveTo(8.995f, 17.936f, 9.442f, 17.489f, 9.995f, 17.489f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(2.846f, 9.03f)
                lineTo(4.851f, 5.557f)
                curveTo(5.128f, 5.079f, 5.739f, 4.915f, 6.217f, 5.191f)
                lineTo(7.883f, 6.153f)
                curveTo(8.362f, 6.429f, 8.525f, 7.041f, 8.249f, 7.519f)
                lineTo(6.244f, 10.992f)
                curveTo(5.968f, 11.471f, 5.356f, 11.634f, 4.878f, 11.358f)
                lineTo(3.212f, 10.397f)
                curveTo(2.734f, 10.12f, 2.57f, 9.509f, 2.846f, 9.03f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(15.751f, 16.481f)
                lineTo(17.756f, 13.008f)
                curveTo(18.032f, 12.529f, 18.644f, 12.366f, 19.122f, 12.642f)
                lineTo(20.788f, 13.603f)
                curveTo(21.266f, 13.88f, 21.43f, 14.491f, 21.154f, 14.97f)
                lineTo(19.149f, 18.443f)
                curveTo(18.872f, 18.921f, 18.261f, 19.085f, 17.783f, 18.809f)
                lineTo(16.117f, 17.847f)
                curveTo(15.638f, 17.571f, 15.475f, 16.959f, 15.751f, 16.481f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(19.149f, 5.557f)
                lineTo(21.154f, 9.03f)
                curveTo(21.43f, 9.509f, 21.266f, 10.12f, 20.788f, 10.397f)
                lineTo(19.122f, 11.358f)
                curveTo(18.644f, 11.634f, 18.032f, 11.471f, 17.756f, 10.992f)
                lineTo(15.751f, 7.519f)
                curveTo(15.475f, 7.041f, 15.638f, 6.429f, 16.117f, 6.153f)
                lineTo(17.783f, 5.191f)
                curveTo(18.261f, 4.915f, 18.872f, 5.079f, 19.149f, 5.557f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.244f, 13.008f)
                lineTo(8.249f, 16.481f)
                curveTo(8.525f, 16.959f, 8.362f, 17.571f, 7.883f, 17.847f)
                lineTo(6.217f, 18.809f)
                curveTo(5.739f, 19.085f, 5.128f, 18.921f, 4.851f, 18.443f)
                lineTo(2.846f, 14.97f)
                curveTo(2.57f, 14.491f, 2.734f, 13.88f, 3.212f, 13.603f)
                lineTo(4.878f, 12.642f)
                curveTo(5.356f, 12.366f, 5.968f, 12.529f, 6.244f, 13.008f)
                close()
            }
        }.build()

        return _Settings!!
    }

@Suppress("ObjectPropertyName")
private var _Settings: ImageVector? = null
