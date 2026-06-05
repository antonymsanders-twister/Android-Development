package com.dementia.hometracker.data.ble

import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import javax.inject.Inject
import javax.inject.Singleton

class BleException(message: String) : Exception(message)

@Singleton
class BleScanner @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val bluetoothManager = context.getSystemService(BluetoothManager::class.java)
    private val adapter get() = bluetoothManager?.adapter
    private val scanner get() = adapter?.bluetoothLeScanner

    fun scanFlow(mode: Int = ScanSettings.SCAN_MODE_LOW_POWER): Flow<BleScanResult> =
        callbackFlow {
            val settings = ScanSettings.Builder()
                .setScanMode(mode)
                .build()

            val callback = object : ScanCallback() {
                override fun onScanResult(callbackType: Int, result: ScanResult) {
                    trySend(result.toBleScanResult())
                }

                override fun onScanFailed(errorCode: Int) {
                    close(BleException("BLE scan failed with error code: $errorCode"))
                }
            }

            val bleScanner = scanner
            if (bleScanner == null) {
                close(BleException("Bluetooth adapter or scanner unavailable"))
                return@callbackFlow
            }

            bleScanner.startScan(null, settings, callback)
            awaitClose { bleScanner.stopScan(callback) }
        }
        .conflate()

    fun isBluetoothEnabled(): Boolean = adapter?.isEnabled == true
}

private fun ScanResult.toBleScanResult() = BleScanResult(
    macAddress = device.address,
    deviceName = device.name,
    rssi = rssi,
    timestampNanos = timestampNanos,
    serviceUuids = scanRecord?.serviceUuids?.map { it.toString() } ?: emptyList()
)
