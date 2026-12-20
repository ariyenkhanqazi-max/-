package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Ledger Palette — warm cream paper, deep emerald teal, brick due red, fresh paid green
val CreamBackground = Color(0xFFF7F4EE)
val CardWhite = Color(0xFFFFFFFF)
val WarmSurfaceVariant = Color(0xFFEDE8DE)
val WarmOutline = Color(0xFFD9D2C5)
val WarmOutlineVariant = Color(0xFFE7E2D8)

val TealPrimary = Color(0xFF0F6B5B)
val TealPrimaryDarker = Color(0xFF085447)
val TealContainer = Color(0xFFD4EFE9)
val OnTealContainer = Color(0xFF05382F)

val AmberSecondary = Color(0xFFB4690E)
val AmberContainer = Color(0xFFFBEAD0)
val OnAmberContainer = Color(0xFF472500)

val SlateInk = Color(0xFF1A1F1D)
val SlateInkMuted = Color(0xFF5A635F)

// Semantic Ledger Tones (Light)
val DueRedLight = Color(0xFFC63A2E)
val DueRedContainerLight = Color(0xFFFCE6E4)
val OnDueRedContainerLight = Color(0xFF5F140E)

val PaidGreenLight = Color(0xFF157F3D)
val PaidGreenContainerLight = Color(0xFFDCF6E6)
val OnPaidGreenContainerLight = Color(0xFF063D1B)

val CashGoldLight = Color(0xFFB06808)
val CashGoldContainerLight = Color(0xFFFEF0D4)
val OnCashGoldContainerLight = Color(0xFF4D2B00)

// Dark Ledger Palette — comfortable deep charcoal-teal
val DarkBackground = Color(0xFF0F1413)
val DarkSurface = Color(0xFF17201E)
val DarkSurfaceHigh = Color(0xFF1E2926)
val DarkOutline = Color(0xFF2E3D39)
val DarkOutlineVariant = Color(0xFF24302D)

val TealPrimaryDarkTheme = Color(0xFF4AC6B0)
val OnTealPrimaryDarkTheme = Color(0xFF00382F)
val TealContainerDarkTheme = Color(0xFF10493E)
val OnTealContainerDarkTheme = Color(0xFFC1F2E8)

val AmberSecondaryDarkTheme = Color(0xFFF2B657)
val AmberContainerDarkTheme = Color(0xFF4D3208)
val OnAmberContainerDarkTheme = Color(0xFFFFDFB0)

val DarkInk = Color(0xFFECF2F0)
val DarkInkMuted = Color(0xFF9FB0AB)

// Semantic Ledger Tones (Dark)
val DueRedDark = Color(0xFFFF867A)
val DueRedContainerDark = Color(0xFF461916)
val OnDueRedContainerDark = Color(0xFFFFD6D2)

val PaidGreenDark = Color(0xFF5BD788)
val PaidGreenContainerDark = Color(0xFF0E3B20)
val OnPaidGreenContainerDark = Color(0xFFC7F7D8)

val CashGoldDark = Color(0xFFF5BC5F)
val CashGoldContainerDark = Color(0xFF432C06)
val OnCashGoldContainerDark = Color(0xFFFFE1AD)

@Immutable
data class LedgerColors(
    val due: Color,
    val dueContainer: Color,
    val onDueContainer: Color,
    val paid: Color,
    val paidContainer: Color,
    val onPaidContainer: Color,
    val cash: Color,
    val cashContainer: Color,
    val onCashContainer: Color,
    val cardBorder: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val whatsapp: Color
)

val LightLedgerColors = LedgerColors(
    due = DueRedLight,
    dueContainer = DueRedContainerLight,
    onDueContainer = OnDueRedContainerLight,
    paid = PaidGreenLight,
    paidContainer = PaidGreenContainerLight,
    onPaidContainer = OnPaidGreenContainerLight,
    cash = CashGoldLight,
    cashContainer = CashGoldContainerLight,
    onCashContainer = OnCashGoldContainerLight,
    cardBorder = WarmOutlineVariant,
    heroGradientStart = Color(0xFF0B5C4E),
    heroGradientEnd = Color(0xFF147E6A),
    onHero = Color(0xFFFFFFFF),
    onHeroMuted = Color(0xFFD5EFE9),
    whatsapp = Color(0xFF1B8A49)
)

val DarkLedgerColors = LedgerColors(
    due = DueRedDark,
    dueContainer = DueRedContainerDark,
    onDueContainer = OnDueRedContainerDark,
    paid = PaidGreenDark,
    paidContainer = PaidGreenContainerDark,
    onPaidContainer = OnPaidGreenContainerDark,
    cash = CashGoldDark,
    cashContainer = CashGoldContainerDark,
    onCashContainer = OnCashGoldContainerDark,
    cardBorder = DarkOutlineVariant,
    heroGradientStart = Color(0xFF0C3B32),
    heroGradientEnd = Color(0xFF14564A),
    onHero = Color(0xFFF2FAF8),
    onHeroMuted = Color(0xFFB4DFD6),
    whatsapp = Color(0xFF42C477)
)

val LocalLedgerColors = staticCompositionLocalOf { LightLedgerColors }
