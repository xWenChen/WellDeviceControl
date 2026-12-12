package com.wellcherish.welldevicecontrol.third.connect.common.step

import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepInput
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepOutput
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.StepGlobalParam

interface IStep<I : IStepInput, O : IStepOutput> {
    suspend fun globalParamToInput(globalParam: StepGlobalParam): I
    suspend fun process(input: I): O
    suspend fun outputToGlobalParam(output: O, oldGlobalParam: StepGlobalParam): StepGlobalParam
}