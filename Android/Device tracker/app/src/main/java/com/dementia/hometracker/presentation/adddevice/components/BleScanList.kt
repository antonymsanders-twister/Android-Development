package com.dementia.hometracker.presentation.adddevice.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dementia.hometracker.data.ble.BleScanResult

@Composable
fun BleScanList(
    results: List<BleScanResult>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(results, key = { it.macAddress }) { result ->
            BleScanResultRow(result = result, onSelect = { onSelect(result.macAddress) })
        }
    }
}

@Composable
private fun BleScanResultRow(result: BleScanResult, onSelect: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Column {
                Text(
                    text = result.deviceName ?: "Unknown device",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "${result.macAddress}  •  ${result.rssi} dBm",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Button(onClick = onSelect) {
                Text("Select")
            }
        }
    }
}
