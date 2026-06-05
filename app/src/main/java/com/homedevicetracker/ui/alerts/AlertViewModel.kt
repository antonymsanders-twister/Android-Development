package com.homedevicetracker.ui.alerts

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.homedevicetracker.DeviceTrackerApp
import kotlinx.coroutines.launch

class AlertViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as DeviceTrackerApp).alertRepository
    val allAlerts = repo.allAlerts

    fun clearOldAlerts() = viewModelScope.launch {
        val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
        repo.deleteOldAlerts(thirtyDaysAgo)
    }
}
