package com.dementia.hometracker.domain.usecase

import com.dementia.hometracker.domain.model.Device
import com.dementia.hometracker.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllDevicesUseCase @Inject constructor(
    private val repository: DeviceRepository
) {
    operator fun invoke(): Flow<List<Device>> = repository.getAllDevices()
}
