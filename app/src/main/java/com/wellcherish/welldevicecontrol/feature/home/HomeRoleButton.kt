package com.wellcherish.welldevicecontrol.feature.home

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wellcherish.welldevicecontrol.R
import com.wellcherish.welldevicecontrol.common.ui.theme.AppTheme

/**
 * 首页角色按钮的轮廓线宽，单位为 dp。
 */
private val RoleButtonBorderWidth = 1.5.dp

/**
 * 使用当前主题的主色系绘制浅底、深色文字和描边的角色按钮。
 * @param text 用于区分目标角色的按钮文字。
 * @param onClick 用户选择该角色时通知首页处理。
 * @return 无返回值（Unit）。
 */
@Composable
internal fun HomeRoleButton(text: String, onClick: () -> Unit) {
    // 使用页面实际生效的主题配色，包括系统动态配色。
    val scheme = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(RoleButtonBorderWidth, scheme.onPrimaryContainer),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = scheme.primaryContainer,
            contentColor = scheme.onPrimaryContainer
        )
    ) {
        Text(text = text)
    }
}

/**
 * 在本地深浅主题下预览角色按钮的文字、填充与轮廓。
 * 无参数。
 * @return 无返回值（Unit）。
 */
@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeRoleButtonPreview() {
    AppTheme {
        HomeRoleButton(stringResource(R.string.home_controller)) {
            // 预览中只展示按钮样式。
        }
    }
}
