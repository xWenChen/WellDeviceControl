package com.wellcherish.welldevicecontrol.feature.home.route

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wellcherish.welldevicecontrol.feature.home.HomePage
import com.wellcherish.welldevicecontrol.third.router.wellrouter.param.IRoute
import com.wellcherish.welldevicecontrol.third.router.wellrouter.wdcProto
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute : IRoute {
    const val URL = "${wdcProto}home"

    override val route = URL

    /**
     * 获取当前路由地址。
     * 无参数。
     * @return 当前路由用于导航的地址字符串。
     */
    override fun toUrl(): String {
        return URL
    }

    /**
     * 将业务地址映射为路由对象。
     * @param url 传入的地址；首页没有路由参数，忽略此值。
     * @return 首页单例本身，包括传入地址为空的情况。
     */
    override fun fromUrl(url: String?): HomeRoute {
        return this
    }

    /**
     * 将首页注册为导航目的地。
     * @param builder 用于注册目的地的导航图构建器。
     * @return 无返回值（Unit），完成首页注册。
     */
    override fun page(builder: NavGraphBuilder) {
        builder.composable<HomeRoute> {
            HomePage()
        }
    }

}
