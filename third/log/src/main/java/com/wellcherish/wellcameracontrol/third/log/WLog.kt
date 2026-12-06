package com.wellcherish.wellcameracontrol.third.log

import android.util.Log as AndroidLog

/**
 * 为业务提供进程级日志入口，统一管理 Xlog 的目录、级别和初始化顺序。
 */
object WLog {
    /**
     * 记录调试细节。
     * @param tag 事件所属业务的标签。
     * @param message 已脱敏的事件说明。
     */
    fun d(tag: String, message: String) {
        AndroidLog.d(tag, message)
    }

    /**
     * 记录正常业务事件。
     * @param tag 事件所属业务的标签。
     * @param message 已脱敏的事件说明。
     */
    fun i(tag: String, message: String) {
        AndroidLog.i(tag, message)
    }

    /**
     * 记录可恢复的异常情况。
     * @param tag 事件所属业务的标签。
     * @param message 已脱敏的事件说明。
     */
    fun w(tag: String, message: String) {
        AndroidLog.w(tag, message)
    }

    /**
     * 记录业务失败信息。
     * @param tag 事件所属业务的标签。
     * @param message 已脱敏的事件说明。
     */
    fun e(tag: String, message: String?) {
        e(tag, message, null)
    }

    /**
     * 记录业务失败信息。
     * @param tag 事件所属业务的标签。
     * @param message 已脱敏的事件说明。
     */
    fun e(tag: String, e: Throwable?) {
        e(tag, "", e)
    }

    /**
     * 记录业务失败信息。
     * @param tag 事件所属业务的标签。
     * @param message 已脱敏的事件说明。
     */
    fun e(tag: String, message: String?, e: Throwable?) {
        AndroidLog.e(tag, message ?: "", e)
    }
}
