package com.wellcherish.welldevicecontrol.third.connect.common.step.param

import androidx.activity.ComponentActivity
import android.os.Build
import com.wellcherish.welldevicecontrol.third.connect.common.ble.BleScanSnapshot
import kotlinx.coroutines.flow.StateFlow
import com.wellcherish.welldevicecontrol.third.connect.common.ble.BlePermissionHelper
import kotlinx.coroutines.Job
import java.util.UUID
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError

/**
 * 传递连接步骤的执行环境与结果。
 * @property activity 提供蓝牙服务和广播任务的生命周期。
 * @property error 上一步回填的执行结果。
 * @property permissionList 业务指定的完整权限列表，空列表表示本次无需申请权限。
 * @property showDialog 由上层展示权限提示并等待用户确认，取消时返回 false。
 */
data class StepGlobalParam(
    val activity: ComponentActivity,
    var error: StepError = StepError.NoError,
    var permissionList: List<String> = BlePermissionHelper.requiredPermissions(),
    val showDialog: suspend () -> Boolean,
) {
    /**
     * 两端预先共享的设备 UUID，用于精确匹配；为空时使用应用公共 UUID。
     */
    var deviceUuid: UUID? = null

    /**
     * 设备端供配套页面展示的名称，默认采用 Android 上报的型号，可由业务覆盖。
     */
    var advertisedName: String = Build.MODEL

    /**
     * 扫描注册成功后交付的只读状态，包含按首次发现顺序排列的设备。
     */
    var scanState: StateFlow<BleScanSnapshot>? = null

    /**
     * 当前扫描窗口的任务，点击设备后可主动取消以停止扫描。
     */
    var scanJob: Job? = null

    /**
     * 当前页面的广播任务，调用方可取消以停止广播。
     */
    var advertisingJob: Job? = null
}
