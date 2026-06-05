package com.dementia.hometracker.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dementia.hometracker.domain.model.Device
import com.dementia.hometracker.domain.model.DeviceStatus
import com.dementia.hometracker.domain.model.Room
import com.dementia.hometracker.domain.usecase.GetAllDevicesUseCase
import com.dementia.hometracker.domain.usecase.GetAllRoomsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getAllDevicesUseCase: GetAllDevicesUseCase,
    private val getAllRoomsUseCase: GetAllRoomsUseCase
) : ViewModel() {

    data class UiState(
        val devices: List<Device> = emptyList(),
        val rooms: List<Room> = emptyList(),
        val selectedRoomFilter: Long? = null,
        val isLoading: Boolean = true,
        val missingCount: Int = 0
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                getAllDevicesUseCase(),
                getAllRoomsUseCase()
            ) { devices, rooms -> devices to rooms }
                .collect { (devices, rooms) ->
                    _uiState.update { state ->
                        val filtered = if (state.selectedRoomFilter != null) {
                            devices.filter { it.roomId == state.selectedRoomFilter }
                        } else {
                            devices
                        }
                        state.copy(
                            devices = filtered,
                            rooms = rooms,
                            isLoading = false,
                            missingCount = devices.count { it.status == DeviceStatus.MISSING }
                        )
                    }
                }
        }
    }

    fun onRoomFilterSelected(roomId: Long?) {
        _uiState.update { it.copy(selectedRoomFilter = roomId) }
        // Reload with filter applied
        viewModelScope.launch {
            getAllDevicesUseCase().collect { devices ->
                _uiState.update { state ->
                    val filtered = if (roomId != null) {
                        devices.filter { it.roomId == roomId }
                    } else {
                        devices
                    }
                    state.copy(devices = filtered)
                }
            }
        }
    }
}
