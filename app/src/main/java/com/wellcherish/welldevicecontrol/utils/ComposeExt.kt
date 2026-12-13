package com.wellcherish.welldevicecontrol.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.navigation.NavHostController
import com.wellcherish.welldevicecontrol.third.router.wellrouter.LocalNavController

/**
 * LocalInspectionMode.current 是 Compose 提供的一个布尔值，用于判断当前组件是否运行在设计检查环境中，
 * 最常见的就是 Android Studio 的 @Preview 预览。
 * */
@Composable
fun isPreview(): Boolean = LocalInspectionMode.current

// 设计预览没有应用导航图，仅在运行时获取首页的导航控制器。
@Composable
fun findNavHostController(): NavHostController? {
    return if (isPreview()) {
        null
    } else {
        LocalNavController.current
    }
}