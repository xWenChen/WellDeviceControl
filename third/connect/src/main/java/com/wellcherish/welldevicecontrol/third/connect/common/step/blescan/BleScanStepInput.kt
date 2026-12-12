package com.wellcherish.welldevicecontrol.third.connect.common.step.blescan

import androidx.activity.ComponentActivity
import kotlinx.coroutines.Job
import java.util.UUID
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepInput

/**
 * 描述一次目标设备发现请求。
 * @property activity 持有扫描生命周期的页面。
 * @property previousJob 重新启动前需要停止的旧扫描。
 * @property deviceUuid 预先约定的目标 UUID，为空时发现公共类型。
 */
class BleScanStepInput(val activity: ComponentActivity, val deviceUuid: UUID?, val previousJob: Job? = null) : IStepInput
