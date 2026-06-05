package com.dementia.hometracker.presentation.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.dementia.hometracker.domain.model.Room

@Composable
fun RoomFilter(
    rooms: List<Room>,
    selectedRoomId: Long?,
    onRoomSelected: (Long?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedRoomId == null,
                onClick = { onRoomSelected(null) },
                label = { Text("All") }
            )
        }
        items(rooms) { room ->
            FilterChip(
                selected = selectedRoomId == room.id,
                onClick = { onRoomSelected(room.id) },
                label = { Text(room.name) }
            )
        }
    }
}
