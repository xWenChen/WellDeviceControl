package com.wellcherish.welldevicecontrol.third.connect.common.step.param

import androidx.activity.ComponentActivity
import com.wellcherish.welldevicecontrol.third.connect.common.ble.BlePermissionHelper
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError

/**
 * 传递连接步骤的执行环境与结果。
 * @property context 用于访问系统服务。
 * @property error 上一步回填的执行结果。
 * @property permissionList 当前连接业务所需权限。
 * @property showDialog 由上层展示权限提示并等待用户确认，取消时返回 false。
 */
data class StepGlobalParam(
    val activity: ComponentActivity,
    var error: StepError = StepError.NoError,
    var permissionList: List<String> = BlePermissionHelper.requiredPermissions(),
    val showDialog: suspend () -> Boolean,
)
