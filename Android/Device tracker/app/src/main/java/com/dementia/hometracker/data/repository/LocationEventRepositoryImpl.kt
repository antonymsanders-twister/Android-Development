package com.dementia.hometracker.data.repository

import com.dementia.hometracker.data.local.dao.LocationEventDao
import com.dementia.hometracker.data.local.entity.LocationEventEntity
import com.dementia.hometracker.domain.model.EventType
import com.dementia.hometracker.domain.model.LocationEvent
import com.dementia.hometracker.domain.repository.LocationEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LocationEventRepositoryImpl @Inject constructor(
    private val dao: LocationEventDao
) : LocationEventRepository {

    override fun getEventsForDevice(deviceId: Long): Flow<List<LocationEvent>> =
        dao.getEventsForDevice(deviceId).map { entities -> entities.map { it.toDomain() } }

    override fun getRecentEvents(limitCount: Int): Flow<List<LocationEvent>> =
        dao.getRecentEvents(limitCount).map { entities -> entities.map { it.toDomain() } }

    override suspend fun insertEvent(event: LocationEvent): Long =
        dao.insertEvent(event.toEntity())

    override suspend fun deleteEventsOlderThan(timestampMillis: Long) =
        dao.deleteEventsOlderThan(timestampMillis)

    override suspend fun getLastEventForDevice(deviceId: Long): LocationEvent? =
        dao.getLastEventForDevice(deviceId)?.toDomain()
}

private fun LocationEventEntity.toDomain() = LocationEvent(
    id = id,
    deviceId = deviceId,
    roomId = roomId,
    roomName = roomName,
    rssi = rssi,
    timestampMillis = timestampMillis,
    eventType = runCatching { EventType.valueOf(eventType) }.getOrDefault(EventType.SEEN)
)

private fun LocationEvent.toEntity() = LocationEventEntity(
    id = id,
    deviceId = deviceId,
    roomId = roomId,
    roomName = roomName,
    rssi = rssi,
    timestampMillis = timestampMillis,
    eventType = eventType.name
)
