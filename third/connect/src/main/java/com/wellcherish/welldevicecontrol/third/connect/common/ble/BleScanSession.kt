package com.wellcherish.welldevicecontrol.third.connect.common.ble

import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow

/**
 * 保存同一次扫描的可观察状态和停止句柄。
 * @property state 按首次发现顺序发布的设备快照。
 * @property job 页面持有的扫描任务，取消后注销系统回调。
 */
data class BleScanSession(val state: StateFlow<BleScanSnapshot>, val job: Job)
