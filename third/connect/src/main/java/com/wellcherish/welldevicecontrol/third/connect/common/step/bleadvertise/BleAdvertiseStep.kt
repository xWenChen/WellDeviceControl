package com.wellcherish.welldevicecontrol.third.connect.common.step.bleadvertise

import android.annotation.SuppressLint
import androidx.lifecycle.lifecycleScope
import com.wellcherish.welldevicecontrol.third.connect.common.ble.BleAdvertiseState
import com.wellcherish.welldevicecontrol.third.connect.common.ble.BleUtils
import com.wellcherish.welldevicecontrol.third.connect.common.step.IStep
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.StepGlobalParam
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError
import com.wellcherish.welldevicecontrol.third.log.WLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.job

/**
 * 发布设备类型广播，等待系统确认后将停止句柄交给业务页面。
 */
class BleAdvertiseStep : IStep<BleAdvertiseStepInput, BleAdvertiseStepOutput> {
    /**
     * 提取广播标识、显示名称和需要被替换的旧任务。
     * @param globalParam 本次连接流程的页面、配置和前序结果。
     * @return 从当前流程参数提取的步骤输入。
     */
    override suspend fun globalParamToInput(globalParam: StepGlobalParam): BleAdvertiseStepInput =
        BleAdvertiseStepInput(
            globalParam.activity,
            globalParam.deviceUuid,
            globalParam.advertisingJob,
            globalParam.advertisedName
        )

    /**
     * 启动页面所属的广播，等待平台返回启动结果。
     * @param input 本步骤执行所需的输入。
     * @return 系统确认的广播启动结果，成功时包含可取消的广播任务。
     */
    @SuppressLint("MissingPermission")
    override suspend fun process(input: BleAdvertiseStepInput): BleAdvertiseStepOutput {
        WLog.d(TAG, "开始发布 BLE 设备广播")
        // ：发出取消信号，并卡住（挂起）当前协程，直到上一个任务真正收尾完成，再继续往下走
        if (input.previousJob?.isActive == true) {
            input.previousJob.cancelAndJoin()
        }
        // 连接步骤只等待启动结果，广播任务本身继续由页面持有。
        val started = CompletableDeferred<StepError>()
        // 页面销毁时协程自动取消，并注销广播回调。
        val job = input.activity.lifecycleScope.launch(Dispatchers.Main.immediate) {
            try {
                // 当前页面的广播子任务同时持有系统注册与状态订阅。
                val states = BleUtils.advertise(input.activity, input.uuid, input.advertisedName, coroutineContext.job)
                observeStartup(states, started)
            } catch (e: Exception) {
                if (e is CancellationException) {
                    throw e
                }
                WLog.e(TAG, e)
                started.complete(if (e is SecurityException) {
                    StepError.NoBleAdvertisePermission
                } else {
                    StepError.BleAdvertiseFailed
                })
            }
        }
        // 为启动结果尚未到达，任务就已结束的情况兜底
        job.invokeOnCompletion {
            started.complete(StepError.BleAdvertiseFailed)
        }
        try {
            // 系统明确确认后才向后续步骤交付广播任务。
            val error = started.await()
            WLog.d(TAG, "广播启动结果为 $error")
            return if (error == StepError.NoError) {
                BleAdvertiseStepOutput(error, job)
            } else {
                job.cancelAndJoin()
                BleAdvertiseStepOutput(error)
            }
        } catch (e: Exception) {
            job.cancel()
            WLog.e(TAG, e)
            throw e
        }
    }

    /**
     * 在广播任务存续期间收集状态，仅将首次启动结果交付给步骤等待方。
     * @param states 本次广播的只读状态流。
     * @param started 交付首次广播启动结果的等待对象。
     * @return 无返回值（Unit）。
     */
    private suspend fun observeStartup(states: StateFlow<BleAdvertiseState>, started: CompletableDeferred<StepError>) {
        states.collect { state ->
            when (state) {
                BleAdvertiseState.Starting -> {
                    WLog.d(TAG, "等待系统确认广播启动")
                }
                BleAdvertiseState.Advertising -> {
                    started.complete(StepError.NoError)
                }
                BleAdvertiseState.Failed, BleAdvertiseState.Stopped -> {
                    started.complete(StepError.BleAdvertiseFailed)
                }
            }
        }
    }

    /**
     * 向调用方回填错误与可主动取消的广播任务。
     * @param output 本步骤产生的结果。
     * @param oldGlobalParam 承接本次结果的原流程参数。
     * @return 已回填本步骤结果的全局参数。
     */
    override suspend fun outputToGlobalParam(output: BleAdvertiseStepOutput, oldGlobalParam: StepGlobalParam): StepGlobalParam {
        oldGlobalParam.error = output.error
        oldGlobalParam.advertisingJob = output.job
        return oldGlobalParam
    }

    /**
     * 定义广播步骤的日志标识。
     */
    private companion object {
        /**
         * 标识广播注册与释放相关事件。
         */
        const val TAG = "BleAdvertiseStep"
    }
}
