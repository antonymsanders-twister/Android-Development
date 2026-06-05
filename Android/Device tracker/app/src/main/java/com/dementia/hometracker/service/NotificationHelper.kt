package com.dementia.hometracker.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.dementia.hometracker.domain.model.Device
import com.dementia.hometracker.presentation.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val SERVICE_CHANNEL_ID = "ble_tracker_channel"
        const val ALERT_CHANNEL_ID = "alert_channel"
        const val SERVICE_NOTIFICATION_ID = 1001
        private var alertNotificationId = 2000
    }

    init {
        createChannels()
    }

    private fun createChannels() {
        val notificationManager = context.getSystemService(NotificationManager::class.java)

        val serviceChannel = NotificationChannel(
            SERVICE_CHANNEL_ID,
            "Device Tracking",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Running in background to track your items"
        }

        val alertChannel = NotificationChannel(
            ALERT_CHANNEL_ID,
            "Missing Item Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts when tracked items go missing"
            enableVibration(true)
        }

        notificationManager.createNotificationChannels(listOf(serviceChannel, alertChannel))
    }

    fun buildServiceNotification(): Notification {
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(context, SERVICE_CHANNEL_ID)
            .setContentTitle("Home Device Tracker")
            .setContentText("Monitoring your tracked items")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    fun sendMissingDeviceAlert(device: Device) {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("deviceId", device.id)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, device.id.toInt(), intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, ALERT_CHANNEL_ID)
            .setContentTitle("Item not found: ${device.name}")
            .setContentText("Not seen for over ${device.alertAfterMinutes} minutes")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(alertNotificationId++, notification)
    }
}
