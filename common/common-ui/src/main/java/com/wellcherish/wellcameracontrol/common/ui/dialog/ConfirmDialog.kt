package com.wellcherish.wellcameracontrol.common.ui.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * 内容区与卡片边缘的距离，同时决定按钮行的左右留白。
 */
private val DialogContentInset = 24.dp

/**
 * 常规宽度下每个操作按钮的目标宽度，窄屏时两个按钮等比例收缩。
 */
private val ActionButtonWidth = 112.dp

/**
 * 操作按钮的可点击高度。
 */
private val ActionButtonHeight = 48.dp

/**
 * 两个操作按钮间的距离。
 */
private val ActionButtonSpacing = 8.dp

/**
 * 两种按钮使用相同的水平内边距，为文案保留一致的可用宽度。
 */
private val ActionButtonPadding = PaddingValues(horizontal = 8.dp)

/**
 * 显示带标题、可滚动正文和操作按钮的确认弹窗。调用方负责维护弹窗的显示状态。
 *
 * @param title 弹窗顶部居中显示的标题。
 * @param modifier 应用于弹窗卡片的修饰符。
 * @param message 标题下方的正文。
 * @param confirmText 确认按钮文案。
 * @param cancelText 取消按钮文案，传入 null 时隐藏取消按钮。
 * @param onConfirm 点击确认时执行，正常返回后组件继续调用 onDismiss。
 * @param onDismiss 请求关闭弹窗时执行。确认完成、点击取消或允许的返回键及外部点击均会触发。
 * @param isError 为 true 时，确认按钮使用主题中的错误色。
 * @param dismissOnBackPress 是否允许按系统返回键触发关闭请求。
 * @param dismissOnClickOutside 是否允许点击弹窗外部触发关闭请求。
 */
@Composable
fun ConfirmDialog(
    title: String,
    modifier: Modifier = Modifier,
    message: String = "",
    confirmText: String = "确认",
    cancelText: String? = "取消",
    onConfirm: () -> Unit = {},
    onDismiss: () -> Unit = {},
    isError: Boolean = false,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true
) {
    val colorScheme = MaterialTheme.colorScheme
    val confirmButtonColor = if (isError) {
        colorScheme.error
    } else {
        colorScheme.primary
    }
    val confirmButtonTextColor = if (isError) {
        colorScheme.onError
    } else {
        colorScheme.onPrimary
    }

    // 预览画布和运行时窗口共用同一份卡片内容。
    val cardContent: @Composable () -> Unit = {
        // Material / Material You 弹窗卡片：优先用 Surface，便于传递样式。
        Surface(
            // 手机上左右各留 24.dp，平板上卡片居中且最多宽 560.dp。尺寸约束是从上到下生效的。
            modifier = modifier
                .widthIn(min = 280.dp, max = 560.dp)
                .padding(horizontal = 24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp), // M3 弹窗标准大圆角,
            // M3 推荐使用 surfaceContainerHigh 作为浮层弹窗表面色
            color = colorScheme.surfaceContainerHigh,
            contentColor = colorScheme.onSurface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(DialogContentInset)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall, // 24.sp
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                // 正文超长时可滚动，保证标题与按钮始终可见
                Box(
                    modifier = Modifier
                        .weight(weight = 1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium, // 14.sp
                        color = colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ActionButtonSpacing, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 等权分配可用空间；空间充足时按钮宽度封顶，单个按钮也保持居中。
                    val actionModifier = Modifier
                        .weight(1f, fill = false)
                        .width(ActionButtonWidth)
                        .height(ActionButtonHeight)
                    if (cancelText != null) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = actionModifier,
                            contentPadding = ActionButtonPadding,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = colorScheme.primary
                            )
                        ) {
                            Text(text = cancelText, textAlign = TextAlign.Center)
                        }
                    }
                    Button(
                        modifier = actionModifier,
                        contentPadding = ActionButtonPadding,
                        onClick = {
                            onConfirm()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = confirmButtonColor,
                            contentColor = confirmButtonTextColor
                        )
                    ) {
                        Text(text = confirmText, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }

    if (LocalInspectionMode.current) {
        Box(contentAlignment = Alignment.Center) {
            cardContent()
        }
    } else {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = dismissOnBackPress,
                dismissOnClickOutside = dismissOnClickOutside
            ),
            content = cardContent
        )
    }
}

/**
 * 使用静态文案预览断开相机连接时的确认弹窗。
 */
@Preview(name = "断开相机连接", showBackground = true, widthDp = 360, heightDp = 320)
@Composable
private fun ConfirmDialogPreview() {
    MaterialTheme {
        ConfirmDialog(
            title = "断开相机连接？",
            message = "断开后需要重新连接才能控制相机。",
            confirmText = "断开连接"
        )
    }
}
