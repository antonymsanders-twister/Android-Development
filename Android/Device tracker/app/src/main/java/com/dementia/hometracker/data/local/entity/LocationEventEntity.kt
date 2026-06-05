package com.dementia.hometracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "location_events",
    foreignKeys = [
        ForeignKey(
            entity = DeviceEntity::class,
            parentColumns = ["id"],
            childColumns = ["device_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("device_id"),
        Index("timestamp_millis")
    ]
)
data class LocationEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @ColumnInfo(name = "device_id") val deviceId: Long,
    @ColumnInfo(name = "room_id") val roomId: Long? = null,
    @ColumnInfo(name = "room_name") val roomName: String? = null,
    @ColumnInfo(name = "rssi") val rssi: Int? = null,
    @ColumnInfo(name = "timestamp_millis") val timestampMillis: Long,
    @ColumnInfo(name = "event_type") val eventType: String
)
