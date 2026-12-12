package com.wellcherish.welldevicecontrol.third.connect.common.step.bleadvertise

import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepOutput
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError
import kotlinx.coroutines.Job

/**
 * 交付广播启动结果及停止广播所需的任务句柄。
 * @property error 系统确认广播启动后为成功。
 * @property job 已启动的广播任务，失败时为空。
 */
class BleAdvertiseStepOutput(
    override var error: StepError,
    val job: Job? = null
) : IStepOutput
