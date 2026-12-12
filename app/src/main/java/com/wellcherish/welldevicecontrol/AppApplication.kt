package com.wellcherish.welldevicecontrol

import android.app.Application
import com.wellcherish.welldevicecontrol.init.AppInitManager

class AppApplication : Application() {
    /**
     * 在应用进程创建时注册业务路由。
     * 无参数。
     * @return 无返回值（Unit）。
     */
    override fun onCreate() {
        super.onCreate()
        // 注册路由
        AppInitManager.config()
    }
}
