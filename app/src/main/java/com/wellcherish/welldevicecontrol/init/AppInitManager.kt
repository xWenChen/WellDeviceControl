package com.wellcherish.welldevicecontrol.init

import com.wellcherish.welldevicecontrol.feature.connect.route.ConnectRoute
import com.wellcherish.welldevicecontrol.feature.home.route.HomeRoute
import com.wellcherish.welldevicecontrol.third.router.wellrouter.Router

object AppInitManager {
    const val TAG = "AppInitManager"

    /**
     * 在应用启动时注册首页和连接弹层路由。
     * 无参数。
     * @return 无返回值（Unit）。
     */
    fun config() {
        Router.registerRoute(HomeRoute)
        Router.registerRoute(ConnectRoute)
    }
}
