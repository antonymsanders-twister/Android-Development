package com.homedevicetracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AlertType { DEVICE_ENTERED, DEVICE_LEFT, SCAN_STARTED, SCAN_STOPPED }

@Entity(tableName = "alert_events")
data class AlertEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: Long,
    val deviceName: String,
    val alertType: AlertType,
    val timestamp: Long = System.currentTimeMillis(),
    val message: String = "",
    val notificationSent: Boolean = false,
    val emailSent: Boolean = false
)
