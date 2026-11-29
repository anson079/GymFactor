package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.data.local.WeightUnit

class GymThemeState(
    initialTheme: AppColorTheme = AppColorTheme.ATHLETIC_LIME,
    initialDarkMode: Boolean = true,
    private val context: Context? = null
) {
    private val _activeTheme = mutableStateOf(initialTheme)
    val activeTheme: AppColorTheme get() = _activeTheme.value

    private val _isDarkMode = mutableStateOf(initialDarkMode)
    val isDarkMode: Boolean get() = _isDarkMode.value

    private val _defaultRestTimerSeconds = mutableIntStateOf(
        context?.getSharedPreferences("gymfactor_theme_prefs", Context.MODE_PRIVATE)
            ?.getInt("default_rest_timer", 60) ?: 60
    )
    val defaultRestTimerSeconds: Int get() = _defaultRestTimerSeconds.intValue

    private val _weightUnit = mutableStateOf(
        context?.getSharedPreferences("gymfactor_theme_prefs", Context.MODE_PRIVATE)
            ?.getString("weight_unit", com.example.data.local.WeightUnit.LBS.name)?.let {
                try {
                    com.example.data.local.WeightUnit.valueOf(it)
                } catch (_: Exception) {
                    com.example.data.local.WeightUnit.LBS
                }
            } ?: com.example.data.local.WeightUnit.LBS
    )
    val weightUnit: com.example.data.local.WeightUnit get() = _weightUnit.value

    fun setActiveTheme(theme: AppColorTheme) {
        _activeTheme.value = theme
        context?.getSharedPreferences("gymfactor_theme_prefs", Context.MODE_PRIVATE)
            ?.edit()
            ?.putString("active_theme", theme.name)
            ?.apply()
    }

    fun setDarkMode(dark: Boolean) {
        _isDarkMode.value = dark
        context?.getSharedPreferences("gymfactor_theme_prefs", Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean("is_dark_mode", dark)
            ?.apply()
    }

    fun setDefaultRestTimer(seconds: Int) {
        val safeSeconds = if (seconds > 0) seconds else 60
        _defaultRestTimerSeconds.intValue = safeSeconds
        context?.getSharedPreferences("gymfactor_theme_prefs", Context.MODE_PRIVATE)
            ?.edit()
            ?.putInt("default_rest_timer", safeSeconds)
            ?.apply()
    }

    fun setWeightUnit(unit: com.example.data.local.WeightUnit) {
        _weightUnit.value = unit
        context?.getSharedPreferences("gymfactor_theme_prefs", Context.MODE_PRIVATE)
            ?.edit()
            ?.putString("weight_unit", unit.name)
            ?.apply()
    }
}

@Composable
fun rememberGymThemeState(): GymThemeState {
    val context = LocalContext.current.applicationContext
    return remember {
        val prefs = context.getSharedPreferences("gymfactor_theme_prefs", Context.MODE_PRIVATE)
        val savedThemeName = prefs.getString("active_theme", AppColorTheme.ATHLETIC_LIME.name)
        val initialTheme = try {
            AppColorTheme.valueOf(savedThemeName ?: AppColorTheme.ATHLETIC_LIME.name)
        } catch (_: Exception) {
            AppColorTheme.ATHLETIC_LIME
        }
        val initialDarkMode = prefs.getBoolean("is_dark_mode", true)
        GymThemeState(
            initialTheme = initialTheme,
            initialDarkMode = initialDarkMode,
            context = context
        )
    }
}
