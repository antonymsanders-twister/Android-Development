package com.dementia.hometracker.presentation.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

val deviceIconTypes = listOf("keys", "wallet", "remote", "phone", "watch")

fun iconTypeToVector(iconType: String): ImageVector = when (iconType) {
    "wallet" -> Icons.Filled.CreditCard
    "remote" -> Icons.Filled.Tv
    "phone"  -> Icons.Filled.Phone
    "watch"  -> Icons.Filled.Watch
    else     -> Icons.Filled.Key
}

@Composable
fun DeviceIcon(iconType: String, contentDescription: String?, modifier: Modifier = Modifier) {
    Icon(
        imageVector = iconTypeToVector(iconType),
        contentDescription = contentDescription,
        modifier = modifier
    )
}
