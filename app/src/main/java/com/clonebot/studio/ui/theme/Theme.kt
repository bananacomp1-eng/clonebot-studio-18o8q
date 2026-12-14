package com.clonebot.studio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkCyberColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = DeepSlate,
    primaryContainer = CardSlate,
    onPrimaryContainer = NeonCyan,
    secondary = ElectricViolet,
    onSecondary = TextPrimary,
    secondaryContainer = SurfaceSlate,
    onSecondaryContainer = ElectricViolet,
    background = DeepSlate,
    onBackground = TextPrimary,
    surface = SurfaceSlate,
    onSurface = TextPrimary,
    surfaceVariant = CardSlate,
    onSurfaceVariant = TextSecondary,
    error = CrimsonStop,
    onError = TextPrimary,
    outline = BorderColor
)

@Composable
fun CloneBotStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkCyberColorScheme,
        typography = Typography,
        content = content
    )
}
