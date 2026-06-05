package com.dementia.hometracker.data.repository

import com.dementia.hometracker.data.local.dao.DeviceDao
import com.dementia.hometracker.data.local.entity.DeviceEntity
import com.dementia.hometracker.domain.model.Device
import com.dementia.hometracker.domain.model.DeviceStatus
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class DeviceRepositoryImplTest {

    private lateinit var dao: DeviceDao
    private lateinit var repository: DeviceRepositoryImpl

    @Before
    fun setup() {
        dao = mockk(relaxed = true)
        repository = DeviceRepositoryImpl(dao)
    }

    @Test
    fun `getAllDevices maps entities to domain models`() = runTest {
        val entity = DeviceEntity(
            id = 1L,
            name = "House Keys",
            macAddress = "AA:BB:CC:DD:EE:FF",
            iconType = "keys",
            roomId = null,
            lastSeenAt = 1000L,
            isManual = false,
            alertAfterMinutes = 60,
            alertOnLeaveHome = true,
            status = "HOME_NEARBY"
        )
        coEvery { dao.getAllDevices() } returns flowOf(listOf(entity))

        val devices = repository.getAllDevices().first()

        assertThat(devices).hasSize(1)
        assertThat(devices[0].name).isEqualTo("House Keys")
        assertThat(devices[0].macAddress).isEqualTo("AA:BB:CC:DD:EE:FF")
        assertThat(devices[0].status).isEqualTo(DeviceStatus.HOME_NEARBY)
    }

    @Test
    fun `getDeviceByMac returns null when not found`() = runTest {
        coEvery { dao.getDeviceByMac("XX:XX") } returns null

        val result = repository.getDeviceByMac("XX:XX")

        assertThat(result).isNull()
    }

    @Test
    fun `insertDevice delegates to dao`() = runTest {
        val device = Device(name = "Keys", macAddress = "AA:BB:CC")
        coEvery { dao.insertDevice(any()) } returns 42L

        val id = repository.insertDevice(device)

        assertThat(id).isEqualTo(42L)
        coVerify { dao.insertDevice(any()) }
    }

    @Test
    fun `deleteDevice delegates to dao`() = runTest {
        val device = Device(id = 1L, name = "Keys", macAddress = "AA:BB:CC")
        repository.deleteDevice(device)
        coVerify { dao.deleteDevice(any()) }
    }

    @Test
    fun `unknown status string falls back to UNKNOWN`() = runTest {
        val entity = DeviceEntity(
            id = 1L,
            name = "Wallet",
            macAddress = "11:22:33",
            status = "INVALID_STATUS"
        )
        coEvery { dao.getAllDevices() } returns flowOf(listOf(entity))

        val devices = repository.getAllDevices().first()

        assertThat(devices[0].status).isEqualTo(DeviceStatus.UNKNOWN)
    }
}
