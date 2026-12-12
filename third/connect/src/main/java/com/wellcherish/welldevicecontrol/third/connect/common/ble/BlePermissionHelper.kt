package com.wellcherish.welldevicecontrol.third.connect.common.ble

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

object BlePermissionHelper {
    /**
     * 获取需要检查的动态权限
     *
     * Android 12 及以上（Build.VERSION.SDK_INT >= Build.VERSION_CODES.S，API 31+）：
     *
     * - 扫描：Manifest.permission.BLUETOOTH_SCAN（若 Manifest 声明 android:usesPermissionFlags="neverForLocation" 且不推导位置，通常无需额外申请定位权限）。
     *
     * - 连接/读写 GATT/获取已配对或设备名称等操作：Manifest.permission.BLUETOOTH_CONNECT（如果扫描后紧接着要连接设备，建议一起检查并申请）。
     *
     * Android 11 及以下（Build.VERSION.SDK_INT < Build.VERSION_CODES.S，API 30 及以下）：
     *
     * - 扫描：Manifest.permission.ACCESS_FINE_LOCATION（部分场景可用 ACCESS_COARSE_LOCATION，但 BLE 扫描通常建议用 ACCESS_FINE_LOCATION 以避免系统限制）。
     * */
    fun requiredPermissions(includeConnect: Boolean = true): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            buildList {
                add(Manifest.permission.BLUETOOTH_SCAN)
                if (includeConnect) {
                    add(Manifest.permission.BLUETOOTH_CONNECT)
                }
            }
        } else {
            listOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    suspend fun missingPermissions(context: Context, includeConnect: Boolean = true): List<String> {
        return requiredPermissions(includeConnect).filter { permission ->
            ContextCompat.checkSelfPermission(context, permission) !=
                PackageManager.PERMISSION_GRANTED
        }
    }
}