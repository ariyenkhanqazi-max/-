package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = AmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = PaidGreenLight,
    onTertiary = Color.White,
    tertiaryContainer = PaidGreenContainerLight,
    onTertiaryContainer = OnPaidGreenContainerLight,
    error = DueRedLight,
    onError = Color.White,
    errorContainer = DueRedContainerLight,
    onErrorContainer = OnDueRedContainerLight,
    background = CreamBackground,
    onBackground = SlateInk,
    surface = CardWhite,
    onSurface = SlateInk,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = SlateInkMuted,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = Color(0xFFFAF8F3),
    surfaceContainer = Color(0xFFF3EFE8),
    surfaceContainerHigh = Color(0xFFECE7DD),
    surfaceContainerHighest = Color(0xFFE5DFD4),
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDarkTheme,
    onPrimary = OnTealPrimaryDarkTheme,
    primaryContainer = TealContainerDarkTheme,
    onPrimaryContainer = OnTealContainerDarkTheme,
    secondary = AmberSecondaryDarkTheme,
    onSecondary = Color(0xFF3E2400),
    secondaryContainer = AmberContainerDarkTheme,
    onSecondaryContainer = OnAmberContainerDarkTheme,
    tertiary = PaidGreenDark,
    onTertiary = Color(0xFF00391B),
    tertiaryContainer = PaidGreenContainerDark,
    onTertiaryContainer = OnPaidGreenContainerDark,
    error = DueRedDark,
    onError = Color(0xFF56130E),
    errorContainer = DueRedContainerDark,
    onErrorContainer = OnDueRedContainerDark,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkInkMuted,
    surfaceContainerLowest = Color(0xFF0B100F),
    surfaceContainerLow = Color(0xFF141C1A),
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = Color(0xFF25332F),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BakiKhataTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val ledgerColors = if (isDark) DarkLedgerColors else LightLedgerColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalLedgerColors provides ledgerColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

object LedgerTheme {
    val colors: LedgerColors
        @Composable
        get() = LocalLedgerColors.current
}
