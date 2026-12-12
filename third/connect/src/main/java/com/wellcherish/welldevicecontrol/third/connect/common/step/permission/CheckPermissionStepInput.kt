package com.wellcherish.welldevicecontrol.third.connect.common.step.permission

import androidx.activity.ComponentActivity
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.IStepInput

/**
 * 提供本次权限检查的环境和交互入口。
 * @property activity 用于读取当前系统授权状态。
 * @property permissionList 当前连接业务所需的权限。
 * @property showDialog 由上层展示权限提示并等待用户确认，取消时返回 false。
 */
data class CheckPermissionStepInput(
    val activity: ComponentActivity,
    var permissionList: List<String>,
    val showDialog: suspend () -> Boolean,
) : IStepInput
