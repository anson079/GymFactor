package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

class GymThemeState(
    initialTheme: AppColorTheme = AppColorTheme.ATHLETIC_LIME,
    initialDarkMode: Boolean = true
) {
    var activeTheme by mutableStateOf(initialTheme)
    var isDarkMode by mutableStateOf(initialDarkMode)
}

val LocalGymThemeState = compositionLocalOf { GymThemeState() }

private fun getDarkColorScheme(accentTheme: AppColorTheme) = darkColorScheme(
    primary = accentTheme.primaryColor,
    onPrimary = Color.Black,
    primaryContainer = accentTheme.containerColor,
    onPrimaryContainer = accentTheme.primaryColor,
    secondary = BrightCyanAccent,
    onSecondary = Color.Black,
    secondaryContainer = BrightCyanContainer,
    onSecondaryContainer = BrightCyanAccent,
    background = AthleticBackground,
    onBackground = TextPrimary,
    surface = AthleticCardSurface,
    onSurface = TextPrimary,
    surfaceVariant = AthleticCardSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorderSubtle,
    error = DangerRed,
    onError = Color.White
)

private fun getLightColorScheme(accentTheme: AppColorTheme) = lightColorScheme(
    primary = accentTheme.primaryColor,
    onPrimary = Color.Black,
    primaryContainer = accentTheme.containerColor,
    onPrimaryContainer = Color.Black,
    secondary = BrightCyanAccent,
    onSecondary = Color.White,
    background = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    error = DangerRed,
    onError = Color.White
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
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !gymThemeState.isDarkMode
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !gymThemeState.isDarkMode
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
