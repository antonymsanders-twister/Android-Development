package com.homedevicetracker.ui.devices

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.homedevicetracker.DeviceTrackerApp
import com.homedevicetracker.data.model.Device
import kotlinx.coroutines.launch

class DeviceViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as DeviceTrackerApp).deviceRepository
    val allDevices = repo.allDevices

    fun addDevice(device: Device) = viewModelScope.launch { repo.insert(device) }
    fun updateDevice(device: Device) = viewModelScope.launch { repo.update(device) }
    fun deleteDevice(device: Device) = viewModelScope.launch { repo.delete(device) }
}
