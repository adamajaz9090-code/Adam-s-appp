package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Dark Theme Palette — Obsidian & Electric Green
val ObsidianBlack = Color(0xFF090A0D)
val CarbonSurface = Color(0xFF14161B)
val GraphiteElevated = Color(0xFF1D2028)
val SlateBorderDark = Color(0xFF2A2E39)
val PureWhite = Color(0xFFFFFFFF)
val MutedSlate = Color(0xFF9CA3AF)
val ElectricGreen = Color(0xFFC6FF00)
val NeonPulseGreen = Color(0xFF39FF14)
val DeepLimeContainer = Color(0xFF212B08)

// Light Theme Palette — Alabaster & Volt Emerald
val AlabasterCanvas = Color(0xFFF6F7F9)
val PureCardLight = Color(0xFFFFFFFF)
val MistSurfaceLight = Color(0xFFECEFF4)
val HairlineBorderLight = Color(0xFFE2E8F0)
val JetInk = Color(0xFF0B0D12)
val CharcoalMuted = Color(0xFF4B5563)
val VoltEmerald = Color(0xFF00A843)
val SoftMintContainer = Color(0xFFD9F9E5)

// Shared Telemetry & Semantic Accents
val CalorieCoral = Color(0xFFFF6B4A)
val HydrationCyan = Color(0xFF38BDF8)
val RecordGold = Color(0xFFFBBF24)
val ErrorCrimson = Color(0xFFEF4444)

@Immutable
data class FitProExtendedColors(
    val border: Color,
    val cardElevated: Color,
    val electricAccent: Color,
    val calorieCoral: Color,
    val hydrationCyan: Color,
    val recordGold: Color,
    val successGreen: Color,
    val isDark: Boolean
)

val LocalFitProColors = staticCompositionLocalOf {
    FitProExtendedColors(
        border = SlateBorderDark,
        cardElevated = GraphiteElevated,
        electricAccent = ElectricGreen,
        calorieCoral = CalorieCoral,
        hydrationCyan = HydrationCyan,
        recordGold = RecordGold,
        successGreen = NeonPulseGreen,
        isDark = true
    )
}
