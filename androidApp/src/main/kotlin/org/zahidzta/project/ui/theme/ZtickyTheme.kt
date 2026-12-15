package org.zahidzta.project.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color

@Composable
fun ZtickyTheme(
    themeMode: ThemeMode,
    onDarkThemeChanged: ((Boolean) -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val systemIsDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemIsDark
    }

    AppColors.applyTheme(isDark)

    LaunchedEffect(isDark) {
        onDarkThemeChanged?.invoke(isDark)
    }

    val palette = AppColors.paletteFor(isDark)
    val outline = palette.textPrimary.copy(alpha = 0.24f)
    val outlineVariant = palette.textSecondary.copy(alpha = 0.28f)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            primaryContainer = palette.cardBackgroundAlt,
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.textSecondary,
            onSecondary = palette.background,
            secondaryContainer = palette.cardBackgroundAlt,
            onSecondaryContainer = palette.textPrimary,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.background,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardBackground,
            onSurfaceVariant = palette.textSecondary,
            surfaceContainer = palette.cardBackground,
            surfaceContainerLow = palette.background,
            surfaceContainerHigh = palette.cardBackgroundAlt,
            surfaceContainerHighest = palette.cardBackgroundAlt,
            surfaceContainerLowest = palette.background,
            outline = outline,
            outlineVariant = outlineVariant,
            error = palette.danger,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            primaryContainer = palette.cardBackgroundAlt,
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.textSecondary,
            onSecondary = palette.background,
            secondaryContainer = palette.cardBackgroundAlt,
            onSecondaryContainer = palette.textPrimary,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.background,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardBackground,
            onSurfaceVariant = palette.textSecondary,
            surfaceContainer = palette.cardBackground,
            surfaceContainerLow = palette.background,
            surfaceContainerHigh = palette.cardBackgroundAlt,
            surfaceContainerHighest = palette.cardBackgroundAlt,
            surfaceContainerLowest = palette.background,
            outline = outline,
            outlineVariant = outlineVariant,
            error = palette.danger,
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZtickyTypography,
        shapes = ZtickyShapes,
        content = content
    )
}
