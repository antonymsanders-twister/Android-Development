package com.dementia.hometracker.presentation.adddevice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.dementia.hometracker.presentation.adddevice.components.BleScanList
import com.dementia.hometracker.presentation.common.LargeButton
import com.dementia.hometracker.presentation.common.deviceIconTypes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDeviceScreen(
    navController: NavHostController,
    viewModel: AddDeviceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var roomMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) navController.popBackStack()
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Item") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.deviceName,
                onValueChange = viewModel::onNameChanged,
                label = { Text("Item Name (e.g. House Keys)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Icon", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                deviceIconTypes.forEach { iconType ->
                    FilterChip(
                        selected = uiState.selectedIconType == iconType,
                        onClick = { viewModel.onIconSelected(iconType) },
                        label = { Text(iconType.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            ExposedDropdownMenuBox(
                expanded = roomMenuExpanded,
                onExpandedChange = { roomMenuExpanded = it }
            ) {
                OutlinedTextField(
                    value = uiState.rooms.find { it.id == uiState.selectedRoomId }?.name ?: "No room",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Room") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roomMenuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = roomMenuExpanded,
                    onDismissRequest = { roomMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("No room") },
                        onClick = {
                            viewModel.onRoomSelected(null)
                            roomMenuExpanded = false
                        }
                    )
                    uiState.rooms.forEach { room ->
                        DropdownMenuItem(
                            text = { Text(room.name) },
                            onClick = {
                                viewModel.onRoomSelected(room.id)
                                roomMenuExpanded = false
                            }
                        )
                    }
                }
            }

            HorizontalDivider()

            Text("BLE Tag", style = MaterialTheme.typography.titleLarge)

            if (uiState.selectedMac != null) {
                Text(
                    "Selected: ${uiState.selectedMac}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (uiState.isScanning) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator()
                    Text("Scanning for nearby devices...", style = MaterialTheme.typography.bodyLarge)
                }
                TextButton(onClick = viewModel::onStopScan) { Text("Stop Scan") }
            } else {
                LargeButton(
                    text = "Scan for Nearby Devices",
                    onClick = viewModel::onStartScan
                )
            }

            if (uiState.scanResults.isNotEmpty()) {
                BleScanList(
                    results = uiState.scanResults,
                    onSelect = viewModel::onSelectScanResult,
                    modifier = Modifier.height(200.dp)
                )
            }

            HorizontalDivider()

            LargeButton(
                text = if (uiState.isSaving) "Saving..." else "Save Item",
                onClick = viewModel::onSaveDevice,
                enabled = !uiState.isSaving && uiState.deviceName.isNotBlank()
            )

            TextButton(
                onClick = viewModel::onAddManualDevice,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add without BLE tag (manual location only)")
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
