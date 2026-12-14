package com.example.nocturne.GUI.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * 汎用的で自由度の高いダイアログ表示コンポーネント (Material 3 準拠)
 *
 * @param visible ダイアログの表示/非表示状態
 * @param onDismissRequest ダイアログ外のタップや戻るボタン押下時のコールバック
 * @param title ダイアログのタイトル
 * @param message 本文テキスト（省略可）
 * @param confirmText 確定/Yes ボタンのテキスト（デフォルト "Yes"）
 * @param dismissText キャンセル/No ボタンのテキスト（デフォルト "No"）
 * @param onConfirm 確定/Yes ボタン押下時の処理（null の場合はボタン非表示）
 * @param onDismiss キャンセル/No ボタン押下時の処理（null の場合はボタン非表示）
 * @param icon タイトル上のアイコン（省略可）
 * @param content カスタムUIを描画できるスロット（スライダーや入力欄などを自由に配置可能）
 */
@Composable
fun CustomDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    confirmText: String? = "Yes",
    dismissText: String? = "No",
    onConfirm: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    icon: ImageVector? = null,
    content: (@Composable () -> Unit)? = null
) {
    if (!visible) return

    AlertDialog(
        onDismissRequest = onDismissRequest,
        icon = icon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!message.isNullOrBlank()) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (content != null) {
                    if (!message.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    content()
                }
            }
        },
        confirmButton = {
            if (onConfirm != null && !confirmText.isNullOrBlank()) {
                Button(
                    onClick = {
                        onConfirm()
                        onDismissRequest()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(confirmText)
                }
            }
        },
        dismissButton = {
            if (onDismiss != null && !dismissText.isNullOrBlank()) {
                TextButton(
                    onClick = {
                        onDismiss()
                        onDismissRequest()
                    }
                ) {
                    Text(
                        text = dismissText,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    )
}

/**
 * 簡易呼び出し用の Confirm ダイアログ (Yes/No ダイアログ)
 */
@Composable
fun ConfirmDialog(
    visible: Boolean,
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = "Yes",
    dismissText: String = "No"
) {
    CustomDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        title = title,
        message = message,
        confirmText = confirmText,
        dismissText = dismissText,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}
