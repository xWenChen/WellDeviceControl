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

    private fun bindController(controller: NavHostController) {
        navController = controller
    }

    private fun unbindController(controller: NavHostController) {
        if (navController === controller) {
            navController = null
        }
    }

    // 应用初始化时调用。
    fun registerRoute(route: IRoute) {
        lock.withLock {
            routeMap[route.route] = route
        }
    }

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

    @Composable
    fun go(route: String?): Boolean {
        route ?: return false
        val route = routeMap[route] ?: return false
        navController?.navigate(route) ?: return false
        return true
    }

    @Composable
    fun go(route: IRoute?): Boolean {
        route ?: return false
        navController?.navigate(route) ?: return false
        return true
    }
}
