package com.wellcherish.welldevicecontrol.common.ui.dialog

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * 两种按钮使用相同的水平内边距，为文案保留一致的可用宽度。
 */
private val ActionButtonPadding = PaddingValues(horizontal = 8.dp)


/**
 * 有文案时绘制对话框操作按钮。
 * @param buttonText 按钮文案，为空或空串时跳过绘制。
 * @param colors 按钮在各交互状态下使用的颜色。
 * @param onClick 用户点击按钮时执行的业务操作。
 * @param modifier 应用于按钮的布局与交互修饰符。
 * @return 无返回值（Unit）。
 */
@Composable
fun ConfirmDialogButton(
    buttonText: String?,
    colors: ButtonColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (buttonText.isNullOrEmpty()) {
        return
    }
    TextButton(
        modifier = modifier,
        onClick = onClick,
        contentPadding = ActionButtonPadding,
        colors = colors
    ) {
        Text(text = buttonText, textAlign = TextAlign.Center)
    }
}
