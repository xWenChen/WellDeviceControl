package com.wellcherish.welldevicecontrol.init

import com.wellcherish.welldevicecontrol.feature.home.route.HomeRoute
import com.wellcherish.welldevicecontrol.third.router.wellrouter.Router

object AppInitManager {
    const val TAG = "AppInitManager"

    fun config() {
        Router.registerRoute(HomeRoute)
    }
}