package com.dementia.hometracker.domain.repository

import com.dementia.hometracker.domain.model.Device
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    fun getAllDevices(): Flow<List<Device>>
    suspend fun getDeviceById(id: Long): Device?
    suspend fun getDeviceByMac(mac: String): Device?
    suspend fun insertDevice(device: Device): Long
    suspend fun updateDevice(device: Device)
    suspend fun deleteDevice(device: Device)
    fun getMissingDevices(thresholdMillis: Long): Flow<List<Device>>
}
