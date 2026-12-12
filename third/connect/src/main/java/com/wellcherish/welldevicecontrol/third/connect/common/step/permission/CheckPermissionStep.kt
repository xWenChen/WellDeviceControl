package com.wellcherish.welldevicecontrol.third.connect.common.step.permission

import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellationException
import com.wellcherish.welldevicecontrol.third.connect.common.step.IStep
import com.wellcherish.welldevicecontrol.third.connect.constant.StepError
import com.wellcherish.welldevicecontrol.third.connect.common.step.param.StepGlobalParam
import com.wellcherish.welldevicecontrol.third.log.WLog
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class CheckPermissionStep : IStep<CheckPermissionStepInput, CheckPermissionStepOutput> {
    /**
     * 将业务页面的授权交互和权限列表传入本次步骤。
     * @param globalParam 本次连接流程的页面、配置和前序结果。
     * @return 从当前流程参数提取的步骤输入。
     */
    override suspend fun globalParamToInput(globalParam: StepGlobalParam): CheckPermissionStepInput {
        return CheckPermissionStepInput(
            globalParam.activity,
            globalParam.permissionList,
            globalParam.showDialog,
        )
    }

    /**
     * 按顺序等待用户确认和系统授权，全部授权时放行后续广播或扫描步骤。
     * @param input 本步骤执行所需的输入。
     * @return 权限检查结果；全部获准时 error 为 NoError，取消或拒绝时为失败。
     */
    override suspend fun process(input: CheckPermissionStepInput): CheckPermissionStepOutput {
        WLog.d(TAG, "开始检查连接设备所需权限")
        // 输出默认表示全部授权。
        val output = CheckPermissionStepOutput()
        // 按业务顺序保留每个尚未授权的权限。
        val missionList = input.permissionList.filter { permission ->
            ContextCompat.checkSelfPermission(input.activity, permission) != PackageManager.PERMISSION_GRANTED
        }
        if (missionList.isEmpty()) {
            WLog.d(TAG, "连接权限已全部授权")
            return output
        }
        // 默认为申请失败，只有每项都获准才清除错误。
        output.error = StepError.PermissionDenied
        try {
            // 上层页面负责展示用途说明并返回用户选择。
            val confirmed = withContext(Dispatchers.Main) {
                input.showDialog()
            }
            if (!confirmed) {
                WLog.d(TAG, "用户取消权限申请。")
                return output
            }
            WLog.d(TAG, "用户确认，开始申请缺失权限")
            // 系统结果中缺席或未获准的第一项决定步骤错误。
            val denied = requestPermissions(input.activity, missionList)
            output.error = if (denied == null) {
                StepError.NoError
            } else {
                StepError.permissionErrorMap[denied] ?: StepError.PermissionDenied
            }
        } catch (e: Exception) {
            WLog.e(TAG, e)
            if (e is CancellationException) {
                throw e
            }
        }
        WLog.d(TAG, "连接权限检查完成，结果为 ${output.error}")
        return output
    }

    /**
     * 将步骤执行结果写回连接流程。
     * @param output 本步骤产生的结果。
     * @param oldGlobalParam 承接本次结果的原流程参数。
     * @return 已回填本步骤结果的全局参数。
     */
    override suspend fun outputToGlobalParam(
        output: CheckPermissionStepOutput,
        oldGlobalParam: StepGlobalParam
    ): StepGlobalParam {
        oldGlobalParam.error = output.error
        return oldGlobalParam
    }

    /**
     * 返回首个未获授权的请求项，只有全部获准时才返回 null。
     * @param activity 发起系统权限请求的页面。
     * @param permissions 本次需要申请的权限列表。
     * @return 首个缺失或未获授权的权限，所有请求项均获准时返回 null。
     */
    private suspend fun requestPermissions(
        activity: ComponentActivity,
        permissions: List<String>
    ): String? {
        return withContext(Dispatchers.Main.immediate) {
            // 空结果代表系统中断或页面销毁，所有未返回的权限均按失败处理。
            val pending = CompletableDeferred<Map<String, Boolean>>()
            // 页面退出时结束等待，避免步骤一直挂起。
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_DESTROY) {
                    pending.complete(emptyMap())
                }
            }
            // 独立注册键防止迟到的结果完成下一次等待。
            val launcher = activity.activityResultRegistry.register(
                UUID.randomUUID().toString(),
                ActivityResultContracts.RequestMultiplePermissions()
            ) { grants ->
                pending.complete(grants)
            }
            try {
                // 从页面或其主题包装中取得系统授权宿主。
                if (activity.isFinishing || activity.isDestroyed) {
                    WLog.d(TAG, "授权页面不可用，权限申请失败")
                    return@withContext permissions.firstOrNull()
                }
                activity.lifecycle.addObserver(observer)
                launcher.launch(permissions.toTypedArray())
                // 每个请求项必须显式返回 true。
                val grants = pending.await()
                return@withContext permissions.firstOrNull { permission ->
                    grants[permission] != true
                }
            } catch (e: Exception) {
                WLog.e(TAG, e)
                throw e
            } finally {
                activity.lifecycle.removeObserver(observer)
                launcher.unregister()
            }
        }
    }

    companion object {
        private const val TAG = "CheckPermissionStep"
    }
}
