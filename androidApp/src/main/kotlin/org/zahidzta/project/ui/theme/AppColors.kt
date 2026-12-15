package org.zahidzta.project.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

internal data class ColorPalette(
    val background: Color,
    val cardBackground: Color,
    val cardBackgroundAlt: Color,
    val accent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val danger: Color
)

private val DarkPalette = ColorPalette(
    background = Color(0xFF0B0B0F),
    cardBackground = Color(0xFF1C1C22),
    cardBackgroundAlt = Color(0xFF232330),
    accent = Color(0xFF2F6FEE),
    textPrimary = Color(0xFFF2F2F5),
    textSecondary = Color(0xFF9A9AA5),
    danger = Color(0xFFE56B6B)
)

private val LightPalette = ColorPalette(
    background = Color(0xFFFFFFFF),
    cardBackground = Color(0xFFF5F5F7),
    cardBackgroundAlt = Color(0xFFE8E8ED),
    accent = Color(0xFF2F6FEE),
    textPrimary = Color(0xFF1A1A1A),
    textSecondary = Color(0xFF6B6B75),
    danger = Color(0xFFE56B6B)
)

object AppColors {
    private var appliedIsDark: Boolean? = null

    var Background by mutableStateOf(DarkPalette.background)
        private set
    var CardBackground by mutableStateOf(DarkPalette.cardBackground)
        private set
    var CardBackgroundAlt by mutableStateOf(DarkPalette.cardBackgroundAlt)
        private set
    var Accent by mutableStateOf(DarkPalette.accent)
        private set
    var TextPrimary by mutableStateOf(DarkPalette.textPrimary)
        private set
    var TextSecondary by mutableStateOf(DarkPalette.textSecondary)
        private set
    var Danger by mutableStateOf(DarkPalette.danger)
        private set

    val Border: Color get() = TextPrimary.copy(alpha = 0.24f)
    val BorderStrong: Color get() = TextPrimary.copy(alpha = 0.55f)
    val Divider: Color get() = TextSecondary.copy(alpha = 0.28f)
    val AccentSurface: Color get() = Accent.copy(alpha = 0.18f)
    val SubtleBorder: Color get() = TextSecondary.copy(alpha = 0.18f)
    val OnAccent: Color = Color.White

    internal fun paletteFor(isDark: Boolean): ColorPalette =
        if (isDark) DarkPalette else LightPalette

    fun applyTheme(isDark: Boolean) {
        if (appliedIsDark == isDark) return
        appliedIsDark = isDark
        val palette = paletteFor(isDark)
        Background = palette.background
        CardBackground = palette.cardBackground
        CardBackgroundAlt = palette.cardBackgroundAlt
        Accent = palette.accent
        TextPrimary = palette.textPrimary
        TextSecondary = palette.textSecondary
        Danger = palette.danger
    }
}
