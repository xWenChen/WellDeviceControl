package com.wellcherish.welldevicecontrol.third.connect.constant
enum class ConnectStep {
    CheckPermission,
    StartBleScan,
    /**
     * 在设备端发布可供控制端筛选的广播。
     */
    StartBleAdvertise,
}
