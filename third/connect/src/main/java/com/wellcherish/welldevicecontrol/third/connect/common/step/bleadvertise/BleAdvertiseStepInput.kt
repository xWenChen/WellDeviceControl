package com.wellcherish.welldevicecontrol.third.connect.common.step.bleadvertise

import android.os.Build
import androidx.activity.ComponentActivity
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepInput
import kotlinx.coroutines.Job
import java.util.UUID

/**
 * 描述本次广播的页面和设备标识。
 * @property activity 控制广播生命周期的业务页面。
 * @property uuid 两端预先约定的服务数据 UUID。
 * @property previousJob 上一次执行留下的广播任务，重启前需停止。
 * @property advertisedName 放入扫描响应的设备名称，默认使用系统型号。
 */
class BleAdvertiseStepInput(
    val activity: ComponentActivity,
    val uuid: UUID?,
    val previousJob: Job?,
    val advertisedName: String = Build.MODEL
) : IStepInput
