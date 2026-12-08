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

    override fun toUrl(): String {
        return URL
    }

    override fun fromUrl(url: String?): HomeRoute {
        return this
    }

    override fun page(builder: NavGraphBuilder) {
        builder.composable<HomeRoute> {
            HomePage()
        }
    }
}