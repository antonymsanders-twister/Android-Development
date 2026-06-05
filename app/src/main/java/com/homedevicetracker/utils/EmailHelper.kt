package com.homedevicetracker.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import com.homedevicetracker.data.model.SmtpSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

object EmailHelper {

    fun getSmtpSettings(context: Context): SmtpSettings {
        val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
        return SmtpSettings(
            host = prefs.getString("smtp_host", "smtp.gmail.com") ?: "smtp.gmail.com",
            port = prefs.getString("smtp_port", "587")?.toIntOrNull() ?: 587,
            username = prefs.getString("smtp_username", "") ?: "",
            password = prefs.getString("smtp_password", "") ?: "",
            fromName = prefs.getString("smtp_from_name", "Home Device Tracker") ?: "Home Device Tracker",
            useTls = prefs.getBoolean("smtp_use_tls", true)
        )
    }

    suspend fun sendAlert(
        context: Context,
        toAddresses: List<String>,
        subject: String,
        body: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val settings = getSmtpSettings(context)
        if (settings.username.isBlank() || settings.password.isBlank()) {
            return@withContext Result.failure(Exception("SMTP credentials not configured"))
        }
        if (toAddresses.isEmpty()) {
            return@withContext Result.failure(Exception("No recipients"))
        }
        runCatching {
            val props = Properties().apply {
                put("mail.smtp.auth", "true")
                put("mail.smtp.host", settings.host)
                put("mail.smtp.port", settings.port.toString())
                if (settings.useTls) {
                    put("mail.smtp.starttls.enable", "true")
                    put("mail.smtp.starttls.required", "true")
                }
                put("mail.smtp.ssl.protocols", "TLSv1.2")
                put("mail.smtp.timeout", "15000")
                put("mail.smtp.connectiontimeout", "15000")
            }
            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication() =
                    PasswordAuthentication(settings.username, settings.password)
            })
            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(settings.username, settings.fromName))
                setRecipients(Message.RecipientType.TO, toAddresses.map { InternetAddress(it) }.toTypedArray())
                setSubject(subject)
                setText(body, "utf-8", "html")
            }
            Transport.send(message)
        }
    }

    fun buildAlertEmailBody(deviceName: String, eventType: String, timestamp: Long, ownerName: String): String {
        val timeStr = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date(timestamp))
        return """
            <html><body style="font-family: Arial, sans-serif; padding: 20px;">
            <h2 style="color: #2196F3;">Home Device Tracker Alert</h2>
            <div style="background: #f5f5f5; padding: 15px; border-radius: 8px; margin: 10px 0;">
                <p><strong>Event:</strong> $eventType</p>
                <p><strong>Device:</strong> $deviceName</p>
                ${if (ownerName.isNotBlank()) "<p><strong>Owner:</strong> $ownerName</p>" else ""}
                <p><strong>Time:</strong> $timeStr</p>
            </div>
            <p style="color: #666; font-size: 12px;">This is an automated alert from Home Device Tracker.</p>
            </body></html>
        """.trimIndent()
    }
}
