package com.wellcherish.welldevicecontrol.third.connect.common.ble

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanSettings
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.annotation.RequiresPermission
import com.wellcherish.welldevicecontrol.third.log.WLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * 管理本机蓝牙状态、BLE 广播及设备扫描。
 */
object BleUtils {

    /**
     * 标识 BLE 广播和扫描的生命周期日志。
     */
    private const val TAG = "BleService"

    /**
     * 启动可连接广播并返回本次注册独享的只读状态，所属任务结束时注销广播。
     * @param context 用于获取系统广播器的上下文。
     * @param uuid 设备专属标识，为空时使用公共标识。
     * @param advertisedName 放入扫描响应的设备显示名称。
     * @param owner 决定本次广播停止时机的任务。
     * @return 本次广播注册的只读状态流，可观察启动、失败与停止。
     */
    @RequiresPermission(value = Manifest.permission.BLUETOOTH_ADVERTISE, conditional = true)
    fun advertise(context: Context, uuid: UUID?, advertisedName: String, owner: Job): StateFlow<BleAdvertiseState> {
        WLog.d(TAG, "开始发布 BLE 广播")
        // 此状态仅由本次注册的系统回调和任务清理逻辑写入。
        val state = MutableStateFlow(BleAdvertiseState.Starting)
        // 蓝牙关闭或不支持外设模式时，系统无法提供广播器。
        val advertiser = context.getSystemService(BluetoothManager::class.java)?.adapter?.bluetoothLeAdvertiser
        if (advertiser == null) {
            WLog.w(TAG, "BLE 广播器不可用")
            state.value = BleAdvertiseState.Failed
            return state.asStateFlow()
        }
        // 使用同一回调注册和释放本次广播。
        val callback = object : AdvertiseCallback() {
            /**
             * 通知收集者广播已由系统启动。
             * @param settingsInEffect 平台确认生效的广播设置。
             * @return 无返回值（Unit）。
             */
            override fun onStartSuccess(settingsInEffect: AdvertiseSettings) {
                WLog.d(TAG, "BLE 广播已启动")
                state.compareAndSet(BleAdvertiseState.Starting, BleAdvertiseState.Advertising)
            }

            /**
             * 记录平台错误码并发布启动失败状态。
             * @param errorCode 蓝牙框架回调的失败码。
             * @return 无返回值（Unit）。
             */
            override fun onStartFailure(errorCode: Int) {
                WLog.w(TAG, "系统拒绝启动 BLE 广播，错误码为 $errorCode")
                state.compareAndSet(BleAdvertiseState.Starting, BleAdvertiseState.Failed)
            }
        }
        // 使用可连接广播，类型标识与显示名称分别放在主广播和扫描响应中。
        val settings = AdvertiseSettings.Builder().setConnectable(true).build()
        advertiser.startAdvertising(
            settings,
            BleDiscoveryProtocol.advertisement(uuid),
            BleDiscoveryProtocol.scanResponse(advertisedName),
            callback
        )
        // Job.invokeOnCompletion 在 Job 彻底进入最终结束状态时都会调用——无论是正常完成、抛出异常失败，还是被 cancel() 取消，都会回调
        owner.invokeOnCompletion {
            state.value = BleAdvertiseState.Stopped
            stopAdvertising(advertiser, callback)
        }
        return state.asStateFlow()
    }

    /**
     * 使用启动时的回调注销广播，处理权限撤销等系统异常。
     * @param advertiser 启动本次广播的系统广播器。
     * @param callback 注册广播时使用的同一回调实例。
     * @return 无返回值（Unit）。
     */
    @RequiresPermission(value = Manifest.permission.BLUETOOTH_ADVERTISE, conditional = true)
    private fun stopAdvertising(advertiser: BluetoothLeAdvertiser, callback: AdvertiseCallback) {
        try {
            advertiser.stopAdvertising(callback)
            WLog.d(TAG, "已停止 BLE 广播")
        } catch (e: Exception) {
            WLog.e(TAG, e)
            if (e is CancellationException) {
                throw e
            }
        }
    }

    /**
     * 提交一次扫描，返回本次会话的设备列表及结束状态。
     * @param context 用于取得系统扫描器。
     * @param filters 限定扫描器上报的广播。
     * @param scope 持有扫描任务的页面作用域，任务结束时注销系统回调。
     * @return 包含实时设备快照与停止任务的扫描会话，无法取得扫描器时抛出异常。
     */
    @RequiresPermission(anyOf = [Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.ACCESS_FINE_LOCATION], conditional = true)
    fun scanBleDevices(context: Context, filters: List<ScanFilter>, scope: CoroutineScope): BleScanSession {
        WLog.d(TAG, "开始发现 BLE 设备")
        // 蓝牙关闭或没有适配器时无法提交扫描。
        val scanner = context.getSystemService(BluetoothManager::class.java)?.adapter?.bluetoothLeScanner
        if (scanner == null) {
            WLog.w(TAG, "BLE 扫描器不可用")
            throw IllegalStateException("BLE 扫描器不可用")
        }
        // 每次调用独立持有系统回调与设备列表。
        val observer = BleScanObserver()
        scanner.startScan(filters, ScanSettings.Builder().build(), observer)
        // 同一个页面任务负责刷新和到期结束，页面可通过会话提前取消。
        val job = scope.launch {
            observer.publishPeriodically()
        }
        job.invokeOnCompletion { cause ->
            observer.finish(StepError.NoError, cause == null)
            try {
                scanner.stopScan(observer)
                WLog.d(TAG, "已停止 BLE 扫描")
            } catch (e: Exception) {
                WLog.e(TAG, e)
                if (e is CancellationException) {
                    throw e
                }
            }
        }
        WLog.d(TAG, "已提交 BLE 扫描请求")
        return BleScanSession(observer.state, job)
    }

    /**
     * 判断本机是否具有已开启的蓝牙适配器。Android 12 起调用方须持有蓝牙连接权限。
     * @param context 用于取得本机蓝牙服务的上下文。
     * @return 存在蓝牙适配器且已开启时返回 true。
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
     * @return 同时支持 BLE 且蓝牙已开启时返回 true。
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
