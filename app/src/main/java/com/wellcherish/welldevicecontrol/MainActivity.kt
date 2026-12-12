package com.wellcherish.welldevicecontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.wellcherish.welldevicecontrol.common.ui.theme.AppTheme
import com.wellcherish.welldevicecontrol.feature.home.route.HomeRoute
import com.wellcherish.welldevicecontrol.third.router.wellrouter.Router
import com.wellcherish.welldevicecontrol.third.log.WLog

/**
 * 应用的主窗口入口。
 */
class MainActivity : ComponentActivity() {
    /**
     * 初始化主窗口，启用边到边显示，并以首页路由启动导航宿主。
     * @param savedInstanceState 系统保存的窗口状态，首次创建时为空。
     * @return 无返回值（Unit）。
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 设置系统状态栏和导航栏，浅色和深色的遮罩色。
        val transparentColor = Color.Transparent.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = transparentColor,
                darkScrim = transparentColor
            ),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = transparentColor,
                darkScrim = transparentColor
            )
        )
        WLog.i(TAG, "主窗口初始化完成")
        setContent {
            AppTheme {
                Router.WDCNavHost(initRoute = HomeRoute)
            }
        }
    }

    companion object {
        private  const val TAG = "MainActivityMainActivity"
    }
}
