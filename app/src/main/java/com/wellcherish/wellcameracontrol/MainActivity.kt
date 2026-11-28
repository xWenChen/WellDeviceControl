package com.wellcherish.wellcameracontrol

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge

/**
 * 应用的主窗口入口。
 */
class MainActivity : ComponentActivity() {
    /**
     * 初始化主窗口并启用边到边显示。
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.i(MainActivity::class.java.simpleName, "主窗口初始化完成")
    }
}
