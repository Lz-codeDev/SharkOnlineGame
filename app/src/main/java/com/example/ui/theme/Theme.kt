package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SharkColorScheme = darkColorScheme(
    primary = SharkCyan,
    onPrimary = AbyssVoid,
    primaryContainer = OceanSurface,
    onPrimaryContainer = TextPrimary,
    secondary = SharkGold,
    onSecondary = AbyssVoid,
    secondaryContainer = SharkGoldDark,
    onSecondaryContainer = TextPrimary,
    tertiary = SharkEmerald,
    onTertiary = AbyssVoid,
    background = AbyssVoid,
    onBackground = TextPrimary,
    surface = DeepOcean,
    onSurface = TextPrimary,
    surfaceVariant = OceanSurface,
    onSurfaceVariant = TextSecondary,
    error = SharkRuby,
    onError = TextPrimary,
    outline = GlassPanelBorder
)

@Composable
fun SharkOnlineTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SharkColorScheme,
        typography = SharkTypography,
        content = content
    )
}
