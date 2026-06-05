package com.dementia.hometracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "devices",
    foreignKeys = [
        ForeignKey(
            entity = RoomEntity::class,
            parentColumns = ["id"],
            childColumns = ["room_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("room_id"),
        Index("mac_address", unique = true)
    ]
)
data class DeviceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "mac_address") val macAddress: String,
    @ColumnInfo(name = "icon_type") val iconType: String = "keys",
    @ColumnInfo(name = "room_id") val roomId: Long? = null,
    @ColumnInfo(name = "last_seen_at") val lastSeenAt: Long = 0L,
    @ColumnInfo(name = "is_manual") val isManual: Boolean = false,
    @ColumnInfo(name = "alert_after_minutes") val alertAfterMinutes: Int = 60,
    @ColumnInfo(name = "alert_on_leave_home") val alertOnLeaveHome: Boolean = true,
    @ColumnInfo(name = "status") val status: String = "UNKNOWN"
)
