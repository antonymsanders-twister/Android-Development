package com.dementia.hometracker.domain.model

data class LocationEvent(
    val id: Long = 0L,
    val deviceId: Long,
    val roomId: Long? = null,
    val roomName: String? = null,
    val rssi: Int? = null,
    val timestampMillis: Long,
    val eventType: EventType
)

enum class EventType {
    SEEN,
    MANUAL_UPDATE,
    LEFT_HOME,
    ALERT_TRIGGERED
}
