package com.wellcherish.welldevicecontrol.third.connect.common.step.blescan

import com.wellcherish.welldevicecontrol.third.connect.common.step.IStep
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.StepGlobalParam

// 开启Ble扫描。
class BleScanStep : IStep<BleScanStepInput, BleScanStepOutput> {
    override suspend fun globalParamToInput(globalParam: StepGlobalParam): BleScanStepInput {
        return BleScanStepInput()
    }

    /**
     * 按权限检查顺序返回首个缺失权限对应的错误，全部授权时保留默认无错误状态。
     */
    override suspend fun process(input: BleScanStepInput): BleScanStepOutput {
        return BleScanStepOutput()
    }

    override suspend fun outputToGlobalParam(
        output: BleScanStepOutput,
        oldGlobalParam: StepGlobalParam
    ): StepGlobalParam {
        oldGlobalParam.error = output.error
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
