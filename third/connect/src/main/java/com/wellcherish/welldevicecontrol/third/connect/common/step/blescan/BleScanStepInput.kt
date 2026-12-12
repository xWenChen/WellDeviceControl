package com.wellcherish.welldevicecontrol.third.connect.common.step.blescan

import android.content.Context
import java.util.UUID
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepInput

/**
 * 描述一次目标设备发现请求。
 * @property context 用于获取系统扫描器。
 * @property deviceUuid 预先约定的目标 UUID，为空时发现公共类型。
 */
class BleScanStepInput(val context: Context, val deviceUuid: UUID?) : IStepInput
