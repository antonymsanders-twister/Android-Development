package com.dementia.hometracker.domain.usecase

import com.dementia.hometracker.domain.model.Device
import com.dementia.hometracker.domain.repository.DeviceRepository
import javax.inject.Inject

class UpdateDeviceUseCase @Inject constructor(
    private val repository: DeviceRepository
) {
    suspend operator fun invoke(device: Device) = repository.updateDevice(device)
}
