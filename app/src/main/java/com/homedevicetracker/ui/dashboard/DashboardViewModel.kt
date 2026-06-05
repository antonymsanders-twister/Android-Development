package com.homedevicetracker.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.homedevicetracker.DeviceTrackerApp

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as DeviceTrackerApp
    val homeDeviceCount = app.deviceRepository.homeDeviceCount
    val trackedDeviceCount = app.deviceRepository.trackedDeviceCount
    val activeSubscriberCount = app.subscriberRepository.activeSubscriberCount
    val totalAlertCount = app.alertRepository.totalAlertCount
    val recentAlerts = app.alertRepository.recentAlerts
    val trackedDevices = app.deviceRepository.trackedDevices
}
