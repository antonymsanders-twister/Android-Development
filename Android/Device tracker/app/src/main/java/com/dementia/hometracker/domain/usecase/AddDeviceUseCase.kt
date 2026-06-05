package com.dementia.hometracker.domain.usecase

import com.dementia.hometracker.domain.model.Device
import com.dementia.hometracker.domain.repository.DeviceRepository
import javax.inject.Inject

class AddDeviceUseCase @Inject constructor(
    private val repository: DeviceRepository
) {
    suspend operator fun invoke(device: Device): Long = repository.insertDevice(device)
}
