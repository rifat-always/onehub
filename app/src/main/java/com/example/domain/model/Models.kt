package com.example.domain.model

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class HomeLayoutMode {
    GRID,
    LIST
}

enum class AutoLockTimeout(val label: String, val millis: Long) {
    IMMEDIATE("Immediately", 0L),
    ONE_MINUTE("After 1 minute", 60_000L),
    FIVE_MINUTES("After 5 minutes", 300_000L),
    FIFTEEN_MINUTES("After 15 minutes", 900_000L)
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val appLockEnabled: Boolean = false,
    val appLockPinHash: String = "",
    val appLockSalt: String = "",
    val biometricEnabled: Boolean = false,
    val autoLockTimeout: AutoLockTimeout = AutoLockTimeout.IMMEDIATE,
    val adBlockerEnabled: Boolean = true,
    val linkGuardEnabled: Boolean = true,
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.GRID
)
