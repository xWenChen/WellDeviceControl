package com.wellcherish.welldevicecontrol.third.connect.common.ble

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

object BlePermissionHelper {
    /**
     * 返回 BLE 扫描和广播所需的动态权限。Android 12 起分别检查扫描和广播权限，
     * Android 11 及以下仅扫描需要动态定位权限，广播使用清单中的普通权限。
     * @param includeConnect 是否同时检查 Android 12 及以上的蓝牙连接权限。
     */
    fun requiredPermissions(includeConnect: Boolean = true): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            buildList {
                add(Manifest.permission.BLUETOOTH_SCAN)
                add(Manifest.permission.BLUETOOTH_ADVERTISE)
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
