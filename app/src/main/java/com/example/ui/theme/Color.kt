package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Seamless dark tone matching official splash artwork (#090A0C)
val CaliSplashDeepBlack = Color(0xFF090A0C)

@Immutable
data class CaliColors(
    val isDark: Boolean,
    val black: Color,
    val surfaceDark: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val border: Color,
    val themeRed: Color,
    val brightRed: Color,
    val themeOrange: Color,
    val textAccentRed: Color,
    val textAccentOrange: Color,
    val neonLime: Color,
    val electricCyan: Color,
    val amber: Color,
    val crimson: Color,
    val purple: Color,
    val coachAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color
)

val DarkCaliColors = CaliColors(
    isDark = true,
    black = Color(0xFF14161B),
    surfaceDark = Color(0xFF1A1D23),
    surfaceCard = Color(0xFF22252A),
    surfaceElevated = Color(0xFF2D323B),
    border = Color(0xFF3F4654),
    themeRed = Color(0xFFFF0505),
    brightRed = Color(0xFFFF3B3B),
    themeOrange = Color(0xFFFF7A00),
    textAccentRed = Color(0xFFFF5252),
    textAccentOrange = Color(0xFFFF851B),
    neonLime = Color(0xFFFF5252),
    electricCyan = Color(0xFFFF7A00),
    amber = Color(0xFFFF7A00),
    crimson = Color(0xFFFF0505),
    purple = Color(0xFFE11D48),
    coachAccent = Color(0xFFFF5252),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFF1F5F9),
    textMuted = Color(0xFFCBD5E1)
)

// High-contrast daylight palette tuned for outdoor visibility under direct sunlight
val LightCaliColors = CaliColors(
    isDark = false,
    black = Color(0xFFE5E7EB),
    surfaceDark = Color(0xFFF4F5F7),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFE5E7EB),
    border = Color(0xFFD1D5DB),
    themeRed = Color(0xFFFF0505),
    brightRed = Color(0xFFFF3B3B),
    themeOrange = Color(0xFFD95300),
    textAccentRed = Color(0xFFD90404),
    textAccentOrange = Color(0xFFD95300),
    neonLime = Color(0xFFFF0505),
    electricCyan = Color(0xFFD95300),
    amber = Color(0xFFD95300),
    crimson = Color(0xFFFF0505),
    purple = Color(0xFFBE123C),
    coachAccent = Color(0xFFD90404),
    textPrimary = Color(0xFF111827),
    textSecondary = Color(0xFF1F2937),
    textMuted = Color(0xFF4B5563)
)

val LocalCaliColors = staticCompositionLocalOf { DarkCaliColors }

val CaliBlack: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.black

val CaliSurfaceDark: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.surfaceDark

val CaliSurfaceCard: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.surfaceCard

val CaliSurfaceElevated: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.surfaceElevated

val CaliBorder: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.border

val CaliThemeRed: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.themeRed

val CaliBrightRed: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.brightRed

val CaliThemeOrange: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.themeOrange

val CaliTextAccentRed: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.textAccentRed

val CaliTextAccentOrange: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.textAccentOrange

val CaliNeonLime: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.neonLime

val CaliElectricCyan: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.electricCyan

val CaliAmber: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.amber

val CaliCrimson: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.crimson

val CaliPurple: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.purple

val CaliCoachAccent: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.coachAccent

val CaliTextPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.textPrimary

val CaliTextSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.textSecondary

val CaliTextMuted: Color
    @Composable @ReadOnlyComposable get() = LocalCaliColors.current.textMuted
