package com.homedevicetracker.service

import android.annotation.SuppressLint
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.homedevicetracker.DeviceTrackerApp
import com.homedevicetracker.data.model.AlertEvent
import com.homedevicetracker.data.model.AlertType
import com.homedevicetracker.data.model.Device
import com.homedevicetracker.data.model.DeviceStatus
import com.homedevicetracker.utils.EmailHelper
import com.homedevicetracker.utils.NotificationHelper
import com.homedevicetracker.utils.SmsHelper
import kotlinx.coroutines.*

class DeviceScanService : Service() {
    private val TAG = "DeviceScanService"
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var bluetoothAdapter: BluetoothAdapter? = null
    private var bleScanner: BluetoothLeScanner? = null
    private val recentlySeenMacs = mutableMapOf<String, Long>()
    private val DEVICE_TIMEOUT_MS = 120_000L  // 2 minutes without signal = left
    private var scanJob: Job? = null

    companion object {
        const val ACTION_START = "com.homedevicetracker.START_SCAN"
        const val ACTION_STOP = "com.homedevicetracker.STOP_SCAN"
        var isRunning = false

        fun start(context: Context) {
            val intent = Intent(context, DeviceScanService::class.java).apply {
                action = ACTION_START
            }
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, DeviceScanService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        val btManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = btManager.adapter
        bleScanner = bluetoothAdapter?.bluetoothLeScanner
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopScanLoop()
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                startForeground(NotificationHelper.NOTIFICATION_ID_SERVICE,
                    NotificationHelper.buildServiceNotification(this))
                isRunning = true
                startScanLoop()
            }
        }
        return START_STICKY
    }

    private fun startScanLoop() {
        scanJob = serviceScope.launch {
            while (isActive) {
                performScan()
                checkForDepartures()
                delay(30_000L)  // Scan every 30 seconds
            }
        }
    }

    private fun stopScanLoop() {
        scanJob?.cancel()
        stopBleScan()
        isRunning = false
    }

    @SuppressLint("MissingPermission")
    private suspend fun performScan() {
        val app = application as DeviceTrackerApp
        val trackedDevices = app.deviceRepository.getTrackedDevicesList()
        if (trackedDevices.isEmpty()) return

        val trackedMacs = trackedDevices.map { it.macAddress.uppercase() }.toSet()
        val foundMacs = mutableSetOf<String>()

        val scanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val mac = result.device.address.uppercase()
                if (mac in trackedMacs) {
                    foundMacs.add(mac)
                    recentlySeenMacs[mac] = System.currentTimeMillis()
                }
            }
            override fun onScanFailed(errorCode: Int) {
                Log.w(TAG, "BLE scan failed: $errorCode")
            }
        }

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_POWER)
            .build()

        try {
            bleScanner?.startScan(null, settings, scanCallback)
            delay(10_000L)  // Scan for 10 seconds
            bleScanner?.stopScan(scanCallback)
        } catch (e: Exception) {
            Log.e(TAG, "Scan error", e)
        }

        // Process results
        for (device in trackedDevices) {
            val mac = device.macAddress.uppercase()
            val wasHome = device.status == DeviceStatus.HOME
            val isHome = mac in foundMacs

            if (!wasHome && isHome) {
                onDeviceEntered(device)
            }
        }
    }

    private suspend fun checkForDepartures() {
        val app = application as DeviceTrackerApp
        val trackedDevices = app.deviceRepository.getTrackedDevicesList()
        val now = System.currentTimeMillis()

        for (device in trackedDevices) {
            if (device.status != DeviceStatus.HOME) continue
            val mac = device.macAddress.uppercase()
            val lastSeen = recentlySeenMacs[mac] ?: device.lastSeen
            if (now - lastSeen > DEVICE_TIMEOUT_MS) {
                onDeviceLeft(device)
            }
        }
    }

    private suspend fun onDeviceEntered(device: Device) {
        Log.d(TAG, "Device entered: ${device.name}")
        val app = application as DeviceTrackerApp
        val now = System.currentTimeMillis()

        app.deviceRepository.updateStatus(device.id, DeviceStatus.HOME, now)

        val alert = AlertEvent(
            deviceId = device.id,
            deviceName = device.name,
            alertType = AlertType.DEVICE_ENTERED,
            timestamp = now,
            message = "${device.name} has arrived home"
        )
        val alertId = app.alertRepository.insert(alert)

        if (device.alertOnEntry) {
            val title = "Device Arrived: ${device.name}"
            val msg = "${device.name} has arrived home"
            NotificationHelper.sendDeviceAlert(this, title, msg)
            sendEmailAlerts(app, device, "Device Arrived Home", msg, alertId)
            sendSmsAlerts(app, device, msg)
        }
    }

    private suspend fun onDeviceLeft(device: Device) {
        Log.d(TAG, "Device left: ${device.name}")
        val app = application as DeviceTrackerApp
        val now = System.currentTimeMillis()

        app.deviceRepository.updateStatus(device.id, DeviceStatus.AWAY, now)
        recentlySeenMacs.remove(device.macAddress.uppercase())

        val alert = AlertEvent(
            deviceId = device.id,
            deviceName = device.name,
            alertType = AlertType.DEVICE_LEFT,
            timestamp = now,
            message = "${device.name} has left home"
        )
        val alertId = app.alertRepository.insert(alert)

        if (device.alertOnExit) {
            val title = "Device Left: ${device.name}"
            val msg = "${device.name} has left home"
            NotificationHelper.sendDeviceAlert(this, title, msg)
            sendEmailAlerts(app, device, "Device Left Home", msg, alertId)
            sendSmsAlerts(app, device, msg)
        }
    }

    private suspend fun sendEmailAlerts(
        app: DeviceTrackerApp,
        device: Device,
        subject: String,
        shortMsg: String,
        alertId: Long
    ) {
        val subscribers = app.subscriberRepository.getEmailSubscribers()
        if (subscribers.isEmpty()) return
        val emailAddresses = subscribers.map { it.email }
        val body = EmailHelper.buildAlertEmailBody(device.name, shortMsg, System.currentTimeMillis(), device.ownerName)
        val result = EmailHelper.sendAlert(this, emailAddresses, "Home Device Alert: $subject", body)
        if (result.isSuccess) {
            val savedAlert = app.alertRepository.allAlerts.value?.find { it.id == alertId }
            savedAlert?.let { app.alertRepository.update(it.copy(emailSent = true)) }
        } else {
            Log.w(TAG, "Email send failed: ${result.exceptionOrNull()?.message}")
        }
    }

    private fun sendSmsAlerts(app: DeviceTrackerApp, device: Device, message: String) {
        serviceScope.launch {
            val subscribers = app.subscriberRepository.getSmsSubscribers()
            for (sub in subscribers) {
                if (sub.phone.isNotBlank()) {
                    SmsHelper.sendSms(sub.phone, message)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun stopBleScan() {
        try { bleScanner?.flushPendingScanResults(null) } catch (_: Exception) {}
    }

    override fun onDestroy() {
        super.onDestroy()
        stopScanLoop()
        serviceScope.cancel()
        isRunning = false
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
