package com.homedevicetracker.data.repository

import androidx.lifecycle.LiveData
import com.homedevicetracker.data.dao.DeviceDao
import com.homedevicetracker.data.model.Device
import com.homedevicetracker.data.model.DeviceStatus

class DeviceRepository(private val dao: DeviceDao) {
    val allDevices: LiveData<List<Device>> = dao.getAllDevices()
    val trackedDevices: LiveData<List<Device>> = dao.getTrackedDevices()
    val homeDeviceCount: LiveData<Int> = dao.getHomeDeviceCount()
    val trackedDeviceCount: LiveData<Int> = dao.getTrackedDeviceCount()

    suspend fun insert(device: Device): Long = dao.insertDevice(device)
    suspend fun update(device: Device) = dao.updateDevice(device)
    suspend fun delete(device: Device) = dao.deleteDevice(device)
    suspend fun findByMac(mac: String): Device? = dao.findByMac(mac)
    suspend fun findById(id: Long): Device? = dao.findById(id)
    suspend fun getTrackedDevicesList(): List<Device> = dao.getTrackedDevicesList()
    suspend fun updateStatus(id: Long, status: DeviceStatus, lastSeen: Long) =
        dao.updateDeviceStatus(id, status, lastSeen)
}
