package com.dementia.hometracker.presentation.adddevice

import android.bluetooth.le.ScanSettings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dementia.hometracker.data.ble.BleScanResult
import com.dementia.hometracker.data.ble.BleScanner
import com.dementia.hometracker.domain.model.Device
import com.dementia.hometracker.domain.model.Room
import com.dementia.hometracker.domain.usecase.AddDeviceUseCase
import com.dementia.hometracker.domain.usecase.GetAllRoomsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddDeviceViewModel @Inject constructor(
    private val addDeviceUseCase: AddDeviceUseCase,
    private val getAllRoomsUseCase: GetAllRoomsUseCase,
    private val bleScanner: BleScanner
) : ViewModel() {

    data class UiState(
        val scanResults: List<BleScanResult> = emptyList(),
        val isScanning: Boolean = false,
        val rooms: List<Room> = emptyList(),
        val selectedMac: String? = null,
        val deviceName: String = "",
        val selectedRoomId: Long? = null,
        val selectedIconType: String = "keys",
        val isSaving: Boolean = false,
        val saveSuccess: Boolean = false,
        val errorMessage: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var scanJob: Job? = null
    private val scanTimeoutMs = 30_000L

    init {
        viewModelScope.launch {
            getAllRoomsUseCase().collect { rooms ->
                _uiState.update { it.copy(rooms = rooms) }
            }
        }
    }

    fun onStartScan() {
        scanJob?.cancel()
        _uiState.update { it.copy(isScanning = true, scanResults = emptyList()) }

        scanJob = viewModelScope.launch {
            val seen = mutableSetOf<String>()
            bleScanner.scanFlow(ScanSettings.SCAN_MODE_BALANCED)
                .catch { e ->
                    _uiState.update { it.copy(isScanning = false, errorMessage = e.message) }
                }
                .collect { result ->
                    if (seen.add(result.macAddress)) {
                        _uiState.update { state ->
                            state.copy(scanResults = state.scanResults + result)
                        }
                    }
                }
        }

        viewModelScope.launch {
            delay(scanTimeoutMs)
            onStopScan()
        }
    }

    fun onStopScan() {
        scanJob?.cancel()
        _uiState.update { it.copy(isScanning = false) }
    }

    fun onSelectScanResult(mac: String) {
        onStopScan()
        _uiState.update { it.copy(selectedMac = mac) }
    }

    fun onNameChanged(name: String) = _uiState.update { it.copy(deviceName = name) }

    fun onRoomSelected(roomId: Long?) = _uiState.update { it.copy(selectedRoomId = roomId) }

    fun onIconSelected(iconType: String) = _uiState.update { it.copy(selectedIconType = iconType) }

    fun onSaveDevice() {
        val state = _uiState.value
        if (state.deviceName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter a name for this item") }
            return
        }
        val mac = state.selectedMac ?: java.util.UUID.randomUUID().toString()

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            addDeviceUseCase(
                Device(
                    name = state.deviceName.trim(),
                    macAddress = mac,
                    iconType = state.selectedIconType,
                    roomId = state.selectedRoomId,
                    isManual = state.selectedMac == null,
                    lastSeenAt = System.currentTimeMillis()
                )
            )
            _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
        }
    }

    fun onAddManualDevice() {
        _uiState.update { it.copy(selectedMac = null) }
        onSaveDevice()
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }

    override fun onCleared() {
        scanJob?.cancel()
        super.onCleared()
    }
}
