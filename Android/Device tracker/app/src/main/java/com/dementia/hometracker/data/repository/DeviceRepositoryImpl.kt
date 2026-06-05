package com.dementia.hometracker.data.repository

import com.dementia.hometracker.data.local.dao.DeviceDao
import com.dementia.hometracker.data.local.entity.DeviceEntity
import com.dementia.hometracker.domain.model.Device
import com.dementia.hometracker.domain.model.DeviceStatus
import com.dementia.hometracker.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DeviceRepositoryImpl @Inject constructor(
    private val dao: DeviceDao
) : DeviceRepository {

    override fun getAllDevices(): Flow<List<Device>> =
        dao.getAllDevices().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getDeviceById(id: Long): Device? =
        dao.getDeviceById(id)?.toDomain()

    override suspend fun getDeviceByMac(mac: String): Device? =
        dao.getDeviceByMac(mac)?.toDomain()

    override suspend fun insertDevice(device: Device): Long =
        dao.insertDevice(device.toEntity())

    override suspend fun updateDevice(device: Device) =
        dao.updateDevice(device.toEntity())

    override suspend fun deleteDevice(device: Device) =
        dao.deleteDevice(device.toEntity())

    override fun getMissingDevices(thresholdMillis: Long): Flow<List<Device>> =
        dao.getMissingDevices(thresholdMillis).map { entities -> entities.map { it.toDomain() } }
}

private fun DeviceEntity.toDomain() = Device(
    id = id,
    name = name,
    macAddress = macAddress,
    iconType = iconType,
    roomId = roomId,
    lastSeenAt = lastSeenAt,
    isManual = isManual,
    alertAfterMinutes = alertAfterMinutes,
    alertOnLeaveHome = alertOnLeaveHome,
    status = runCatching { DeviceStatus.valueOf(status) }.getOrDefault(DeviceStatus.UNKNOWN)
)

private fun Device.toEntity() = DeviceEntity(
    id = id,
    name = name,
    macAddress = macAddress,
    iconType = iconType,
    roomId = roomId,
    lastSeenAt = lastSeenAt,
    isManual = isManual,
    alertAfterMinutes = alertAfterMinutes,
    alertOnLeaveHome = alertOnLeaveHome,
    status = status.name
)
