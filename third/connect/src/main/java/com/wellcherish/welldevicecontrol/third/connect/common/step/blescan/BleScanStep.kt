package com.wellcherish.welldevicecontrol.third.connect.common.step.blescan

import android.annotation.SuppressLint
import com.wellcherish.welldevicecontrol.third.connect.common.ble.BleDiscoveryProtocol
import com.wellcherish.welldevicecontrol.third.connect.common.ble.BleUtils
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError
import com.wellcherish.welldevicecontrol.third.log.WLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import com.wellcherish.welldevicecontrol.third.connect.common.step.IStep
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.StepGlobalParam
import kotlin.time.Duration.Companion.milliseconds

// 开启Ble扫描。
class BleScanStep : IStep<BleScanStepInput, BleScanStepOutput> {
    /**
     * 提取扫描器所在页面及目标广播标识。
     */
    override suspend fun globalParamToInput(globalParam: StepGlobalParam): BleScanStepInput {
        return BleScanStepInput(globalParam.activity, globalParam.deviceUuid)
    }

    /**
     * 在发现时限内获取一个目标广播，命中、超时或取消时结束系统扫描。
     */
    @SuppressLint("MissingPermission")
    override suspend fun process(input: BleScanStepInput): BleScanStepOutput {
        WLog.d(TAG, "开始查找指定类型的 BLE 设备")
        // 记录唯一命中结果或本次发现失败的原因。
        val output = BleScanStepOutput()
        try {
            // 一次发现步骤只需要一个满足协议过滤条件的设备。
            val filters = listOf(BleDiscoveryProtocol.filter(input.deviceUuid))
            output.scanResult = withTimeout(DISCOVERY_TIMEOUT_MS.milliseconds) {
                BleUtils.scanBleDevices(input.context, filters).first()
            }
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            output.error = when (e) {
                is TimeoutCancellationException -> {
                    StepError.BleDeviceNotFound
                }
                is CancellationException -> {
                    throw e
                }
                is SecurityException -> {
                    StepError.PermissionDenied
                }
                else -> {
                    StepError.BleScanFailed
                }
            }
            WLog.e(TAG, e)
        }
        WLog.d(TAG, "扫描步骤结束，结果为 ${output.error}")
        return output
    }

    /**
     * 将匹配的设备或失败结果传给后续连接步骤。
     */
    override suspend fun outputToGlobalParam(
        output: BleScanStepOutput,
        oldGlobalParam: StepGlobalParam
    ): StepGlobalParam {
        oldGlobalParam.error = output.error
        oldGlobalParam.scanResult = output.scanResult
        return oldGlobalParam
    }

    /**
     * 集中维护扫描步骤的日志标识。
     */
    private companion object {
        /**
         * 单次前台发现允许的最长等待时间，单位为毫秒。
         */
        const val DISCOVERY_TIMEOUT_MS = 15_000L
        /**
         * 用于区分扫描步骤与其他连接步骤的日志。
         */
        const val TAG = "BleScanStep"
    }
}
