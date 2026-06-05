package com.homedevicetracker.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.homedevicetracker.data.model.Device
import com.homedevicetracker.data.model.DeviceStatus

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices ORDER BY name ASC")
    fun getAllDevices(): LiveData<List<Device>>

    @Query("SELECT * FROM devices WHERE isTracked = 1 ORDER BY name ASC")
    fun getTrackedDevices(): LiveData<List<Device>>

    @Query("SELECT * FROM devices WHERE macAddress = :mac LIMIT 1")
    suspend fun findByMac(mac: String): Device?

    @Query("SELECT * FROM devices WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): Device?

    @Query("SELECT * FROM devices WHERE isTracked = 1")
    suspend fun getTrackedDevicesList(): List<Device>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: Device): Long

    @Update
    suspend fun updateDevice(device: Device)

    @Delete
    suspend fun deleteDevice(device: Device)

    @Query("UPDATE devices SET status = :status, lastSeen = :lastSeen WHERE id = :id")
    suspend fun updateDeviceStatus(id: Long, status: DeviceStatus, lastSeen: Long)

    @Query("SELECT COUNT(*) FROM devices WHERE status = 'HOME'")
    fun getHomeDeviceCount(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM devices WHERE isTracked = 1")
    fun getTrackedDeviceCount(): LiveData<Int>
}
