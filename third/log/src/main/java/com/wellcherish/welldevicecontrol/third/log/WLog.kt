package com.wellcherish.welldevicecontrol.third.log

import android.util.Log as AndroidLog

/**
 * 将业务日志按级别写入 Android 系统日志。
 */
object WLog {
    /**
     * 记录调试细节。
     * @param tag 事件所属业务的标签。
     * @param message 已脱敏的事件说明。
     * @return 无返回值（Unit）。
     */
    fun d(tag: String, message: String) {
        AndroidLog.d(tag, message)
    }

    /**
     * 记录正常业务事件。
     * @param tag 事件所属业务的标签。
     * @param message 已脱敏的事件说明。
     * @return 无返回值（Unit）。
     */
    fun i(tag: String, message: String) {
        AndroidLog.i(tag, message)
    }

    /**
     * 记录可恢复的异常情况。
     * @param tag 事件所属业务的标签。
     * @param message 已脱敏的事件说明。
     * @return 无返回值（Unit）。
     */
    fun w(tag: String, message: String) {
        AndroidLog.w(tag, message)
    }

    /**
     * 记录业务失败信息。
     * @param tag 事件所属业务的标签。
     * @param message 已脱敏的事件说明。
     * @return 无返回值（Unit）。
     */
    fun e(tag: String, message: String?) {
        e(tag, message, null)
    }

    /**
     * 记录业务失败信息。
     * @param tag 事件所属业务的标签。
     * @param e 随日志输出的异常，允许为空。
     * @return 无返回值（Unit）。
     */
    fun e(tag: String, e: Throwable?) {
        e(tag, "", e)
    }

    /**
     * 记录业务失败信息。
     * @param tag 事件所属业务的标签。
     * @param message 已脱敏的事件说明。
     * @param e 随日志输出的异常，允许为空。
     * @return 无返回值（Unit）。
     */
    fun e(tag: String, message: String?, e: Throwable?) {
        AndroidLog.e(tag, message ?: "", e)
    }
}
