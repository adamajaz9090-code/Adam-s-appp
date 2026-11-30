package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

enum class ThemeMode(val label: String) {
    DARK("Obsidian Dark"),
    LIGHT("Crisp Light"),
    SYSTEM("Follow System")
}

private val FitProDarkScheme = darkColorScheme(
    primary = ElectricGreen,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepLimeContainer,
    onPrimaryContainer = ElectricGreen,
    secondary = NeonPulseGreen,
    onSecondary = ObsidianBlack,
    secondaryContainer = GraphiteElevated,
    onSecondaryContainer = PureWhite,
    tertiary = HydrationCyan,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CarbonSurface,
    onSurface = PureWhite,
    surfaceVariant = GraphiteElevated,
    onSurfaceVariant = MutedSlate,
    outline = SlateBorderDark,
    error = ErrorCrimson,
    onError = PureWhite
)

private val FitProLightScheme = lightColorScheme(
    primary = VoltEmerald,
    onPrimary = PureCardLight,
    primaryContainer = SoftMintContainer,
    onPrimaryContainer = VoltEmerald,
    secondary = VoltEmerald,
    onSecondary = PureCardLight,
    secondaryContainer = MistSurfaceLight,
    onSecondaryContainer = JetInk,
    tertiary = HydrationCyan,
    onTertiary = PureCardLight,
    background = AlabasterCanvas,
    onBackground = JetInk,
    surface = PureCardLight,
    onSurface = JetInk,
    surfaceVariant = MistSurfaceLight,
    onSurfaceVariant = CharcoalMuted,
    outline = HairlineBorderLight,
    error = ErrorCrimson,
    onError = PureCardLight
)

val FitProShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FitProTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDark) FitProDarkScheme else FitProLightScheme
    val extended = if (useDark) {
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
    } else {
        FitProExtendedColors(
            border = HairlineBorderLight,
            cardElevated = MistSurfaceLight,
            electricAccent = VoltEmerald,
            calorieCoral = CalorieCoral,
            hydrationCyan = HydrationCyan,
            recordGold = RecordGold,
            successGreen = VoltEmerald,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalFitProColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FitProTypography,
            shapes = FitProShapes,
            content = content
        )
    }
}
