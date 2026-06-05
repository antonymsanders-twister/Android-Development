package com.homedevicetracker.data.repository

import androidx.lifecycle.LiveData
import com.homedevicetracker.data.dao.AlertDao
import com.homedevicetracker.data.model.AlertEvent

class AlertRepository(private val dao: AlertDao) {
    val allAlerts: LiveData<List<AlertEvent>> = dao.getAllAlerts()
    val recentAlerts: LiveData<List<AlertEvent>> = dao.getRecentAlerts(50)
    val totalAlertCount: LiveData<Int> = dao.getTotalAlertCount()

    suspend fun insert(alert: AlertEvent): Long = dao.insertAlert(alert)
    suspend fun update(alert: AlertEvent) = dao.updateAlert(alert)
    fun getAlertsForDevice(deviceId: Long): LiveData<List<AlertEvent>> = dao.getAlertsForDevice(deviceId)
    suspend fun deleteOldAlerts(olderThan: Long) = dao.deleteOldAlerts(olderThan)
}
