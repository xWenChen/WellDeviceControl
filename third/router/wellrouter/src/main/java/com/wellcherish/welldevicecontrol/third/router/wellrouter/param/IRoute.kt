package com.wellcherish.welldevicecontrol.third.router.wellrouter.param

import androidx.navigation.NavGraphBuilder
import kotlinx.serialization.Serializable

@Serializable
interface IRoute {
    val route: String
    fun toUrl(): String
    fun fromUrl(url: String?): IRoute

    fun page(builder: NavGraphBuilder)
}