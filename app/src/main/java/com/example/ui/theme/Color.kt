package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Level 1: Ambient Background - Obsidian Crystal Foundation
val DarkAthleticBackground = Color(0xFF080A0D) // Pure Obsidian
val DarkAthleticBackgroundElevated = Color(0xFF0B111A) // Midnight Navy
val DarkAthleticCardSurface = Color(0xFF0B111A) // Midnight Navy Card
val DarkAthleticCardSurfaceElevated = Color(0xFF141B24) // Deep Graphite
val DarkAthleticCardSurfaceHover = Color(0xFF1C2633)

// Level 2: Elevated Glass
val DarkGlassSurface = Color(0x990B111A) // Smoked Obsidian Glass (60% opacity)
val DarkGlassSurfaceElevated = Color(0xBF141B24) // Deep Graphite Crystal (75% opacity)
val DarkGlassSurfaceSubtle = Color(0x66080A0D)
val DarkGlassBorder = Color(0x33A0AAB7)
val DarkGlassBorderSubtle = Color(0x1FA0AAB7)
val DarkGlassBorderHighlight = Color(0x66F5F7FA)

// Level 3: Floating Crystal Glass (Bottom nav, AI floating orb, active controls)
val DarkFloatingGlassSurface = Color(0xE60B111A)
val DarkFloatingGlassBorder = Color(0x59F5F7FA)

// Text Hierarchy
val DarkTextPrimary = Color(0xFFF5F7FA) // Primary Text
val DarkTextSecondary = Color(0xFFA0AAB7) // Secondary Text
val DarkTextMuted = Color(0xFF6B7A8D) // Muted Text

// Spectral Refraction
val SpectralSilver = Color(0x40F5F7FA) // Cool Silver Highlights
val SpectralBlue = Color(0x2860A5FA)   // Restrained Blue Refraction
val SpectralViolet = Color(0x208B5CF6) // Subtle Violet Optical Interference
val SpectralLime = Color(0x33CCFF00)   // Electric-Lime Illumination

// Light Palette (Clean Light Mode)
val LightAthleticBackground = Color(0xFFF8FAFC)
val LightAthleticBackgroundElevated = Color(0xFFF1F5F9)
val LightAthleticCardSurface = Color(0xFFFFFFFF)
val LightAthleticCardSurfaceElevated = Color(0xFFF8FAFC)
val LightAthleticCardSurfaceHover = Color(0xFFE2E8F0)

val LightGlassSurface = Color(0xEBFFFFFF)
val LightGlassSurfaceElevated = Color(0xF2FFFFFF)
val LightGlassSurfaceSubtle = Color(0xC2FFFFFF)
val LightGlassBorder = Color(0x260F172A)
val LightGlassBorderSubtle = Color(0x140F172A)
val LightGlassBorderHighlight = Color(0x4D0F172A)

val LightFloatingGlassSurface = Color(0xF2FFFFFF)
val LightFloatingGlassBorder = Color(0x330F172A)

val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF334155)
val LightTextMuted = Color(0xFF64748B)
val TextDisabled = Color(0xFF94A3B8)

// Shared Dynamic Accessors
val AthleticBackground: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkAthleticBackground else LightAthleticBackground

val AthleticBackgroundElevated: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkAthleticBackgroundElevated else LightAthleticBackgroundElevated

val AthleticCardSurface: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkAthleticCardSurface else LightAthleticCardSurface

val AthleticCardSurfaceElevated: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkAthleticCardSurfaceElevated else LightAthleticCardSurfaceElevated

val AthleticCardSurfaceHover: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkAthleticCardSurfaceHover else LightAthleticCardSurfaceHover

val GlassSurface: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkGlassSurface else LightGlassSurface

val GlassSurfaceElevated: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkGlassSurfaceElevated else LightGlassSurfaceElevated

val GlassSurfaceSubtle: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkGlassSurfaceSubtle else LightGlassSurfaceSubtle

val FloatingGlassSurface: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkFloatingGlassSurface else LightFloatingGlassSurface

val FloatingGlassBorder: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkFloatingGlassBorder else LightFloatingGlassBorder

val GlassSurfaceHighlight: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) Color(0x27FFFFFF) else Color(0x33000000)

val GlassBorder: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkGlassBorder else LightGlassBorder

val GlassBorderSubtle: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkGlassBorderSubtle else LightGlassBorderSubtle

val GlassBorderHighlight: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkGlassBorderHighlight else LightGlassBorderHighlight

val GlassSpecularTop: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) Color(0x66F5F7FA) else Color(0x73FFFFFF)

val GlassSpecularBottom: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) Color(0x0CF5F7FA) else Color(0x1A000000)

val GlassSpecularEdge: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) Color(0x3860A5FA) else Color(0x203B82F6)

val GlassInnerGlow: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) Color(0x18F5F7FA) else Color(0x0A000000)

val TextPrimary: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkTextPrimary else LightTextPrimary

val TextSecondary: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkTextSecondary else LightTextSecondary

val TextMuted: Color
    @Composable get() = if (LocalGymThemeState.current.isDarkMode) DarkTextMuted else LightTextMuted

// Accents & Iridescent Glows
val ElectricLime = Color(0xFFCCFF00)
val ElectricLimeBright = Color(0xFFD6FF1A)
val ElectricLimeMuted = Color(0xFF8CA61E)
val ElectricLimeContainer = Color(0x27CCFF00)
val ElectricLimeBorder = Color(0x66CCFF00)

val IridescentViolet = Color(0xFF8B5CF6)
val IridescentCyan = Color(0xFF00E5FF)
val IridescentLime = Color(0xFFCCFF00)
val IridescentSilver = Color(0xFFE2E8F0)

val BrightCyanAccent = Color(0xFF00E5FF)
val BrightCyanContainer = Color(0x2600E5FF)
val CoralAccent = Color(0xFFFF5252)
val CoralContainer = Color(0x27FF5252)
val BurgundyAccent = Color(0xFFE11D48)
val BurgundyContainer = Color(0x26E11D48)
val DeepPlumAccent = Color(0xFFA855F7)
val DeepPlumContainer = Color(0x26A855F7)
val CreamAccent = Color(0xFFFACC15)
val CreamContainer = Color(0x26FACC15)

val SuccessGreen = Color(0xFF22C55E)
val SuccessGreenContainer = Color(0x2622C55E)
val PrGold = Color(0xFFFFD700)
val PrGoldContainer = Color(0x27FFD700)
val RestTimerBlue = Color(0xFF38BDF8)
val RestTimerBlueContainer = Color(0x2638BDF8)
val DangerRed = Color(0xFFEF4444)
val DangerRedContainer = Color(0x27EF4444)

// Atmospheric Ambient Glows (Controlled spectral lighting for Obsidian Glass)
val AmbientGlowLime = Color(0x18CCFF00)
val AmbientGlowSapphire = Color(0x260E2147)
val AmbientGlowViolet = Color(0x203B1373)
val AmbientGlowCyan = Color(0x180284C7)

enum class AppColorTheme(
    val displayName: String,
    val primaryColor: Color,
    val containerColor: Color
) {
    ATHLETIC_LIME("Electric Lime", ElectricLime, ElectricLimeContainer),
    CYAN("Cyber Cyan", BrightCyanAccent, BrightCyanContainer),
    CORAL("Hyper Coral", CoralAccent, CoralContainer),
    BURGUNDY("Crimson Core", BurgundyAccent, BurgundyContainer),
    DEEP_PLUM("Deep Plum", DeepPlumAccent, DeepPlumContainer),
    CREAM("Solar Gold", CreamAccent, CreamContainer)
}
