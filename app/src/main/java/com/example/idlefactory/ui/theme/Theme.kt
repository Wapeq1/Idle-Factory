package com.example.idlefactory.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CyberColors = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Abyss,
    secondary = NeonMagenta,
    onSecondary = Abyss,
    tertiary = NeonGold,
    onTertiary = Abyss,
    background = Abyss,
    onBackground = TextMain,
    surface = Panel,
    onSurface = TextMain,
    surfaceVariant = PanelLight,
    onSurfaceVariant = TextDim,
    surfaceContainerHigh = PanelLight,
    primaryContainer = Color(0xFF00424A),
    onPrimaryContainer = TextMain,
    outline = TextDim,
    outlineVariant = Color(0xFF2A3654),
    error = NeonRed
)

@Composable
fun IdleFactoryTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CyberColors, typography = Typography, content = content)
}
