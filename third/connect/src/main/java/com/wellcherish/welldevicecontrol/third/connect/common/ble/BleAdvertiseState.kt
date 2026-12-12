package com.wellcherish.welldevicecontrol.third.connect.common.ble

/**
 * 描述一次 BLE 广播注册在所属任务内的状态。
 */
enum class BleAdvertiseState {
    /**
     * 等待系统确认启动。
     */
    Starting,

    /**
     * 系统已确认广播启动。
     */
    Advertising,

    /**
     * 系统拒绝本次广播请求。
     */
    Failed,

    /**
     * 所属任务已经结束。
     */
    Stopped,
}
