package com.dementia.hometracker.domain.usecase

import com.dementia.hometracker.domain.model.Device
import com.dementia.hometracker.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMissingDevicesUseCase @Inject constructor(
    private val repository: DeviceRepository
) {
    operator fun invoke(currentTimeMillis: Long): Flow<List<Device>> =
        repository.getMissingDevices(currentTimeMillis)
}
