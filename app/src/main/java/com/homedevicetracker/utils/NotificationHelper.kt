package com.homedevicetracker.utils

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.homedevicetracker.R
import com.homedevicetracker.ui.MainActivity

object NotificationHelper {
    const val CHANNEL_DEVICE_ALERTS = "device_alerts"
    const val CHANNEL_SCAN_SERVICE = "scan_service"
    const val NOTIFICATION_ID_SERVICE = 1001

    fun createNotificationChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        NotificationChannel(
            CHANNEL_DEVICE_ALERTS,
            "Device Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications for device entry and exit events"
            enableVibration(true)
            manager.createNotificationChannel(this)
        }

        NotificationChannel(
            CHANNEL_SCAN_SERVICE,
            "Scanning Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Background device scanning status"
            manager.createNotificationChannel(this)
        }
    }

    fun buildServiceNotification(context: Context): Notification {
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(context, CHANNEL_SCAN_SERVICE)
            .setContentTitle("Home Device Tracker")
            .setContentText("Monitoring home devices…")
            .setSmallIcon(R.drawable.ic_home_tracker)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    fun sendDeviceAlert(context: Context, title: String, message: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_DEVICE_ALERTS)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setSmallIcon(R.drawable.ic_home_tracker)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
