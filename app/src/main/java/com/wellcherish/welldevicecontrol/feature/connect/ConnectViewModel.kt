package com.wellcherish.welldevicecontrol.feature.connect

import androidx.lifecycle.ViewModel
import com.wellcherish.welldevicecontrol.third.log.WLog

/**
 * 标识连接弹层对应的页面会话。
 */
private const val CONNECT_TAG = "ConnectViewModel"

/**
 * 随连接路由条目存续，为后续连接状态和操作提供作用域。
 * @constructor 无参数，为当前弹层创建连接页模型。
 */
class ConnectViewModel : ViewModel() {
    init {
        WLog.i(CONNECT_TAG, "连接页会话开始")
    }

    /**
     * 记录当前连接会话的弹层关闭结果。
     * @param returned 是否从本次连接弹层成功返回来源页面。
     * @return 无返回值（Unit），记录关闭成功或未能返回的原因。
     */
    internal fun onDismissResult(returned: Boolean) {
        if (returned) {
            WLog.i(CONNECT_TAG, "连接弹层已关闭")
        } else {
            WLog.w(CONNECT_TAG, "连接条目不在栈顶或无法返回上一页")
        }
    }

    /**
     * 在连接路由条目被释放时记录会话结束。
     * 无参数。
     * @return 无返回值（Unit），完成会话结束记录。
     */
    override fun onCleared() {
        super.onCleared()
        WLog.i(CONNECT_TAG, "连接页会话结束")
    }
}
