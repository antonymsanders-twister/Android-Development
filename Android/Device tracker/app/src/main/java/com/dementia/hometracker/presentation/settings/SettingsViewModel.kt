package com.dementia.hometracker.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dementia.hometracker.data.preferences.AppPreferences
import com.dementia.hometracker.domain.model.Room
import com.dementia.hometracker.domain.repository.LocationEventRepository
import com.dementia.hometracker.domain.usecase.AddRoomUseCase
import com.dementia.hometracker.domain.usecase.GetAllRoomsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getAllRoomsUseCase: GetAllRoomsUseCase,
    private val addRoomUseCase: AddRoomUseCase,
    private val locationEventRepository: LocationEventRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {

    data class UiState(
        val rooms: List<Room> = emptyList(),
        val globalAlertMinutes: Int = 60,
        val isHighContrastEnabled: Boolean = false,
        val backgroundScanningEnabled: Boolean = true,
        val cleanupDays: Int = 30,
        val caregiverPin: String? = null,
        val showAddRoomDialog: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                getAllRoomsUseCase(),
                appPreferences.globalAlertMinutes,
                appPreferences.highContrastEnabled,
                appPreferences.backgroundScanningEnabled,
                appPreferences.cleanupDays
            ) { rooms, alertMin, highContrast, scanning, cleanup ->
                UiState(
                    rooms = rooms,
                    globalAlertMinutes = alertMin,
                    isHighContrastEnabled = highContrast,
                    backgroundScanningEnabled = scanning,
                    cleanupDays = cleanup
                )
            }.collect { state -> _uiState.value = state }
        }
    }

    fun onAddRoom(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            addRoomUseCase(Room(name = name.trim()))
            _uiState.update { it.copy(showAddRoomDialog = false) }
        }
    }

    fun onShowAddRoomDialog() = _uiState.update { it.copy(showAddRoomDialog = true) }
    fun onDismissAddRoomDialog() = _uiState.update { it.copy(showAddRoomDialog = false) }

    fun onGlobalAlertMinutesChanged(minutes: Int) {
        viewModelScope.launch { appPreferences.setGlobalAlertMinutes(minutes) }
    }

    fun onHighContrastToggled() {
        viewModelScope.launch {
            appPreferences.setHighContrastEnabled(!_uiState.value.isHighContrastEnabled)
        }
    }

    fun onBackgroundScanningToggled() {
        viewModelScope.launch {
            appPreferences.setBackgroundScanningEnabled(!_uiState.value.backgroundScanningEnabled)
        }
    }

    fun onCleanupDaysChanged(days: Int) {
        viewModelScope.launch { appPreferences.setCleanupDays(days) }
    }

    fun onTriggerHistoryCleanup() {
        viewModelScope.launch {
            val days = _uiState.value.cleanupDays
            val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days.toLong())
            locationEventRepository.deleteEventsOlderThan(cutoff)
        }
    }
}
