package com.dementia.hometracker.data.ble

data class BleScanResult(
    val macAddress: String,
    val deviceName: String?,
    val rssi: Int,
    val timestampNanos: Long,
    val serviceUuids: List<String> = emptyList()
)
