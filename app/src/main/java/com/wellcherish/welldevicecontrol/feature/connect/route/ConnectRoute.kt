package com.wellcherish.welldevicecontrol.feature.connect.route

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.dialog
import com.wellcherish.welldevicecontrol.feature.connect.ConnectPage
import com.wellcherish.welldevicecontrol.third.router.wellrouter.param.IRoute
import com.wellcherish.welldevicecontrol.third.router.wellrouter.wdcProto
import kotlinx.serialization.Serializable

/**
 * 将连接页注册为浮层目的地，保留下层页面及其状态。
 */
@Serializable
object ConnectRoute : IRoute {
    /**
     * 连接弹层在应用路由表中的唯一地址。
     */
    const val URL = "${wdcProto}connect"

    /**
     * 导航宿主的窗口不额外压暗背景，遮罩由底部面板绘制。
     */
    private const val NO_DIM = 0f

    /**
     * 供路由表索引连接页的地址。
     */
    override val route = URL

    /**
     * 获取连接页地址，无参数。
     * @return 不含参数的连接弹层地址。
     */
    override fun toUrl(): String = URL

    /**
     * 解析已匹配到连接页的地址。
     * @param url 原始地址，连接页无需解析参数，允许为空。
     * @return 始终返回连接路由单例。
     */
    override fun fromUrl(url: String?): ConnectRoute = this

    /**
     * 注册连接弹层并由底部面板统一绘制遮罩。
     * @param builder 应用导航图构建器。
     * @return 无返回值（Unit），完成浮层目的地注册。
     */
    override fun page(builder: NavGraphBuilder) {
        builder.dialog<ConnectRoute> { entry ->
            // 外层导航窗口仅用于保留来源页，避免叠加两层遮罩。
            val hostView = LocalView.current
            LaunchedEffect(entry, hostView) {
                // 关闭外层 Dialog 的背景变暗效果，只保留 ModalBottomSheet 自己的遮罩。
                (hostView.parent as? DialogWindowProvider)?.window?.setDimAmount(NO_DIM)
            }
            ConnectPage()
        }
    }
}
