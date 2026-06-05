package com.dementia.hometracker.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dementia.hometracker.domain.model.DeviceStatus
import com.dementia.hometracker.presentation.theme.AlertRed
import com.dementia.hometracker.presentation.theme.PrimaryGreen
import com.dementia.hometracker.presentation.theme.StatusUnknown
import com.dementia.hometracker.presentation.theme.WarningAmber

@Composable
fun StatusBadge(status: DeviceStatus, modifier: Modifier = Modifier) {
    val (color, label) = when (status) {
        DeviceStatus.HOME_NEARBY -> PrimaryGreen to "Nearby"
        DeviceStatus.HOME_FAR    -> WarningAmber to "Far"
        DeviceStatus.AWAY        -> WarningAmber to "Away"
        DeviceStatus.MISSING     -> AlertRed to "Missing"
        DeviceStatus.UNKNOWN     -> StatusUnknown to "Unknown"
    }

    Box(
        modifier = modifier
            .background(color = color, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp
        )
    }
}
