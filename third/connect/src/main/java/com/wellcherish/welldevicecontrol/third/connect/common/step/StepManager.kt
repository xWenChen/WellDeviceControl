package com.wellcherish.welldevicecontrol.third.connect.common.step

import com.wellcherish.welldevicecontrol.third.connect.common.step.blescan.BleScanStep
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

    private val stepMap = buildMap {
        this[ConnectStep.CheckPermission] = CheckPermissionStep()
        this[ConnectStep.StartBleScan] = BleScanStep()
    }

    /**
     * 保留原有执行入口，适用于只关注步骤动作的调用方。
     */
    suspend fun execute(param: StepGlobalParam, stepList: List<ConnectStep>): StepGlobalParam {
        if (!isActive.compareAndSet(false, true)) {
            WLog.d(TAG, "任务执行中。。。")
            return param
        }
        WLog.d(TAG, "开始执行步骤：${stepList.joinToString()}")
        // 当前参数只属于本次调用，每一步成功回填后才替换。
        var current = param
        for (stepType in stepList) {
            try {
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
            } catch (e: Exception) {
                WLog.e(TAG, e)
                if (e is CancellationException) {
                    throw e
                }
            } finally {
                isActive.set(false)
            }
        }
        WLog.d(TAG, "步骤流程执行完成")
        return current
    }

    /**
     * 在单个步骤的泛型作用域内衔接输入、动作和回填，保持输入输出类型一致。
     * @param current 前序步骤已回填的全局参数。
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
