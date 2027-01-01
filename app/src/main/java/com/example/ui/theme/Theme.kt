package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CalendarAccentColors(
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val festivalDot: Color,
    val fastingDot: Color,
    val monthBirthDot: Color,
    val cardSurface: Color,
    val hairlineBorder: Color,
    val subtleGoldBorder: Color,
    val sundayTint: Color,
    val bannerBackground: Color,
    val bannerText: Color,
    val bannerGold: Color
)

private val LightAccentColors = CalendarAccentColors(
    gold = AntiqueGold,
    goldContainer = GoldWashContainer,
    onGoldContainer = Color(0xFF5D4310),
    festivalDot = KumkumCrimson,
    fastingDot = AntiqueGold,
    monthBirthDot = DeepMaroon,
    cardSurface = IvoryCardSurface,
    hairlineBorder = AgedLinen,
    subtleGoldBorder = SubtleGoldBorder,
    sundayTint = KumkumCrimson,
    bannerBackground = BannerMaroon,
    bannerText = CreamBackground,
    bannerGold = LuminousGold
)

private val DarkAccentColors = CalendarAccentColors(
    gold = LuminousGold,
    goldContainer = DarkGoldContainer,
    onGoldContainer = LuminousGold,
    festivalDot = SoftRoseMaroon,
    fastingDot = LuminousGold,
    monthBirthDot = Color(0xFFE6C885),
    cardSurface = DarkCardSurface,
    hairlineBorder = SubtleBronzeBorder,
    subtleGoldBorder = Color(0xFF5A4524),
    sundayTint = SoftRoseMaroon,
    bannerBackground = Color(0xFF3E141C),
    bannerText = WarmIvoryText,
    bannerGold = LuminousGold
)

val LocalCalendarAccents = staticCompositionLocalOf { LightAccentColors }

private val LightColorScheme = lightColorScheme(
    primary = DeepMaroon,
    onPrimary = CreamBackground,
    primaryContainer = SoftMaroonContainer,
    onPrimaryContainer = DeepMaroon,
    secondary = AntiqueGold,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = GoldWashContainer,
    onSecondaryContainer = Color(0xFF523A0C),
    tertiary = KumkumCrimson,
    onTertiary = CreamBackground,
    background = CreamBackground,
    onBackground = DeepInk,
    surface = CreamBackground,
    onSurface = DeepInk,
    surfaceVariant = ParchmentSurface,
    onSurfaceVariant = WarmUmber,
    outline = SubtleGoldBorder,
    outlineVariant = AgedLinen,
    surfaceContainerLowest = IvoryCardSurface,
    surfaceContainerLow = CreamBackground,
    surfaceContainer = ParchmentSurface,
    surfaceContainerHigh = Color(0xFFEDE4D5),
    surfaceContainerHighest = Color(0xFFE6DAC8)
)

private val DarkColorScheme = darkColorScheme(
    primary = LuminousGold,
    onPrimary = Color(0xFF2B1C04),
    primaryContainer = DarkGoldContainer,
    onPrimaryContainer = LuminousGold,
    secondary = SoftRoseMaroon,
    onSecondary = Color(0xFF310A11),
    secondaryContainer = DarkMaroonContainer,
    onSecondaryContainer = Color(0xFFFFD9DF),
    tertiary = SoftRoseMaroon,
    onTertiary = Color(0xFF310A11),
    background = NightBackground,
    onBackground = WarmIvoryText,
    surface = NightBackground,
    onSurface = WarmIvoryText,
    surfaceVariant = DarkWalnutSurface,
    onSurfaceVariant = MutedSandText,
    outline = Color(0xFF5A4524),
    outlineVariant = SubtleBronzeBorder,
    surfaceContainerLowest = Color(0xFF140F0D),
    surfaceContainerLow = NightBackground,
    surfaceContainer = DarkWalnutSurface,
    surfaceContainerHigh = DarkCardSurface,
    surfaceContainerHighest = Color(0xFF362B25)
)

private val TamilCalendarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TamilCalendarTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val accents = if (darkTheme) DarkAccentColors else LightAccentColors

    CompositionLocalProvider(LocalCalendarAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TamilTypography,
            shapes = TamilCalendarShapes,
            content = content
        )
    }
}
