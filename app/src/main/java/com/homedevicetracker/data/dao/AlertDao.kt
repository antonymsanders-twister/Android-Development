package com.homedevicetracker.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.homedevicetracker.data.model.AlertEvent

@Dao
interface AlertDao {
    @Query("SELECT * FROM alert_events ORDER BY timestamp DESC")
    fun getAllAlerts(): LiveData<List<AlertEvent>>

    @Query("SELECT * FROM alert_events ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentAlerts(limit: Int = 50): LiveData<List<AlertEvent>>

    @Query("SELECT * FROM alert_events WHERE deviceId = :deviceId ORDER BY timestamp DESC")
    fun getAlertsForDevice(deviceId: Long): LiveData<List<AlertEvent>>

    @Insert
    suspend fun insertAlert(alert: AlertEvent): Long

    @Update
    suspend fun updateAlert(alert: AlertEvent)

    @Query("DELETE FROM alert_events WHERE timestamp < :olderThan")
    suspend fun deleteOldAlerts(olderThan: Long)

    @Query("SELECT COUNT(*) FROM alert_events")
    fun getTotalAlertCount(): LiveData<Int>
}
