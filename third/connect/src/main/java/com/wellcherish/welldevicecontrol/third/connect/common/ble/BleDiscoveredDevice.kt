package com.wellcherish.welldevicecontrol.third.connect.common.ble

/**
 * 交付给界面和连接流程的单次 BLE 发现结果。
 * @property displayName 广播携带的显示名称，设备未提供时为空。
 * @property address 本次扫描得到的蓝牙地址，用于选择当前连接目标。
 * @property rssiDbm 收到该广播时的信号强度，单位为 dBm。
 * @property isConnectable 广播是否声明支持连接，供界面决定是否启用连接入口。
 */
data class BleDiscoveredDevice(
    val displayName: String?,
    val address: String,
    val rssiDbm: Int,
    val isConnectable: Boolean,
)
