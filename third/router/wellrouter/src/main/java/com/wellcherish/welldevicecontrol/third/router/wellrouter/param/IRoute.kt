package com.wellcherish.welldevicecontrol.third.router.wellrouter.param

import androidx.navigation.NavGraphBuilder
import kotlinx.serialization.Serializable

@Serializable
interface IRoute {
    val route: String
    /**
     * 获取当前路由地址。
     * 无参数。
     * @return 当前路由用于导航的地址字符串。
     */
    fun toUrl(): String
    /**
     * 将业务地址映射为路由对象。
     * @param url 用于解析路由的地址，可为空。
     * @return 按该路由实现解释地址后得到的路由对象。
     */
    fun fromUrl(url: String?): IRoute

    /**
     * 向导航图注册该路由的页面。
     * @param builder 用于注册目的地的导航图构建器。
     * @return 无返回值（Unit）。
     */
    fun page(builder: NavGraphBuilder)
}
