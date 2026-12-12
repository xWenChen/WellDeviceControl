package com.wellcherish.welldevicecontrol.third.connect.common.step

import com.wellcherish.welldevicecontrol.third.connect.common.step.blescan.BleScanStep
import com.wellcherish.welldevicecontrol.third.connect.common.step.bleadvertise.BleAdvertiseStep
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepInput
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepOutput
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.StepGlobalParam
import com.wellcherish.welldevicecontrol.third.connect.common.step.permission.CheckPermissionStep
import com.wellcherish.welldevicecontrol.third.connect.constant.ConnectStep
import com.wellcherish.welldevicecontrol.third.log.WLog
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CancellationException

/**
 * 按业务给定的顺序执行步骤，每次调用独立传递该流程的全局参数。
 */
object StepManager {
    /**
     * 标识步骤执行流程的日志来源。
     */
    private const val TAG = "StepManager"

    private val isActive = AtomicBoolean(false)

    /**
     * 将业务步骤映射到对应的权限、广播或扫描执行器。
     */
    private val stepMap = buildMap {
        this[ConnectStep.CheckPermission] = CheckPermissionStep()
        this[ConnectStep.StartBleScan] = BleScanStep()
        this[ConnectStep.StartBleAdvertise] = BleAdvertiseStep()
    }

    /**
     * 按业务指定的顺序传递全局参数，遇到步骤错误时结束流程。
     * @param param 包含业务配置与页面的初始参数。
     * @param stepList 按执行顺序排列的步骤类型。
     * @return 遇到错误或完成全部步骤后的流程参数；已有任务执行时直接返回传入的参数。
     */
    suspend fun execute(param: StepGlobalParam, stepList: List<ConnectStep>): StepGlobalParam {
        if (!isActive.compareAndSet(false, true)) {
            WLog.d(TAG, "任务执行中。。。")
            return param
        }
        WLog.d(TAG, "开始执行步骤：${stepList.joinToString()}")
        // 当前参数只属于本次调用，每一步成功回填后才替换。
        var current = param
        try {
            for (stepType in stepList) {
                // 从注册表中解析本次需要执行的步骤。
                val step = stepMap[stepType]
                if (step == null) {
                    WLog.d(TAG, "步骤类型错误，找不到执行器。$stepType")
                    current.error = StepError.NotFoundStep
                    break
                }
                current = step.execute(current)
                if (current.error != StepError.NoError) {
                    break
                }
            }
        } catch (e: Exception) {
            WLog.e(TAG, e)
            if (e is CancellationException) {
                throw e
            }
            current.error = StepError.StepFailed
        } finally {
            isActive.set(false)
        }
        WLog.d(TAG, "步骤流程执行完成")
        return current
    }

    /**
     * 在单个步骤的泛型作用域内衔接输入、动作和回填，保持输入输出类型一致。
     * @receiver 当前流程选中的步骤执行器。
     * @param I 当前步骤接收的输入类型。
     * @param O 当前步骤产生的输出类型。
     * @param current 前序步骤已回填的全局参数。
     * @return 将本步骤的输出回填后交给后续步骤的全局参数。
     */
    private suspend fun <I : IStepInput, O : IStepOutput> IStep<I, O>.execute(
        current: StepGlobalParam
    ): StepGlobalParam {
        // 提取本步骤执行所需的输入。
        val input = globalParamToInput(current)
        // 动作产生的输出只由同一步骤解释。
        val output = process(input)
        return outputToGlobalParam(output, current)
    }
}
