package com.digbasi9.mezloz.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ClucklaneColorScheme = lightColorScheme(
    primary = AccentTerracotta,
    onPrimary = BackgroundBase,
    primaryContainer = AccentTerracottaLight,
    onPrimaryContainer = TextPrimary,
    secondary = AccentSage,
    onSecondary = BackgroundBase,
    secondaryContainer = AccentSageLight,
    onSecondaryContainer = TextPrimary,
    tertiary = StampGold,
    onTertiary = TextPrimary,
    background = BackgroundBase,
    onBackground = TextPrimary,
    surface = BackgroundSand,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceOat,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceWheat,
    outlineVariant = SurfaceOat,
    error = WarningClay,
    onError = BackgroundBase
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ClucklaneColorScheme,
        typography = AppTypography,
        content = content
    )
}
