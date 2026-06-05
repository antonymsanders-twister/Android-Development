package com.dementia.hometracker.domain.usecase

import com.dementia.hometracker.domain.model.LocationEvent
import com.dementia.hometracker.domain.repository.LocationEventRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDeviceHistoryUseCase @Inject constructor(
    private val repository: LocationEventRepository
) {
    operator fun invoke(deviceId: Long): Flow<List<LocationEvent>> =
        repository.getEventsForDevice(deviceId)
}
