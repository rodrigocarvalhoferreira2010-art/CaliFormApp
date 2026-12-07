package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = DarkCaliColors.themeRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF450A0A),
    onPrimaryContainer = DarkCaliColors.themeOrange,
    secondary = DarkCaliColors.themeOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF431407),
    onSecondaryContainer = Color(0xFFFFD8D8),
    tertiary = DarkCaliColors.themeOrange,
    background = DarkCaliColors.black,
    onBackground = DarkCaliColors.textPrimary,
    surface = DarkCaliColors.surfaceDark,
    onSurface = DarkCaliColors.textPrimary,
    surfaceVariant = DarkCaliColors.surfaceCard,
    onSurfaceVariant = DarkCaliColors.textSecondary,
    outline = DarkCaliColors.border
)

private val LightColorScheme = lightColorScheme(
    primary = LightCaliColors.themeRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEE2E2),
    onPrimaryContainer = Color(0xFF7F1D1D),
    secondary = LightCaliColors.themeOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEDD5),
    onSecondaryContainer = Color(0xFF7C2D12),
    tertiary = LightCaliColors.themeOrange,
    background = LightCaliColors.surfaceDark,
    onBackground = LightCaliColors.textPrimary,
    surface = LightCaliColors.surfaceCard,
    onSurface = LightCaliColors.textPrimary,
    surfaceVariant = LightCaliColors.surfaceElevated,
    onSurfaceVariant = LightCaliColors.textSecondary,
    outline = LightCaliColors.border
)

@Composable
fun CaliFormTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val caliColors = if (darkTheme) DarkCaliColors else LightCaliColors

    CompositionLocalProvider(LocalCaliColors provides caliColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    CaliFormTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}
