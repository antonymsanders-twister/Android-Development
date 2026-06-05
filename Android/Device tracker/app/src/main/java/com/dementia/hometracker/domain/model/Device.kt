package com.dementia.hometracker.domain.model

data class Device(
    val id: Long = 0L,
    val name: String,
    val macAddress: String,
    val iconType: String = "keys",
    val roomId: Long? = null,
    val lastSeenAt: Long = 0L,
    val isManual: Boolean = false,
    val alertAfterMinutes: Int = 60,
    val alertOnLeaveHome: Boolean = true,
    val status: DeviceStatus = DeviceStatus.UNKNOWN
)
