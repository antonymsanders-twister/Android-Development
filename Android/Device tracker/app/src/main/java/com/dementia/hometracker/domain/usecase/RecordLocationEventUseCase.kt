package com.dementia.hometracker.domain.usecase

import com.dementia.hometracker.domain.model.LocationEvent
import com.dementia.hometracker.domain.repository.LocationEventRepository
import javax.inject.Inject

class RecordLocationEventUseCase @Inject constructor(
    private val repository: LocationEventRepository
) {
    suspend operator fun invoke(event: LocationEvent): Long = repository.insertEvent(event)
}
