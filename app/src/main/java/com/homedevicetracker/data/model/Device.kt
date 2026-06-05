package com.homedevicetracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DeviceStatus { HOME, AWAY, UNKNOWN }
enum class DeviceType { BLUETOOTH, WIFI }

@Entity(tableName = "devices")
data class Device(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val macAddress: String,
    val description: String = "",
    val deviceType: DeviceType = DeviceType.BLUETOOTH,
    val isTracked: Boolean = true,
    val status: DeviceStatus = DeviceStatus.UNKNOWN,
    val lastSeen: Long = 0L,
    val addedAt: Long = System.currentTimeMillis(),
    val alertOnEntry: Boolean = true,
    val alertOnExit: Boolean = true,
    val ownerName: String = ""
)
