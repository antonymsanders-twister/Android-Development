package com.dementia.hometracker.service

import android.bluetooth.le.ScanSettings
import android.content.Intent
import android.os.IBinder
import androidx.lifecycle.LifecycleService
import com.dementia.hometracker.data.ble.BleScanner
import com.dementia.hometracker.data.ble.BleScanResult
import com.dementia.hometracker.data.ble.RssiRoomMapper
import com.dementia.hometracker.domain.model.DeviceStatus
import com.dementia.hometracker.domain.model.EventType
import com.dementia.hometracker.domain.model.LocationEvent
import com.dementia.hometracker.domain.repository.DeviceRepository
import com.dementia.hometracker.domain.repository.LocationEventRepository
import com.dementia.hometracker.domain.repository.RoomRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

@AndroidEntryPoint
class BleTrackerService : LifecycleService() {

    @Inject lateinit var bleScanner: BleScanner
    @Inject lateinit var rssiRoomMapper: RssiRoomMapper
    @Inject lateinit var deviceRepository: DeviceRepository
    @Inject lateinit var locationEventRepository: LocationEventRepository
    @Inject lateinit var roomRepository: RoomRepository
    @Inject lateinit var notificationHelper: NotificationHelper

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var scanJob: Job? = null

    // Rolling anchor RSSI window: anchorMac -> list of (timestampMillis, rssi)
    private val anchorWindow = ConcurrentHashMap<String, MutableList<Pair<Long, Int>>>()
    private val windowDurationMillis = 10_000L

    companion object {
        const val ACTION_START = "com.dementia.hometracker.START_SCAN"
        const val ACTION_STOP = "com.dementia.hometracker.STOP_SCAN"
        const val ACTION_FIND_NOW = "com.dementia.hometracker.FIND_NOW"
    }

    override fun onCreate() {
        super.onCreate()
        startForeground(
            NotificationHelper.SERVICE_NOTIFICATION_ID,
            notificationHelper.buildServiceNotification()
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        when (intent?.action) {
            ACTION_START -> startTracking(ScanSettings.SCAN_MODE_LOW_POWER)
            ACTION_STOP -> stopTracking()
            ACTION_FIND_NOW -> startHighPowerScan(durationMs = 15_000L)
        }
        return START_STICKY
    }

    private fun startTracking(mode: Int) {
        scanJob?.cancel()
        scanJob = serviceScope.launch {
            bleScanner.scanFlow(mode).collect { result ->
                processScanResult(result)
            }
        }
    }

    private fun startHighPowerScan(durationMs: Long) {
        startTracking(ScanSettings.SCAN_MODE_BALANCED)
        serviceScope.launch {
            delay(durationMs)
            startTracking(ScanSettings.SCAN_MODE_LOW_POWER)
        }
    }

    private fun stopTracking() {
        scanJob?.cancel()
        scanJob = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private suspend fun processScanResult(result: BleScanResult) {
        val now = System.currentTimeMillis()

        // Update anchor RSSI window
        updateAnchorWindow(result.macAddress, now, result.rssi)
        pruneAnchorWindow(now)

        val device = deviceRepository.getDeviceByMac(result.macAddress) ?: return

        val inferredRoomId = rssiRoomMapper.inferRoom(anchorWindow.toMap())
        val newStatus = rssiToStatus(result.rssi)

        val updated = device.copy(
            lastSeenAt = now,
            roomId = inferredRoomId ?: device.roomId,
            status = newStatus
        )
        deviceRepository.updateDevice(updated)

        val roomName = inferredRoomId?.let {
            roomRepository.getAllRooms().first().find { r -> r.id == it }?.name
        }

        locationEventRepository.insertEvent(
            LocationEvent(
                deviceId = device.id,
                roomId = inferredRoomId,
                roomName = roomName,
                rssi = result.rssi,
                timestampMillis = now,
                eventType = EventType.SEEN
            )
        )
    }

    private fun updateAnchorWindow(mac: String, timestampMillis: Long, rssi: Int) {
        anchorWindow.getOrPut(mac) { mutableListOf() }.add(timestampMillis to rssi)
    }

    private fun pruneAnchorWindow(now: Long) {
        val cutoff = now - windowDurationMillis
        anchorWindow.forEach { (mac, readings) ->
            readings.removeAll { it.first < cutoff }
            if (readings.isEmpty()) anchorWindow.remove(mac)
        }
    }

    private fun rssiToStatus(rssi: Int): DeviceStatus = when {
        rssi > -70 -> DeviceStatus.HOME_NEARBY
        rssi > -90 -> DeviceStatus.HOME_FAR
        else -> DeviceStatus.AWAY
    }

    override fun onBind(intent: Intent): IBinder? = super.onBind(intent)

    override fun onDestroy() {
        scanJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }
}
