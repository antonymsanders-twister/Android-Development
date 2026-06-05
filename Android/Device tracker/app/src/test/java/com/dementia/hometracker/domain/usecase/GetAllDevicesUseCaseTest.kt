package com.dementia.hometracker.domain.usecase

import com.dementia.hometracker.domain.model.Device
import com.dementia.hometracker.domain.repository.DeviceRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetAllDevicesUseCaseTest {

    private val repository: DeviceRepository = mockk()
    private val useCase = GetAllDevicesUseCase(repository)

    @Test
    fun `invoke returns devices from repository`() = runTest {
        val devices = listOf(
            Device(id = 1L, name = "Keys", macAddress = "AA:BB"),
            Device(id = 2L, name = "Wallet", macAddress = "CC:DD")
        )
        every { repository.getAllDevices() } returns flowOf(devices)

        val result = useCase().first()

        assertThat(result).hasSize(2)
        assertThat(result[0].name).isEqualTo("Keys")
        assertThat(result[1].name).isEqualTo("Wallet")
    }

    @Test
    fun `invoke returns empty list when no devices`() = runTest {
        every { repository.getAllDevices() } returns flowOf(emptyList())

        val result = useCase().first()

        assertThat(result).isEmpty()
    }
}
