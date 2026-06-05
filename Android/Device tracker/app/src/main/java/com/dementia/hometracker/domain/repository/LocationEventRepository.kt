package com.dementia.hometracker.domain.repository

import com.dementia.hometracker.domain.model.LocationEvent
import kotlinx.coroutines.flow.Flow

interface LocationEventRepository {
    fun getEventsForDevice(deviceId: Long): Flow<List<LocationEvent>>
    fun getRecentEvents(limitCount: Int): Flow<List<LocationEvent>>
    suspend fun insertEvent(event: LocationEvent): Long
    suspend fun deleteEventsOlderThan(timestampMillis: Long)
    suspend fun getLastEventForDevice(deviceId: Long): LocationEvent?
}
