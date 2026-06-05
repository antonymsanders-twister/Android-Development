package com.dementia.hometracker.presentation.devicedetail

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.dementia.hometracker.presentation.common.ConfirmDialog
import com.dementia.hometracker.presentation.common.DeviceIcon
import com.dementia.hometracker.presentation.common.LargeButton
import com.dementia.hometracker.presentation.common.StatusBadge
import com.dementia.hometracker.presentation.devicedetail.components.HistoryList
import com.dementia.hometracker.presentation.theme.AlertRed
import com.dementia.hometracker.service.BleTrackerService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetailScreen(
    navController: NavHostController,
    viewModel: DeviceDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) navController.popBackStack()
    }

    if (uiState.showDeleteConfirm) {
        ConfirmDialog(
            title = "Delete Item",
            message = "Remove ${uiState.device?.name} from tracking? This cannot be undone.",
            confirmLabel = "Delete",
            onConfirm = viewModel::onDeleteDevice,
            onDismiss = viewModel::onDismissDeleteConfirm
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.device?.name ?: "Item Detail") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        val device = uiState.device
        if (device == null) return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            DeviceIcon(
                iconType = device.iconType,
                contentDescription = device.name,
                modifier = Modifier.size(72.dp)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = uiState.history.firstOrNull()?.roomName ?: "Location unknown",
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(Modifier.height(4.dp))
            StatusBadge(status = device.status)

            Spacer(Modifier.height(24.dp))

            LargeButton(
                text = "Find Now",
                onClick = {
                    val intent = Intent(context, BleTrackerService::class.java).apply {
                        action = BleTrackerService.ACTION_FIND_NOW
                    }
                    context.startService(intent)
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(24.dp))
            HorizontalDivider()

            Text(
                text = "Recent History",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            HistoryList(events = uiState.history)

            Spacer(Modifier.height(24.dp))
            HorizontalDivider()

            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            Text(
                text = "Alert if not seen for: ${device.alertAfterMinutes} min",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(24.dp))

            OutlinedButton(
                onClick = viewModel::onShowDeleteConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed)
            ) {
                Text("Delete This Item", style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}
