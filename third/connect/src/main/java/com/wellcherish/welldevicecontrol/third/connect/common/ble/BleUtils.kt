package com.wellcherish.welldevicecontrol.third.connect.common.ble

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanSettings
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.annotation.RequiresPermission
import com.wellcherish.welldevicecontrol.third.log.WLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * 查询本机蓝牙状态、发起系统开启请求并发现附近的 BLE 设备。
 */
object BleUtils {

    /**
     * 标识 BLE 扫描生命周期日志。
     */
    private const val TAG = "BleService"

    /**
     * 收集时开始扫描附近的 BLE 广播，取消收集时停止本次扫描。
     * 前台扫描在 Android 12 起需要 BLUETOOTH_SCAN，旧版系统需预先授予定位权限。
     * @param context 用于获取系统扫描器的上下文。
     * @param filters 限定系统上报的广播，空列表用于通用扫描。
     * @return 持续交付广播结果的冷流，同一设备可重复出现；扫描不可用或启动失败时以异常结束。
     */
    @RequiresPermission(anyOf = [Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.ACCESS_FINE_LOCATION], conditional = true)
    fun scanBleDevices(context: Context, filters: List<ScanFilter> = emptyList()): Flow<ScanResult> = callbackFlow {
        WLog.d(TAG, "开始发现 BLE 设备")
        // 蓝牙关闭或没有适配器时，系统无法提供扫描器。
        val scanner = context.getSystemService(BluetoothManager::class.java)?.adapter?.bluetoothLeScanner
        if (scanner == null) {
            WLog.w(TAG, "无法开始发现设备，BLE 扫描器不可用")
            throw IllegalStateException("BLE 扫描器不可用")
        }
        // 每次收集独立注册，停止时使用同一个回调实例。
        val callback = object : ScanCallback() {
            /**
             * 将系统报告的单条广播交给当前收集者。
             */
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                trySend(result)
            }

            /**
             * 将平台扫描错误传递给当前收集者。
             */
            override fun onScanFailed(errorCode: Int) {
                WLog.w(TAG, "BLE 扫描失败，系统错误码=$errorCode")
                close(IllegalStateException("BLE 扫描失败，系统错误码=$errorCode"))
            }
        }
        scanner.startScan(filters, ScanSettings.Builder().build(), callback)
        WLog.d(TAG, "已提交 BLE 扫描请求")
        awaitClose {
            try {
                scanner.stopScan(callback)
                WLog.d(TAG, "已停止 BLE 扫描")
            } catch (e: Exception) {
                if (e is CancellationException) {
                    throw e
                }
                WLog.e(TAG, e)
            }
        }
    }

    /**
     * 判断本机是否具有已开启的蓝牙适配器。Android 12 起调用方须持有蓝牙连接权限。
     * @param context 用于取得本机蓝牙服务的上下文。
     */
    @RequiresPermission(value = Manifest.permission.BLUETOOTH_CONNECT, conditional = true)
    fun isBluetoothAvailable(context: Context): Boolean {
        // 系统可能未提供蓝牙服务或适配器。
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
        // 只有适配器存在且已开启时，蓝牙才可用。
        val available = adapter?.isEnabled == true
        return available
    }

    /**
     * 判断设备是否支持低功耗蓝牙且蓝牙已开启。Android 12 起调用方须持有蓝牙连接权限。
     * @param context 用于查询设备特性和蓝牙状态的上下文。
     */
    @RequiresPermission(value = Manifest.permission.BLUETOOTH_CONNECT, conditional = true)
    fun isBleAvailable(context: Context): Boolean {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {
            return false
        }
        // 支持 BLE 的设备还需开启蓝牙。
        val available = isBluetoothAvailable(context)
        return available
    }

    /**
     * 蓝牙关闭时显示系统开启确认界面。Android 12 起调用方须持有蓝牙连接权限。
     * @param activity 发起系统确认的前台页面。
     * @return 成功发起系统请求时返回 true，用户的选择需在返回页面后重新查询。
     */
    @RequiresPermission(value = Manifest.permission.BLUETOOTH_CONNECT, conditional = true)
    @Throws(Exception::class)
    fun requestEnableBluetooth(activity: Activity): Boolean {
        // 适配器决定设备是否具备可开启的蓝牙功能。
        val adapter = activity.getSystemService(BluetoothManager::class.java)?.adapter ?: return false
        if (adapter.isEnabled) {
            return false
        }
        activity.startActivity(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
        return true
    }
}
