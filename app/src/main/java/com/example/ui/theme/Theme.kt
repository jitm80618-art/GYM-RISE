package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class GymAccentColors(
    val cyan: Color,
    val purple: Color,
    val blue: Color,
    val emerald: Color,
    val streak: Color,
    val gold: Color,
    val danger: Color,
    val cardBorder: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val isDark: Boolean
)

private val DarkGymAccents = GymAccentColors(
    cyan = NeonCyan,
    purple = NeonPurple,
    blue = ElectricBlue,
    emerald = EmeraldXp,
    streak = EmberStreak,
    gold = GoldLegend,
    danger = CrimsonAlert,
    cardBorder = SurfaceBorder,
    cardSurface = SurfaceNavy,
    cardElevated = SurfaceElevated,
    bgTop = DeepNavy,
    bgBottom = ObsidianBlack,
    isDark = true
)

private val LightGymAccents = GymAccentColors(
    cyan = DeepCyanAccent,
    purple = DeepPurpleAccent,
    blue = ElectricBlue,
    emerald = Color(0xFF059669),
    streak = Color(0xFFEA580C),
    gold = Color(0xFFB45309),
    danger = Color(0xFFE11D48),
    cardBorder = LightBorder,
    cardSurface = LightSurface,
    cardElevated = LightSurfaceAlt,
    bgTop = LightCanvas,
    bgBottom = Color(0xFFE9EFFA),
    isDark = false
)

val LocalGymColors = staticCompositionLocalOf { DarkGymAccents }

private val GymDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = ObsidianBlack,
    primaryContainer = Color(0xFF073447),
    onPrimaryContainer = NeonCyan,
    secondary = NeonPurple,
    onSecondary = IceWhite,
    secondaryContainer = Color(0xFF2D154E),
    onSecondaryContainer = Color(0xFFE9D5FF),
    tertiary = ElectricBlue,
    onTertiary = IceWhite,
    background = ObsidianBlack,
    onBackground = IceWhite,
    surface = DeepNavy,
    onSurface = IceWhite,
    surfaceVariant = SurfaceNavy,
    onSurfaceVariant = CoolSlate,
    outline = SurfaceBorder,
    outlineVariant = Color(0xFF1A2544),
    error = CrimsonAlert,
    onError = ObsidianBlack
)

private val GymLightColorScheme = lightColorScheme(
    primary = DeepCyanAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = DeepPurpleAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E8FF),
    onSecondaryContainer = Color(0xFF581C87),
    tertiary = ElectricBlue,
    onTertiary = Color.White,
    background = LightCanvas,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceAlt,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFE11D48),
    onError = Color.White
)

private val GymShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GymRiseTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GymDarkColorScheme else GymLightColorScheme
    val accents = if (darkTheme) DarkGymAccents else LightGymAccents
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = Color.Transparent.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = Color.Transparent.toArgb()
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalGymColors provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GymRiseTypography,
            shapes = GymShapes,
            content = content
        )
    }
}
