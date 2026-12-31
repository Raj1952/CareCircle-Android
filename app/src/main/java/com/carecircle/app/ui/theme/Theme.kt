package com.carecircle.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Flat, zero-elevation CareCircle Material 3 color scheme
private val CareCircleLightColorScheme = lightColorScheme(
    primary = CcHearth,
    onPrimary = CcPaper,
    primaryContainer = CcLinen,
    onPrimaryContainer = CcInk,
    secondary = CcWaiting,
    onSecondary = CcInk,
    secondaryContainer = CcLinen,
    onSecondaryContainer = CcInk,
    tertiary = CcInk,
    onTertiary = CcPaper,
    background = CcPaper,
    onBackground = CcInk,
    surface = CcPaper,
    onSurface = CcInk,
    surfaceVariant = CcLinen,
    onSurfaceVariant = CcInk,
    surfaceTint = Color.Transparent,
    error = CcAlert,
    onError = CcPaper,
    errorContainer = CcLinen,
    onErrorContainer = CcAlert,
    outline = CcHairline,
    outlineVariant = CcHairline
)

@Composable
fun CareCircleTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CareCircleLightColorScheme,
        typography = CareCircleMaterialTypography,
        content = content
    )
}
