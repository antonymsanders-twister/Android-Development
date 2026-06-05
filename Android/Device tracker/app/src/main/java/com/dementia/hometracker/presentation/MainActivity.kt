package com.dementia.hometracker.presentation

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.dementia.hometracker.data.preferences.AppPreferences
import com.dementia.hometracker.presentation.navigation.NavGraph
import com.dementia.hometracker.presentation.navigation.Screen
import com.dementia.hometracker.presentation.theme.HomeTrackerTheme
import com.dementia.hometracker.service.BleTrackerService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var appPreferences: AppPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        startBleService()

        setContent {
            val highContrast by appPreferences.highContrastEnabled
                .collectAsStateWithLifecycle(initialValue = false)

            HomeTrackerTheme(highContrast = highContrast) {
                val navController = rememberNavController()
                val startDestination = resolveStartDestination()
                NavGraph(
                    navController = navController,
                    startDestination = startDestination
                )
            }
        }
    }

    private fun startBleService() {
        val intent = Intent(this, BleTrackerService::class.java).apply {
            action = BleTrackerService.ACTION_START
        }
        startForegroundService(intent)
    }

    private fun resolveStartDestination(): String {
        val deviceId = intent?.getLongExtra("deviceId", -1L) ?: -1L
        return if (deviceId != -1L) Screen.DeviceDetail.createRoute(deviceId)
        else Screen.Dashboard.route
    }
}
