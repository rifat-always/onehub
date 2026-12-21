package com.example.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Obsidian Studio Dark theme tokens
val DarkBackground = Color(0xFF070A14)
val DarkSurface = Color(0xFF101727)
val DarkElevatedSurface = Color(0xFF162035)
val DarkPrimary = Color(0xFF6D9BFF)
val DarkOnPrimary = Color(0xFF050F2B)
val DarkPrimaryContainer = Color(0xFF1A2A52)
val DarkOnPrimaryContainer = Color(0xFFDAE6FF)
val DarkSecondary = Color(0xFFA78BFA)
val DarkOnSecondary = Color(0xFF1B0E42)
val DarkSecondaryContainer = Color(0xFF281E4B)
val DarkOnSecondaryContainer = Color(0xFFEBE4FF)
val DarkAccent = Color(0xFF38BDF8)
val DarkTextMain = Color(0xFFF3F6FC)
val DarkTextSecondary = Color(0xFF94A3B8)
val DarkDivider = Color(0xFF1F2D47)
val DarkSuccess = Color(0xFF34D399)
val DarkSuccessContainer = Color(0xFF0F2D24)
val DarkWarning = Color(0xFFFBBF24)
val DarkWarningContainer = Color(0xFF33260E)
val DarkError = Color(0xFFFB7185)
val DarkErrorContainer = Color(0xFF361520)
val DarkInfo = Color(0xFF38BDF8)
val DarkInfoContainer = Color(0xFF0E293B)

// Porcelain Frost Light theme tokens
val LightBackground = Color(0xFFF4F7FC)
val LightSurface = Color(0xFFFFFFFF)
val LightElevatedSurface = Color(0xFFFFFFFF)
val LightPrimary = Color(0xFF2553EB)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE6EEFF)
val LightOnPrimaryContainer = Color(0xFF102A7A)
val LightSecondary = Color(0xFF7C3AED)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFF1ECFF)
val LightOnSecondaryContainer = Color(0xFF321473)
val LightAccent = Color(0xFF0284C7)
val LightTextMain = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF64748B)
val LightDivider = Color(0xFFE2E8F0)
val LightSuccess = Color(0xFF059669)
val LightSuccessContainer = Color(0xFFD1FAE5)
val LightWarning = Color(0xFFB45309)
val LightWarningContainer = Color(0xFFFEF3C7)
val LightError = Color(0xFFE11D48)
val LightErrorContainer = Color(0xFFFFE4E6)
val LightInfo = Color(0xFF0284C7)
val LightInfoContainer = Color(0xFFE0F2FE)

// Vibrant space & custom icon swatches
val AccountColorSwatches = listOf(
    Color(0xFF3B82F6),
    Color(0xFF8B5CF6),
    Color(0xFF06B6D4),
    Color(0xFF10B981),
    Color(0xFFF59E0B),
    Color(0xFFEC4899),
    Color(0xFFF43F5E),
    Color(0xFF6366F1)
)

@Immutable
data class OneHubSemanticColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val elevatedSurface: Color,
    val divider: Color,
    val accent: Color,
    val textMain: Color,
    val textSecondary: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val info: Color,
    val infoContainer: Color
)

val DarkSemanticColors = OneHubSemanticColors(
    isDark = true,
    background = DarkBackground,
    surface = DarkSurface,
    elevatedSurface = DarkElevatedSurface,
    divider = DarkDivider,
    accent = DarkAccent,
    textMain = DarkTextMain,
    textSecondary = DarkTextSecondary,
    success = DarkSuccess,
    successContainer = DarkSuccessContainer,
    warning = DarkWarning,
    warningContainer = DarkWarningContainer,
    error = DarkError,
    errorContainer = DarkErrorContainer,
    info = DarkInfo,
    infoContainer = DarkInfoContainer
)

val LightSemanticColors = OneHubSemanticColors(
    isDark = false,
    background = LightBackground,
    surface = LightSurface,
    elevatedSurface = LightElevatedSurface,
    divider = LightDivider,
    accent = LightAccent,
    textMain = LightTextMain,
    textSecondary = LightTextSecondary,
    success = LightSuccess,
    successContainer = LightSuccessContainer,
    warning = LightWarning,
    warningContainer = LightWarningContainer,
    error = LightError,
    errorContainer = LightErrorContainer,
    info = LightInfo,
    infoContainer = LightInfoContainer
)

val LocalOneHubColors = staticCompositionLocalOf { DarkSemanticColors }
