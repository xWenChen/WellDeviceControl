package com.wellcherish.wellcameracontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.wellcherish.wellcameracontrol.common.ui.theme.AppTheme
import com.wellcherish.wellcameracontrol.feature.home.HomePage
import com.wellcherish.wellcameracontrol.third.log.WLog

/**
 * 应用的主窗口入口。
 */
class MainActivity : ComponentActivity() {
    /**
     * 初始化主窗口并启用边到边显示。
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
                HomePage()
            }
        }
    }

    companion object {
        private  const val TAG = "MainActivityMainActivity"
    }
}
