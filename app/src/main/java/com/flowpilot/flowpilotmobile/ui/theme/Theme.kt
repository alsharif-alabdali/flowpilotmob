package com.flowpilot.flowpilotmobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FlowPilotDarkColors = darkColorScheme(
    primary            = AccentCyan,
    onPrimary          = Color(0xFF001412),
    primaryContainer   = Color(0xFF00382F),
    onPrimaryContainer = AccentGlow,
    secondary          = AccentBlue,
    onSecondary        = Color(0xFF001833),
    background         = BackgroundDark,
    onBackground       = TextPrimary,
    surface            = SurfaceDark,
    onSurface          = TextPrimary,
    surfaceVariant     = SurfaceVariantDark,
    onSurfaceVariant   = TextSecondary,
    outline            = TextMuted,
    outlineVariant     = DividerDark,
    error              = NegativeRed,
    onError            = Color(0xFF2D0000)
)

private val FlowPilotLightColors = lightColorScheme(
    primary          = AccentCyanDim,
    onPrimary        = Color(0xFFFFFFFF),
    background       = BackgroundLight,
    onBackground     = OnBackgroundLight,
    surface          = SurfaceLight,
    onSurface        = OnBackgroundLight,
    surfaceVariant   = Color(0xFFE8EFF7),
    onSurfaceVariant = Color(0xFF475569),
    outline          = Color(0xFFCBD5E1)
)

@Composable
fun FlowPilotTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FlowPilotDarkColors else FlowPilotLightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}