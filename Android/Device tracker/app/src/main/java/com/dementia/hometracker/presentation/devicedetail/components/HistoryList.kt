package com.dementia.hometracker.presentation.devicedetail.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dementia.hometracker.domain.model.LocationEvent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryList(events: List<LocationEvent>, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        events.take(20).forEach { event ->
            HistoryRow(event)
            HorizontalDivider()
        }
    }
}

@Composable
private fun HistoryRow(event: LocationEvent) {
    val dateFormat = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
    val dateLabel = dateFormat.format(Date(event.timestampMillis))
    val locationLabel = event.roomName ?: "Unknown location"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = dateLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.width(120.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = locationLabel,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
