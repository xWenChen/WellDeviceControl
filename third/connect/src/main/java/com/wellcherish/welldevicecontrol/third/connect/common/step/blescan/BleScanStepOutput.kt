package com.wellcherish.welldevicecontrol.third.connect.common.step.blescan

import android.bluetooth.le.ScanResult
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepOutput

class BleScanStepOutput : IStepOutput {
    /**
     * 本次发现的首个匹配广播，失败时为空。
     */
    var scanResult: ScanResult? = null

    override var error: StepError = StepError.NoError
}
