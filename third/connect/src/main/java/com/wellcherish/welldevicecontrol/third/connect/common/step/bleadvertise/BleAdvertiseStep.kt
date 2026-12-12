package com.wellcherish.welldevicecontrol.third.connect.common.step.bleadvertise

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseSettings
import androidx.lifecycle.lifecycleScope
import com.wellcherish.welldevicecontrol.third.connect.common.ble.BleDiscoveryProtocol
import com.wellcherish.welldevicecontrol.third.connect.common.step.IStep
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.StepGlobalParam
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError
import com.wellcherish.welldevicecontrol.third.log.WLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch

/**
 * 发布设备类型广播，等待系统确认后将停止句柄交给业务页面。
 */
class BleAdvertiseStep : IStep<BleAdvertiseStepInput, BleAdvertiseStepOutput> {
    /**
     * 提取广播标识、显示名称和需要被替换的旧任务。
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
     */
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
                advertise(input, started)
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
     * 在页面主线程注册类型广播及携带名称的扫描响应，并在任务结束时释放。
     */
    @SuppressLint("MissingPermission")
    private suspend fun advertise(input: BleAdvertiseStepInput, started: CompletableDeferred<StepError>) {
        // 广播器可能因设备不支持外设模式或蓝牙未开启而不可用。
        val advertiser = input.activity.getSystemService(BluetoothManager::class.java)?.adapter?.bluetoothLeAdvertiser
        if (advertiser == null) {
            WLog.d(TAG, "BLE 广播器不可用")
            started.complete(StepError.BleAdvertiseFailed)
            return
        }
        // 注册与停止使用同一个回调对象。
        val callback = object : AdvertiseCallback() {
            /**
             * 通知步骤当前广播已启动。
             */
            override fun onStartSuccess(settingsInEffect: AdvertiseSettings) {
                started.complete(StepError.NoError)
            }

            /**
             * 记录平台错误码并通知步骤启动失败。
             */
            override fun onStartFailure(errorCode: Int) {
                WLog.d(TAG, "系统拒绝启动广播，错误码为 $errorCode")
                started.complete(StepError.BleAdvertiseFailed)
            }
        }
        // 使用可连接广播，以便后续连接步骤使用发现的设备。
        val settings = AdvertiseSettings.Builder().setConnectable(true).build()
        advertiser.startAdvertising(
            settings,
            BleDiscoveryProtocol.advertisement(input.uuid),
            BleDiscoveryProtocol.scanResponse(input.advertisedName),
            callback
        )
        try {
            awaitCancellation()
        } catch (e: Exception) {
            WLog.e(TAG, e)
            throw e
        } finally {
            advertiser.stopAdvertising(callback)
        }
    }

    /**
     * 向调用方回填错误与可主动取消的广播任务。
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
