package com.example.nocturne.GUI.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Icons.MusicIcon: ImageVector
    get() {
        if (_MusicIcon != null) {
            return _MusicIcon!!
        }
        _MusicIcon = ImageVector.Builder(
            defaultWidth = 24.dp,   // 呼び出し側で Modifier.size(64.dp) を指定するなら 24.dp のままでOK
            defaultHeight = 24.dp,
            viewportWidth = 16f,    // ← 24f から 16f に減らす（余白を削って中身を大きくする）
            viewportHeight = 16f    // ← 24f から 16f に減らす
        ).apply {

            group(
                translationX = -4f,
                translationY = -4f
            ) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(5.987f, 7.993f)
                    lineTo(15.626f, 7.993f)
                    curveTo(15.936f, 7.993f, 16.187f, 8.244f, 16.187f, 8.554f)
                    lineTo(16.187f, 15.446f)
                    curveTo(16.187f, 15.756f, 15.936f, 16.007f, 15.626f, 16.007f)
                    lineTo(5.987f, 16.007f)
                    curveTo(5.677f, 16.007f, 5.426f, 15.756f, 5.426f, 15.446f)
                    lineTo(5.426f, 8.554f)
                    curveTo(5.426f, 8.244f, 5.677f, 7.993f, 5.987f, 7.993f)
                    close()
                }
                path(fill = SolidColor(Color.Black)) {
                    moveTo(15.91f, 12.169f)
                    lineTo(18.558f, 15.781f)
                    curveTo(18.721f, 16.004f, 19.075f, 15.888f, 19.075f, 15.611f)
                    lineTo(19.075f, 8.389f)
                    curveTo(19.075f, 8.112f, 18.721f, 7.996f, 18.558f, 8.219f)
                    lineTo(15.91f, 11.831f)
                    curveTo(15.837f, 11.932f, 15.837f, 12.068f, 15.91f, 12.169f)
                    close()
                }
            }
        }.build()

        return _MusicIcon!!
    }

@Suppress("ObjectPropertyName")
private var _MusicIcon: ImageVector? = null
