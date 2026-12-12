package com.wellcherish.welldevicecontrol.third.connect.common.step.blescan

import android.annotation.SuppressLint
import com.wellcherish.welldevicecontrol.third.connect.common.ble.BleDiscoveryProtocol
import com.wellcherish.welldevicecontrol.third.connect.common.ble.BleUtils
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError
import com.wellcherish.welldevicecontrol.third.log.WLog
import kotlinx.coroutines.CancellationException
import com.wellcherish.welldevicecontrol.third.connect.common.step.IStep
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.StepGlobalParam
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.cancelAndJoin

// 开启Ble扫描。
class BleScanStep : IStep<BleScanStepInput, BleScanStepOutput> {
    /**
     * 提取扫描器所在页面及目标广播标识。
     * @param globalParam 本次连接流程的页面、配置和前序结果。
     * @return 从当前流程参数提取的步骤输入。
     */
    override suspend fun globalParamToInput(globalParam: StepGlobalParam): BleScanStepInput {
        return BleScanStepInput(globalParam.activity, globalParam.deviceUuid, globalParam.scanJob)
    }

    /**
     * 启动限时多设备扫描并立即交付可观察状态，页面销毁时结束会话。
     * @param input 本步骤执行所需的输入。
     * @return 扫描状态流及停止句柄，启动失败时通过 error 说明原因。
     */
    @SuppressLint("MissingPermission")
    override suspend fun process(input: BleScanStepInput): BleScanStepOutput {
        WLog.d(TAG, "开始查找指定类型的 BLE 设备")
        input.previousJob?.cancelAndJoin()
        // 本次会话的输出，包含实时列表与停止句柄。
        val output = BleScanStepOutput()
        try {
            // 仅收集符合现有发现协议的设备。
            val filters = listOf(BleDiscoveryProtocol.filter(input.deviceUuid))
            // 将同一次扫描的状态和停止句柄一起交给业务。
            val session = BleUtils.scanBleDevices(input.activity, filters, input.activity.lifecycleScope)
            output.scanState = session.state
            output.scanJob = session.job
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            output.error = if (e is SecurityException) {
                StepError.PermissionDenied
            } else {
                StepError.BleScanFailed
            }
            WLog.e(TAG, e)
        }
        WLog.d(TAG, "扫描步骤结束，结果为 ${output.error}")
        return output
    }

    /**
     * 将匹配的设备或失败结果传给后续连接步骤。
     * @param output 本步骤产生的结果。
     * @param oldGlobalParam 承接本次结果的原流程参数。
     * @return 已回填本步骤结果的全局参数。
     */
    override suspend fun outputToGlobalParam(
        output: BleScanStepOutput,
        oldGlobalParam: StepGlobalParam
    ): StepGlobalParam {
        oldGlobalParam.error = output.error
        oldGlobalParam.scanState = output.scanState
        oldGlobalParam.scanJob = output.scanJob
        return oldGlobalParam
    }

    /**
     * 集中维护扫描步骤的日志标识。
     */
    private companion object {
        /**
         * 用于区分扫描步骤与其他连接步骤的日志。
         */
        const val TAG = "BleScanStep"
    }
}
