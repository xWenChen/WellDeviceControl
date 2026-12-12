package com.wellcherish.welldevicecontrol.third.connect.common.ble

import com.wellcherish.welldevicecontrol.third.connect.constant.StepError

/**
 * 当前扫描会话供界面观察的快照。
 * @property devices 按首次发现顺序排列的设备，每个蓝牙地址最多一项。
 * @property scanning 当前会话是否仍接受扫描回调。
 * @property error 扫描失败或到期未发现设备时的原因。
 */
data class BleScanSnapshot(
    val devices: List<BleDiscoveredDevice> = emptyList(),
    val scanning: Boolean = true,
    val error: StepError = StepError.NoError,
)
