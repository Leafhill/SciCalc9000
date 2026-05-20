package com.example.scicalc.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Three-way toggle: explicit Light / Dark, or follow the system setting. */
enum class ThemeMode { LIGHT, DARK, SYSTEM }

/**
 * Semantic colors that the calculator UI needs but Material 3 doesn't
 * directly expose (e.g. result/error tints, the muted gutter text colour).
 *
 * These vary per theme and are propagated via a CompositionLocal so leaf
 * composables don't have to know whether they are running in light or dark.
 */
data class SciCalcExtraColors(
    val ok: Color,
    val error: Color,
    val muted: Color,
    val keypadKey: Color,
    val keypadKeyEmphasis: Color,
    val keypadKeyAccent: Color,
    val keypadKeyAccentText: Color,
    val divider: Color,
    val editorBackground: Color,
    val editorOnBackground: Color,
)

val LocalExtraColors = staticCompositionLocalOf {
    // Lazy default; the real value is supplied by SciCalcTheme.
    SciCalcExtraColors(
        ok = OkGreenLight,
        error = ErrorRedLight,
        muted = MutedLight,
        keypadKey = Color(0xFFEEF1F4),
        keypadKeyEmphasis = Color(0xFFE2E6EB),
        keypadKeyAccent = AccentBlue,
        keypadKeyAccentText = Color.White,
        divider = Color(0xFFE2E6EB),
        editorBackground = Color.White,
        editorOnBackground = Color(0xFF111418),
    )
}

private val LightScheme = lightColorScheme(
    primary = AccentBlue,
    onPrimary = Color.White,
    background = Color.White,
    onBackground = Color(0xFF111418),
    surface = Color.White,
    onSurface = Color(0xFF111418),
    surfaceVariant = Color(0xFFF1F3F6),
    onSurfaceVariant = Color(0xFF374151),
    error = ErrorRedLight,
    onError = Color.White,
)

private val LightExtras = SciCalcExtraColors(
    ok = OkGreenLight,
    error = ErrorRedLight,
    muted = MutedLight,
    keypadKey = Color(0xFFEEF1F4),
    keypadKeyEmphasis = Color(0xFFE2E6EB),
    keypadKeyAccent = AccentBlue,
    keypadKeyAccentText = Color.White,
    divider = Color(0xFFE2E6EB),
    editorBackground = Color.White,
    editorOnBackground = Color(0xFF111418),
)

private val DarkScheme = darkColorScheme(
    primary = AccentBlueDark,
    onPrimary = Color(0xFF0C0F12),
    background = Color(0xFF0C0F12),
    onBackground = Color(0xFFE6E8EC),
    surface = Color(0xFF161A20),
    onSurface = Color(0xFFE6E8EC),
    surfaceVariant = Color(0xFF1E232B),
    onSurfaceVariant = Color(0xFFB8C0CC),
    error = ErrorRedDark,
    onError = Color(0xFF0C0F12),
)

private val DarkExtras = SciCalcExtraColors(
    ok = OkGreenDark,
    error = ErrorRedDark,
    muted = MutedDark,
    keypadKey = Color(0xFF1E232B),
    keypadKeyEmphasis = Color(0xFF2A313C),
    keypadKeyAccent = Color(0xFF2B6CB0),
    keypadKeyAccentText = Color.White,
    divider = Color(0xFF2A313C),
    editorBackground = Color(0xFF161A20),
    editorOnBackground = Color(0xFFE6E8EC),
)

@Composable
fun SciCalcTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) DarkScheme else LightScheme
    val extras = if (useDark) DarkExtras else LightExtras

    CompositionLocalProvider(LocalExtraColors provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SciCalcTypography,
            content = content,
        )
    }
}

/** Shorthand for `LocalExtraColors.current`. */
val MaterialThemeExtras: SciCalcExtraColors
    @Composable get() = LocalExtraColors.current
