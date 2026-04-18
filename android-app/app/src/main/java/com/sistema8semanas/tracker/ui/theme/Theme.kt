package com.sistema8semanas.tracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = BluePrimary,
    onPrimary = TextPrimary,
    primaryContainer = NavyCard,
    onPrimaryContainer = TextPrimary,
    secondary = BlueSecondary,
    onSecondary = TextPrimary,
    secondaryContainer = NavyLight,
    onSecondaryContainer = TextPrimary,
    tertiary = TealAccent,
    onTertiary = NavyDark,
    background = NavyDark,
    onBackground = TextPrimary,
    surface = NavyMedium,
    onSurface = TextPrimary,
    surfaceVariant = NavyCard,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder,
    outlineVariant = DividerColor,
    error = RedAccent,
    onError = TextPrimary
)

@Composable
fun Sistema8SemanasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = AppTypography,
        content = content
    )
}
