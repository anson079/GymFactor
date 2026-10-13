package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Base Midnight Navy Foundation
val AthleticBackground = Color(0xFF090D14)
val AthleticBackgroundElevated = Color(0xFF0E1520)
val AthleticCardSurface = Color(0xFF141D2B)
val AthleticCardSurfaceElevated = Color(0xFF1B273A)
val AthleticCardSurfaceHover = Color(0xFF223147)

// Glassmorphism Surfaces & Outlines
val GlassSurface = Color(0xCC141E2C)
val GlassSurfaceSubtle = Color(0x99101824)
val GlassSurfaceHighlight = Color(0x332E415A)
val GlassBorder = Color(0x2E6288B8)
val GlassBorderSubtle = Color(0x1A6288B8)
val GlassBorderHighlight = Color(0x4DC6F432)

// Primary Accent - Electric Lime (Hero)
val ElectricLime = Color(0xFFC6F432)
val ElectricLimeBright = Color(0xFFD8FF48)
val ElectricLimeMuted = Color(0xFF86AA1E)
val ElectricLimeContainer = Color(0x26C6F432)
val ElectricLimeBorder = Color(0x66C6F432)

// Alternative Theme Accent Palettes
val BurgundyAccent = Color(0xFFE11D48)
val BurgundyContainer = Color(0x26E11D48)

val CoralAccent = Color(0xFFFF6B4A)
val CoralContainer = Color(0x26FF6B4A)

val DeepPlumAccent = Color(0xFFA855F7)
val DeepPlumContainer = Color(0x26A855F7)

val CreamAccent = Color(0xFFFACC15)
val CreamContainer = Color(0x26FACC15)

val BrightCyanAccent = Color(0xFF06B6D4)
val BrightCyanContainer = Color(0x2606B6D4)

// Functional & Feedback Accents
val SuccessGreen = Color(0xFF22C55E)
val SuccessGreenContainer = Color(0x2622C55E)

val PrGold = Color(0xFFFFB800)
val PrGoldContainer = Color(0x26FFB800)

val RestTimerBlue = Color(0xFF38BDF8)
val RestTimerBlueContainer = Color(0x2638BDF8)

val DangerRed = Color(0xFFEF4444)
val DangerRedContainer = Color(0x26EF4444)

// High-Readability Typography Tokens
val TextPrimary = Color(0xFFF4F6FC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)
val TextDisabled = Color(0xFF475569)

// Theme Palette enum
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
