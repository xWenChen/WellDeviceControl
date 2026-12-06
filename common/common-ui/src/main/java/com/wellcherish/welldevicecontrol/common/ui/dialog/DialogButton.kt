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