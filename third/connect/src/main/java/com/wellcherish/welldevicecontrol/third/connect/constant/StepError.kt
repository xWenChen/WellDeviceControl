package com.wellcherish.welldevicecontrol.third.connect.constant

import android.Manifest
import android.os.Build

enum class StepError {
    // 无错误
    NoError,
    // step类型找不到
    NotFoundStep,
    /**
     * 步骤未能正常交付结果。
     */
    StepFailed,
    // Android 12+, ble 扫描权限未开启。
    NoBleScanPermission,
    /**
     * 设备端未获准发布 BLE 广播。
     */
    NoBleAdvertisePermission,
    /**
     * 广播器不可用或系统拒绝启动。
     */
    BleAdvertiseFailed,
    /**
     * 扫描器不可用或扫描失败。
     */
    BleScanFailed,
    /**
     * 在发现时限内没有收到目标广播。
     */
    BleDeviceNotFound,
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
                this[Manifest.permission.BLUETOOTH_ADVERTISE] = NoBleAdvertisePermission
                this[Manifest.permission.BLUETOOTH_CONNECT] = NoBleConnectPermission
            } else {
                this[Manifest.permission.ACCESS_FINE_LOCATION] = NoBleLocationPermission
            }
        }

        /**
         * 判断步骤是否成功。
         * 无参数。
         * @receiver 待判断的步骤错误状态。
         * @return 仅当接收者为 NoError 时返回 true。
         */
        fun StepError.isSuccess(): Boolean {
            return this == StepError.NoError
        }
    }
}
