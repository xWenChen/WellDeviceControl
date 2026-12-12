package com.wellcherish.welldevicecontrol.third.connect.common.ble

import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.os.ParcelUuid
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.util.UUID

/**
 * 定义设备端广播与控制端扫描共同使用的服务数据格式。
 */
internal object BleDiscoveryProtocol {
    /**
     * 未指定设备 UUID 时，供同一应用的设备相互发现的服务标识。
     */
    private val defaultUuid = UUID.fromString("47fb912b-c395-42b7-a551-c23c3910b660")

    /**
     * 服务数据中的设备端类型字节。
     */
    private const val DEVICE_TYPE: Byte = 1

    /**
     * 扫描响应中专门承载 UTF-8 显示名称的服务数据标识。
     */
    private val nameUuid = ParcelUuid.fromString("4159beb6-ca07-47ca-ae44-60249fd2df8f")

    /**
     * 传统扫描响应共 31 字节，扣除长度、类型和 128 位 UUID 后可用 13 字节。
     */
    private const val NAME_BYTES = 13

    /**
     * 构造独立的扫描响应，在完整字符边界截短名称，避免超出传统广播限制。
     * @param name 写入扫描响应的设备显示名称。
     * @return 含名称服务数据的扫描响应，名称在完整 UTF-8 字符边界截短。
     */
    fun scanResponse(name: String): AdvertiseData {
        // 编码器写满时会保留最后一个无法完整容纳的字符。
        val bytes = ByteBuffer.allocate(NAME_BYTES)
        Charsets.UTF_8.newEncoder().encode(CharBuffer.wrap(name.trim()), bytes, true)
        return AdvertiseData.Builder()
            .addServiceData(nameUuid, bytes.array().copyOf(bytes.position()))
            .build()
    }

    /**
     * 优先读取应用名称字段，其次读取对端广播的蓝牙本地名称。
     * @param result 系统返回的单条 BLE 扫描记录。
     * @return 优先返回协议中的名称，其次取广播本地名称，两者均缺失时返回 null。
     */
    fun displayName(result: ScanResult): String? {
        // 系统记录可能同时包含主广播和扫描响应。
        val record = result.scanRecord ?: return null
        // 旧版设备可能仅广播服务标识。
        val name = record.getServiceData(nameUuid)?.toString(Charsets.UTF_8)?.trim()
        return if (name.isNullOrBlank()) {
            record.deviceName?.trim()?.takeIf {
                it.isNotEmpty()
            }
        } else {
            name
        }
    }

    /**
     * 构造只包含 UUID 与设备类型的传统广播载荷。
     * @param uuid 约定的设备 UUID，传空时使用公共 UUID。
     * @return 携带约定服务标识及设备类型字节的广播数据。
     */
    fun advertisement(uuid: UUID?): AdvertiseData = AdvertiseData.Builder()
        .addServiceData(ParcelUuid(uuid ?: defaultUuid), byteArrayOf(DEVICE_TYPE))
        .build()

    /**
     * 按相同 UUID 与类型字节过滤扫描结果。
     * @param uuid 约定的设备 UUID，传空时使用公共 UUID。
     * @return 匹配同一服务标识与设备类型的系统扫描条件。
     */
    fun filter(uuid: UUID?): ScanFilter = ScanFilter.Builder()
        .setServiceData(ParcelUuid(uuid ?: defaultUuid), byteArrayOf(DEVICE_TYPE))
        .build()
}
