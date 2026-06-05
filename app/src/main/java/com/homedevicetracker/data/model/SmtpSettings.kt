package com.homedevicetracker.data.model

data class SmtpSettings(
    val host: String = "smtp.gmail.com",
    val port: Int = 587,
    val username: String = "",
    val password: String = "",
    val fromName: String = "Home Device Tracker",
    val useTls: Boolean = true
)
