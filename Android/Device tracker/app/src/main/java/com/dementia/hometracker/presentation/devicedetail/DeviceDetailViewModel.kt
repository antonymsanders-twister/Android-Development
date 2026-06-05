package com.dementia.hometracker.presentation.devicedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dementia.hometracker.domain.model.Device
import com.dementia.hometracker.domain.model.EventType
import com.dementia.hometracker.domain.model.LocationEvent
import com.dementia.hometracker.domain.usecase.DeleteDeviceUseCase
import com.dementia.hometracker.domain.usecase.GetDeviceByIdUseCase
import com.dementia.hometracker.domain.usecase.GetDeviceHistoryUseCase
import com.dementia.hometracker.domain.usecase.RecordLocationEventUseCase
import com.dementia.hometracker.domain.usecase.UpdateDeviceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDeviceByIdUseCase: GetDeviceByIdUseCase,
    private val getDeviceHistoryUseCase: GetDeviceHistoryUseCase,
    private val updateDeviceUseCase: UpdateDeviceUseCase,
    private val deleteDeviceUseCase: DeleteDeviceUseCase,
    private val recordLocationEventUseCase: RecordLocationEventUseCase
) : ViewModel() {

    data class UiState(
        val device: Device? = null,
        val history: List<LocationEvent> = emptyList(),
        val isLoading: Boolean = true,
        val showDeleteConfirm: Boolean = false,
        val isDeleted: Boolean = false
    )

    private val deviceId: Long = checkNotNull(savedStateHandle["deviceId"])
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadDevice()
        loadHistory()
    }

    private fun loadDevice() {
        viewModelScope.launch {
            val device = getDeviceByIdUseCase(deviceId)
            _uiState.update { it.copy(device = device, isLoading = false) }
        }
    }

    private fun loadHistory() {
        viewModelScope.launch {
            getDeviceHistoryUseCase(deviceId).collect { events ->
                _uiState.update { it.copy(history = events) }
            }
        }
    }

    fun onManualLocationUpdate(roomId: Long?, roomName: String?) {
        val device = _uiState.value.device ?: return
        viewModelScope.launch {
            val updated = device.copy(
                roomId = roomId,
                lastSeenAt = System.currentTimeMillis()
            )
            updateDeviceUseCase(updated)
            recordLocationEventUseCase(
                LocationEvent(
                    deviceId = deviceId,
                    roomId = roomId,
                    roomName = roomName,
                    timestampMillis = System.currentTimeMillis(),
                    eventType = EventType.MANUAL_UPDATE
                )
            )
            _uiState.update { it.copy(device = updated) }
        }
    }

    fun onShowDeleteConfirm() {
        _uiState.update { it.copy(showDeleteConfirm = true) }
    }

    fun onDismissDeleteConfirm() {
        _uiState.update { it.copy(showDeleteConfirm = false) }
    }

    fun onDeleteDevice() {
        val device = _uiState.value.device ?: return
        viewModelScope.launch {
            deleteDeviceUseCase(device)
            _uiState.update { it.copy(isDeleted = true, showDeleteConfirm = false) }
        }
    }

    fun onAlertSettingsChanged(minutes: Int, leaveHome: Boolean) {
        val device = _uiState.value.device ?: return
        viewModelScope.launch {
            val updated = device.copy(
                alertAfterMinutes = minutes,
                alertOnLeaveHome = leaveHome
            )
            updateDeviceUseCase(updated)
            _uiState.update { it.copy(device = updated) }
        }
    }
}
