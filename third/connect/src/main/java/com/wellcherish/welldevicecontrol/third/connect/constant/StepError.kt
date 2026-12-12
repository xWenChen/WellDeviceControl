package com.wellcherish.welldevicecontrol.third.connect.constant

import android.Manifest
import android.os.Build

enum class StepError {
    // 无错误
    NoError,
    // step类型找不到
    NotFoundStep,
    // Android 12+, ble 扫描权限未开启。
    NoBleScanPermission,
    // Android 12+, ble 连接权限未开启。
    NoBleConnectPermission,
    // Android 12 以下，ble 权限未给到。
    NoBleLocationPermission,
    // ble 的系统开关未开。
    BleSystemSwitchClosed,
    /**
     * 调用方要求的权限缺失且没有专用错误映射。
     */
    PermissionDenied;

    companion object {
        val permissionErrorMap = buildMap {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                this[Manifest.permission.BLUETOOTH_SCAN] = NoBleScanPermission
                this[Manifest.permission.BLUETOOTH_CONNECT] = NoBleConnectPermission
            } else {
                this[Manifest.permission.ACCESS_FINE_LOCATION] = NoBleLocationPermission
            }
        }
    }
}