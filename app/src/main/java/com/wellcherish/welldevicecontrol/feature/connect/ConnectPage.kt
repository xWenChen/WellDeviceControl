package com.wellcherish.welldevicecontrol.feature.connect

import android.content.res.Configuration
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import com.wellcherish.welldevicecontrol.common.ui.theme.AppTheme
import com.wellcherish.welldevicecontrol.third.log.WLog
import com.wellcherish.welldevicecontrol.utils.findNavHostController

/**
 * 连接内容尚未接入时，为拖动条下方预留的弹层高度。
 */
private val ConnectPlaceholderHeight = 96.dp

private const val TAG = "ConnectPage"

/**
 * 以底部操作面板承载后续连接内容。
 * @param viewModel 当前连接会话的业务模型，默认由连接路由条目持有。
 * @return 无返回值（Unit），展示连接弹层。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectPage(
    viewModel: ConnectViewModel = viewModel(),
) {
    // 导航宿主负责返回来源页面。
    val controller = findNavHostController()
    // 记录本面板所属的导航条目，防止关闭动画结束时误退其他页面。
    val entry = LocalViewModelStoreOwner.current as? NavBackStackEntry
    ModalBottomSheet(
        onDismissRequest = {
            if (controller == null) {
                WLog.e(TAG, "onDismissRequest, NavHostController null")
                return@ModalBottomSheet
            }
            if (entry != null && controller.currentBackStackEntry === entry) {
                viewModel.onDismissResult(controller.popBackStack())
            } else {
                viewModel.onDismissResult(false)
            }
        }
    ) {
        Spacer(Modifier.height(ConnectPlaceholderHeight))
    }
}

/**
 * 使用本地主题预览连接弹层的日间和夜间外观。
 * 无参数。
 * @return 无返回值（Unit），仅供设计预览。
 */
@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ConnectPagePreview() {
    AppTheme {
        ConnectPage()
    }
}
