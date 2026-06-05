package com.dementia.hometracker.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalHighContrast = staticCompositionLocalOf { false }

private val NormalColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = OnPrimary,
    secondary = PrimaryGreenLight,
    background = SurfaceLight,
    surface = CardBackground,
    onBackground = OnSurface,
    onSurface = OnSurface,
    error = AlertRed
)

private val HighContrastColorScheme = darkColorScheme(
    primary = HCPrimary,
    onPrimary = HCOnPrimary,
    secondary = HCPrimary,
    background = HCBackground,
    surface = HCSurface,
    onBackground = HCOnBackground,
    onSurface = HCOnSurface,
    error = HCAlert
)

@Composable
fun HomeTrackerTheme(
    highContrast: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (highContrast) HighContrastColorScheme else NormalColorScheme

    CompositionLocalProvider(LocalHighContrast provides highContrast) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
