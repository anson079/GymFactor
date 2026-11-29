package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalGymThemeState = staticCompositionLocalOf { GymThemeState() }

private fun getDarkColorScheme(accentTheme: AppColorTheme): ColorScheme = darkColorScheme(
    primary = accentTheme.primaryColor,
    onPrimary = Color.Black,
    primaryContainer = accentTheme.containerColor,
    onPrimaryContainer = accentTheme.primaryColor,
    secondary = BrightCyanAccent,
    onSecondary = Color.Black,
    secondaryContainer = BrightCyanContainer,
    onSecondaryContainer = BrightCyanAccent,
    background = DarkAthleticBackground,
    onBackground = DarkTextPrimary,
    surface = DarkAthleticCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkAthleticCardSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    error = DangerRed,
    onError = Color.White,
    outline = DarkGlassBorder,
    outlineVariant = DarkGlassBorderSubtle
)

private fun getLightColorScheme(accentTheme: AppColorTheme): ColorScheme = lightColorScheme(
    primary = accentTheme.primaryColor,
    onPrimary = Color.Black,
    primaryContainer = accentTheme.containerColor,
    onPrimaryContainer = Color.Black,
    secondary = BrightCyanAccent,
    onSecondary = Color.White,
    secondaryContainer = BrightCyanContainer,
    onSecondaryContainer = Color.Black,
    background = LightAthleticBackground,
    onBackground = LightTextPrimary,
    surface = LightAthleticCardSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightAthleticCardSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    error = DangerRed,
    onError = Color.White,
    outline = LightGlassBorder,
    outlineVariant = LightGlassBorderSubtle
)

@Composable
fun AppTheme(
    gymThemeState: GymThemeState = LocalGymThemeState.current,
    content: @Composable () -> Unit
) {
    val colorScheme = if (gymThemeState.isDarkMode) {
        getDarkColorScheme(gymThemeState.activeTheme)
    } else {
        getLightColorScheme(gymThemeState.activeTheme)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !gymThemeState.isDarkMode
                insetsController.isAppearanceLightNavigationBars = !gymThemeState.isDarkMode
            }
        }
    }

    CompositionLocalProvider(LocalGymThemeState provides gymThemeState) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
