package com.homedevicetracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subscribers")
data class Subscriber(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String = "",
    val receiveEmailAlerts: Boolean = true,
    val receiveSmsAlerts: Boolean = false,
    val addedAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)
