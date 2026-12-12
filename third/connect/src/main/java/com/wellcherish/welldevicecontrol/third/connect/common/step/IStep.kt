package com.wellcherish.welldevicecontrol.third.connect.common.step

import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepInput
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepOutput
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.StepGlobalParam

interface IStep<I : IStepInput, O : IStepOutput> {
    /**
     * 将连接流程参数转换为本步骤输入。
     * @param globalParam 本次连接流程的页面、配置和前序结果。
     * @return 从当前流程参数提取的步骤输入。
     */
    suspend fun globalParamToInput(globalParam: StepGlobalParam): I
    /**
     * 执行本步骤并交付结果。
     * @param input 本步骤执行所需的输入。
     * @return 本步骤的执行结果，包含供流程判断的错误状态。
     */
    suspend fun process(input: I): O
    /**
     * 将步骤执行结果写回连接流程。
     * @param output 本步骤产生的结果。
     * @param oldGlobalParam 承接本次结果的原流程参数。
     * @return 已回填本步骤结果的全局参数。
     */
    suspend fun outputToGlobalParam(output: O, oldGlobalParam: StepGlobalParam): StepGlobalParam
}
