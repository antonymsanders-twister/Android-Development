package com.dementia.hometracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.dementia.hometracker.data.local.entity.LocationEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationEventDao {
    @Query("SELECT * FROM location_events WHERE device_id = :deviceId ORDER BY timestamp_millis DESC")
    fun getEventsForDevice(deviceId: Long): Flow<List<LocationEventEntity>>

    @Query("SELECT * FROM location_events ORDER BY timestamp_millis DESC LIMIT :limit")
    fun getRecentEvents(limit: Int): Flow<List<LocationEventEntity>>

    @Query("SELECT * FROM location_events WHERE device_id = :deviceId ORDER BY timestamp_millis DESC LIMIT 1")
    suspend fun getLastEventForDevice(deviceId: Long): LocationEventEntity?

    @Insert
    suspend fun insertEvent(event: LocationEventEntity): Long

    @Query("DELETE FROM location_events WHERE timestamp_millis < :thresholdMillis")
    suspend fun deleteEventsOlderThan(thresholdMillis: Long)
}
