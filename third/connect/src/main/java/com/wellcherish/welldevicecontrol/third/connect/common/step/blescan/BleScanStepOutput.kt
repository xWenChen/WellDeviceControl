package com.wellcherish.welldevicecontrol.third.connect.common.step.blescan

import com.wellcherish.welldevicecontrol.third.connect.common.ble.BleScanSnapshot
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.Job
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepOutput

/**
 * 向业务交付发现的设备信息和扫描步骤的执行状态。
 */
class BleScanStepOutput : IStepOutput {
    /**
     * 扫描注册成功后交付的只读状态，包含按首次发现顺序排列的设备。
     */
    var scanState: StateFlow<BleScanSnapshot>? = null

    /**
     * 当前扫描窗口的任务，点击设备后可主动取消以停止扫描。
     */
    var scanJob: Job? = null

    override var error: StepError = StepError.NoError
}
