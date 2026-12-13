package com.wellcherish.welldevicecontrol.feature.home

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wellcherish.welldevicecontrol.R
import com.wellcherish.welldevicecontrol.common.ui.TitleBar
import com.wellcherish.welldevicecontrol.common.ui.theme.AppTheme
import com.wellcherish.welldevicecontrol.feature.connect.route.ConnectRoute
import com.wellcherish.welldevicecontrol.third.log.WLog
import com.wellcherish.welldevicecontrol.utils.findNavHostController

/**
 * 首页角色按钮之间以及内容区边缘的留白。
 */
private val HomeSpacing = 16.dp

/**
 * 记录首页角色选择事件的日志标签。
 */
private const val HOME_TAG = "HomePage"

/**
 * 展示首页角色入口，选择控制端时打开连接弹层。
 * @param title 首页标题栏显示的文字。
 * @param controlText 控制端按钮的标签。
 * @param deviceText 设备端按钮的标签。
 * @return 无返回值（Unit），展示首页并处理角色选择。
 */
@Composable
fun HomePage(
    title: String = stringResource(R.string.home),
    controlText: String = stringResource(R.string.home_controller),
    deviceText: String = stringResource(R.string.home_device),
) {

    val controller = findNavHostController()
    // 首页背景和内容随当前主题变化。
    val colorScheme = MaterialTheme.colorScheme
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface,
        topBar = {
            TitleBar(title) {
                // 首页是根页面，无上一级页面。
            }
        }
    ) { innerPadding ->
        // innerPadding 为标题栏和系统栏预留空间。
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(innerPadding)
                .padding(HomeSpacing),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(HomeSpacing, Alignment.CenterVertically)
        ) {
            HomeRoleButton(controlText) {
                WLog.i(HOME_TAG, "用户选择控制端")
                if (controller == null) {
                    WLog.d(HOME_TAG, "首页预览跳过连接弹层导航")
                    return@HomeRoleButton
                }
                controller.navigate(ConnectRoute) {
                    launchSingleTop = true
                }
                WLog.i(HOME_TAG, "已发起连接弹层导航")
            }
            HomeRoleButton(deviceText) {
                WLog.i(HOME_TAG, "用户选择设备端")
            }
        }
    }
}

/**
 * 使用本地文案预览首页，无需应用导航图。
 * 无参数。
 * @return 无返回值（Unit），展示首页的日间和夜间预览。
 */
@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomePagePreview() {
    AppTheme {
        HomePage(
            "这是标题",
            "我是控制端",
            "我是设备端"
        )
    }
}
