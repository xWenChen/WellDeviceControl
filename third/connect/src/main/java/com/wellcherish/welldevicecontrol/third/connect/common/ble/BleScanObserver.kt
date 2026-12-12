package com.wellcherish.welldevicecontrol.third.connect.common.ble

import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError
import com.wellcherish.welldevicecontrol.third.log.WLog
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * 将一次系统扫描的单条或批量广播合并成有序的只读快照。
 */
internal class BleScanObserver : ScanCallback() {
    /**
     * 只在本次扫描回调与停止处理之间共享的可写状态。
     */
    private val _state = MutableStateFlow(BleScanSnapshot())

    /**
     * 页面可在扫描开始后随时订阅最近的完整列表。
     */
    val state = _state.asStateFlow()

    /**
     * 本次会话的设备缓存，写入和生成快照时均持有观察器锁。
     */
    private val ordered = linkedMapOf<String, BleDiscoveredDevice>()

    /**
     * 自上次发布以来是否收到了内容变化的设备。
     */
    private var dirty = false

    /**
     * 在发现窗口内按固定间隔发布变化；窗口到期或系统报告失败时返回。
     * 无参数。
     * @return 无返回值（Unit）。发现窗口到期或检测到扫描结束后返回；协程取消时中断等待。
     */
    suspend fun publishPeriodically() {
        // deadline 是扫描截止时刻，单位为开机后的毫秒数；取当前单调时钟读数加上扫描窗口时长。
        val deadline = SystemClock.elapsedRealtime() + DISCOVERY_TIMEOUT_MS
        while (state.value.scanning) {
            // remaining 是距离截止时刻还剩的毫秒数，非正值表示已到期。
            val remaining = deadline - SystemClock.elapsedRealtime()
            if (remaining <= 0L) {
                break
            }
            delay(minOf(remaining, PUBLISH_INTERVAL_MS).milliseconds)
            publishPending()
        }
    }

    /**
     * 将缓存复制为独立列表，避免后续广播修改已交付的快照。
     * 无参数。
     * @return 无返回值（Unit）。
     */
    @Synchronized
    private fun publishPending() {
        if (dirty && _state.value.scanning) {
            dirty = false
            _state.value = BleScanSnapshot(devices = ordered.values.toList())
        }
    }

    /**
     * 合并系统实时上报的单条广播。
     * @param callbackType 平台报告的扫描事件类型，本步骤统一按设备地址归并。
     * @param result 系统返回的单条 BLE 扫描记录。
     * @return 无返回值（Unit）。
     */
    override fun onScanResult(callbackType: Int, result: ScanResult) {
        merge(listOf(result))
    }

    /**
     * 按平台交付顺序一次合并整批设备。
     * @param results 按平台交付顺序排列的一批扫描记录。
     * @return 无返回值（Unit）。
     */
    override fun onBatchScanResults(results: MutableList<ScanResult>) {
        merge(results)
    }

    /**
     * 记录平台错误并结束扫描状态，扫描任务随后释放系统回调。
     * @param errorCode 蓝牙框架回调的失败码。
     * @return 无返回值（Unit）。
     */
    override fun onScanFailed(errorCode: Int) {
        WLog.w(TAG, "系统扫描失败，错误码为 $errorCode")
        finish(StepError.BleScanFailed)
    }

    /**
     * 按地址替换已有设备并保留旧名称，新地址追加到映射末尾。
     * @param results 按平台交付顺序排列的一批扫描记录。
     * @return 无返回值（Unit）。
     */
    @Synchronized
    private fun merge(results: List<ScanResult>) {
        if (!_state.value.scanning) {
            return
        }
        for (result in results) {
            // 使用本次广播地址匹配已有的缓存项。
            val address = result.device.address
            // 后续广播缺少名称时沿用已知名称。
            val device = BleDiscoveredDevice(
                displayName = BleDiscoveryProtocol.displayName(result) ?: ordered[address]?.displayName,
                address = address,
                rssiDbm = result.rssi,
                isConnectable = result.isConnectable,
            )
            if (ordered.put(address, device) != device) {
                dirty = true
            }
        }
    }

    /**
     * 停止接受迟到的回调，保留列表和最早的终止结果。
     * @param error 需要发布的扫描终止原因。
     * @param expired 是否因扫描窗口到期结束，用于判断未发现设备的情况。
     * @return 无返回值（Unit）。
     */
    @Synchronized
    fun finish(error: StepError, scanNormalEnd: Boolean = false) {
        if (!_state.value.scanning) {
            return
        }
        // 以缓存判断是否超时未发现设备，包含当前窗口尚未发布的数据。
        val finalError = if (scanNormalEnd && ordered.isEmpty()) {
            StepError.BleDeviceNotFound
        } else {
            error
        }
        _state.value = BleScanSnapshot(ordered.values.toList(), scanning = false, error = finalError)
    }

    /**
     * 集中管理扫描回调的日志标识。
     */
    private companion object {
        /**
         * 单次前台扫描的最长持续时间，单位为毫秒。
         */
        const val DISCOVERY_TIMEOUT_MS = 30_000L
        /**
         * 扫描过程中向界面发布设备列表的最短间隔，单位为毫秒。
         */
        const val PUBLISH_INTERVAL_MS = 500L
        /**
         * 标识平台扫描回调的来源。
         */
        const val TAG = "BleScanObserver"
    }
}
