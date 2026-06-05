package com.dementia.hometracker.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dementia.hometracker.presentation.adddevice.AddDeviceScreen
import com.dementia.hometracker.presentation.dashboard.DashboardScreen
import com.dementia.hometracker.presentation.devicedetail.DeviceDetailScreen
import com.dementia.hometracker.presentation.settings.SettingsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Dashboard.route
) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController = navController)
        }
        composable(Screen.AddDevice.route) {
            AddDeviceScreen(navController = navController)
        }
        composable(
            route = Screen.DeviceDetail.route,
            arguments = listOf(
                navArgument("deviceId") { type = NavType.LongType }
            )
        ) {
            DeviceDetailScreen(navController = navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
    }
}
