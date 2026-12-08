package com.wellcherish.welldevicecontrol

import android.app.Application
import com.wellcherish.welldevicecontrol.init.AppInitManager

class AppApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 注册路由
        AppInitManager.config()
    }
}