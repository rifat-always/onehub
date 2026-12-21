package com.example.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Dark theme tokens (Section 4.2)
val DarkBackground = Color(0xFF0B1020)
val DarkSurface = Color(0xFF141C2E)
val DarkElevatedSurface = Color(0xFF1A2438)
val DarkPrimary = Color(0xFF8EA7FF)
val DarkOnPrimary = Color(0xFF0A1638)
val DarkPrimaryContainer = Color(0xFF213163)
val DarkOnPrimaryContainer = Color(0xFFDCE4FF)
val DarkSecondary = Color(0xFFB6A0FF)
val DarkOnSecondary = Color(0xFF1E1042)
val DarkSecondaryContainer = Color(0xFF2F2354)
val DarkOnSecondaryContainer = Color(0xFFE7DFFF)
val DarkAccent = Color(0xFF75C8E8)
val DarkTextMain = Color(0xFFF4F6FC)
val DarkTextSecondary = Color(0xFFA7B1C5)
val DarkDivider = Color(0xFF29344A)
val DarkSuccess = Color(0xFF56D496)
val DarkSuccessContainer = Color(0xFF133329)
val DarkWarning = Color(0xFFF4BC5B)
val DarkWarningContainer = Color(0xFF382911)
val DarkError = Color(0xFFFF7A85)
val DarkErrorContainer = Color(0xFF3B1A20)
val DarkInfo = Color(0xFF75C8E8)
val DarkInfoContainer = Color(0xFF122C3B)

// Light theme tokens (Section 4.2)
val LightBackground = Color(0xFFF6F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightElevatedSurface = Color(0xFFFFFFFF)
val LightPrimary = Color(0xFF405BC5)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE8EDFF)
val LightOnPrimaryContainer = Color(0xFF1A2A6C)
val LightSecondary = Color(0xFF7255B8)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFF1ECFF)
val LightOnSecondaryContainer = Color(0xFF2D1961)
val LightAccent = Color(0xFF287FA8)
val LightTextMain = Color(0xFF172033)
val LightTextSecondary = Color(0xFF68738A)
val LightDivider = Color(0xFFE5E9F1)
val LightSuccess = Color(0xFF158052)
val LightSuccessContainer = Color(0xFFE4F6ED)
val LightWarning = Color(0xFF9A6300)
val LightWarningContainer = Color(0xFFFFF3DB)
val LightError = Color(0xFFC22D3D)
val LightErrorContainer = Color(0xFFFDECEF)
val LightInfo = Color(0xFF196B91)
val LightInfoContainer = Color(0xFFE6F4FA)

// Category & account color swatches
val AccountColorSwatches = listOf(
    Color(0xFF405BC5),
    Color(0xFF7255B8),
    Color(0xFF287FA8),
    Color(0xFF1B8A6B),
    Color(0xFFC66D24),
    Color(0xFFB64366),
    Color(0xFF4E627A),
    Color(0xFF8C53A8)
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
