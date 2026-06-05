package com.dementia.hometracker.presentation

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.dementia.hometracker.domain.model.Device
import com.dementia.hometracker.domain.model.DeviceStatus
import com.dementia.hometracker.domain.model.Room
import com.dementia.hometracker.domain.usecase.GetAllDevicesUseCase
import com.dementia.hometracker.domain.usecase.GetAllRoomsUseCase
import com.dementia.hometracker.presentation.dashboard.DashboardViewModel
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    @get:Rule
    val instantTaskRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var getAllDevicesUseCase: GetAllDevicesUseCase
    private lateinit var getAllRoomsUseCase: GetAllRoomsUseCase
    private lateinit var viewModel: DashboardViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getAllDevicesUseCase = mockk()
        getAllRoomsUseCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state shows loading`() = runTest {
        every { getAllDevicesUseCase() } returns flowOf(emptyList())
        every { getAllRoomsUseCase() } returns flowOf(emptyList())

        viewModel = DashboardViewModel(getAllDevicesUseCase, getAllRoomsUseCase)

        viewModel.uiState.test {
            val initial = awaitItem()
            assertThat(initial.isLoading).isTrue()
            cancel()
        }
    }

    @Test
    fun `missing count reflects MISSING status devices`() = runTest {
        val devices = listOf(
            Device(id = 1L, name = "Keys", macAddress = "AA", status = DeviceStatus.MISSING),
            Device(id = 2L, name = "Wallet", macAddress = "BB", status = DeviceStatus.HOME_NEARBY)
        )
        every { getAllDevicesUseCase() } returns flowOf(devices)
        every { getAllRoomsUseCase() } returns flowOf(emptyList())

        viewModel = DashboardViewModel(getAllDevicesUseCase, getAllRoomsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            // May receive loading state first, skip to loaded state
            val loaded = if (state.isLoading) awaitItem() else state
            assertThat(loaded.missingCount).isEqualTo(1)
            cancel()
        }
    }

    @Test
    fun `room filter reduces device list`() = runTest {
        val rooms = listOf(Room(id = 1L, name = "Kitchen"))
        val devices = listOf(
            Device(id = 1L, name = "Keys", macAddress = "AA", roomId = 1L),
            Device(id = 2L, name = "Wallet", macAddress = "BB", roomId = null)
        )
        every { getAllDevicesUseCase() } returns flowOf(devices)
        every { getAllRoomsUseCase() } returns flowOf(rooms)

        viewModel = DashboardViewModel(getAllDevicesUseCase, getAllRoomsUseCase)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onRoomFilterSelected(1L)

        viewModel.uiState.test {
            skipItems(1)
            val state = awaitItem()
            assertThat(state.devices.all { it.roomId == 1L }).isTrue()
            cancel()
        }
    }
}
