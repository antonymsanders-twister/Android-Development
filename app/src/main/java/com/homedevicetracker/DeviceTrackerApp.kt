package com.homedevicetracker

import android.app.Application
import com.homedevicetracker.data.database.AppDatabase
import com.homedevicetracker.data.repository.DeviceRepository
import com.homedevicetracker.data.repository.SubscriberRepository
import com.homedevicetracker.data.repository.AlertRepository

class DeviceTrackerApp : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val deviceRepository by lazy { DeviceRepository(database.deviceDao()) }
    val subscriberRepository by lazy { SubscriberRepository(database.subscriberDao()) }
    val alertRepository by lazy { AlertRepository(database.alertDao()) }

    override fun onCreate() {
        super.onCreate()
        com.homedevicetracker.utils.NotificationHelper.createNotificationChannels(this)
    }
}
