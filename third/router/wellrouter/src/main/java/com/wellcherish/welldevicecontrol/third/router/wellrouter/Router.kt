package com.wellcherish.welldevicecontrol.third.router.wellrouter

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.wellcherish.welldevicecontrol.third.router.wellrouter.param.IRoute
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

// 提供 CompositionLocal，方便深层组件按需读取（非必需）
val LocalNavController = staticCompositionLocalOf<NavHostController> {
    error("NavController 尚未在 CompositionLocalProvider 中提供")
}

object Router {
    private val lock = ReentrantLock()
    /**
     * 路由到具体类型的映射。
     * */
    private val routeMap = hashMapOf<String, IRoute>()

    @SuppressLint("StaticFieldLeak")
    @Volatile
    private var navController: NavHostController? = null

    /**
     * 绑定进入组合的导航宿主。
     * @param controller 由当前导航宿主持有的控制器。
     * @return 无返回值（Unit）。
     */
    private fun bindController(controller: NavHostController) {
        navController = controller
    }

    /**
     * 仅在宿主仍持有该控制器时解除绑定。
     * @param controller 由当前导航宿主持有的控制器。
     * @return 无返回值（Unit）。
     */
    private fun unbindController(controller: NavHostController) {
        if (navController === controller) {
            navController = null
        }
    }

    // 应用初始化时调用。
    /**
     * 按路由地址登记目的地，相同地址覆盖旧实例。
     * @param route 要按自身地址注册的页面路由。
     * @return 无返回值（Unit）。
     */
    fun registerRoute(route: IRoute) {
        lock.withLock {
            routeMap[route.route] = route
        }
    }

    /**
     * 安装导航控制器并将已注册页面加入导航图。
     * @param initRoute 导航图最先展示的目的地。
     * @return 无返回值（Unit）。
     */
    @Composable
    fun WDCNavHost(initRoute: IRoute) {
        val navController = rememberNavController()

        DisposableEffect(navController) {
            bindController(navController)
            onDispose {
                unbindController(navController)
            }
        }

        CompositionLocalProvider(LocalNavController provides navController) {
            NavHost(
                navController = navController,
                startDestination = initRoute,
            ) {
                routeMap.forEach { (route, routeParam) ->
                    routeParam.page(this)
                }
            }
        }
    }

    /**
     * 按已注册的路由地址请求跳转。
     * @param route 已注册的目的地地址，允许为空。
     * @return 找到目标并已发起导航时为 true，地址为空、未注册或控制器不可用时为 false。
     */
    @Composable
    fun go(route: String?): Boolean {
        route ?: return false
        val route = routeMap[route] ?: return false
        navController?.navigate(route) ?: return false
        return true
    }

    /**
     * 请求跳转到指定目的地。
     * @param route 目标路由实例。
     * @return 已向控制器发起导航时为 true，未提供目标或控制器不可用时为 false。
     */
    @Composable
    fun go(route: IRoute?): Boolean {
        route ?: return false
        navController?.navigate(route) ?: return false
        return true
    }
}
