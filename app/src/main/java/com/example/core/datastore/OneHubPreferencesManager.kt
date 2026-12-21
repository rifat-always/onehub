package com.example.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.security.PinSecurity
import com.example.domain.model.AutoLockTimeout
import com.example.domain.model.SyncInterval
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.oneHubDataStore: DataStore<Preferences> by preferencesDataStore(name = "onehub_preferences")

class OneHubPreferencesManager(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HIDE_SENSITIVE = booleanPreferencesKey("hide_sensitive_identifiers")
        val DEMO_MODE = booleanPreferencesKey("demo_mode_enabled")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val APP_LOCK_PIN_HASH = stringPreferencesKey("app_lock_pin_hash")
        val APP_LOCK_SALT = stringPreferencesKey("app_lock_salt")
        val AUTO_LOCK_TIMEOUT = stringPreferencesKey("auto_lock_timeout")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val SYNC_INTERVAL = stringPreferencesKey("sync_interval")
        val LAST_GLOBAL_SYNC_AT = longPreferencesKey("last_global_sync_at")
    }

    val preferences: Flow<UserPreferences> = context.oneHubDataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name)
            }.getOrDefault(ThemeMode.DARK),
            hideSensitiveIdentifiers = prefs[Keys.HIDE_SENSITIVE] ?: true,
            demoModeEnabled = prefs[Keys.DEMO_MODE] ?: false,
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            appLockPinHash = prefs[Keys.APP_LOCK_PIN_HASH] ?: "",
            appLockSalt = prefs[Keys.APP_LOCK_SALT] ?: "",
            autoLockTimeout = runCatching {
                AutoLockTimeout.valueOf(prefs[Keys.AUTO_LOCK_TIMEOUT] ?: AutoLockTimeout.IMMEDIATE.name)
            }.getOrDefault(AutoLockTimeout.IMMEDIATE),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            syncInterval = runCatching {
                SyncInterval.valueOf(prefs[Keys.SYNC_INTERVAL] ?: SyncInterval.EVERY_4_HOURS.name)
            }.getOrDefault(SyncInterval.EVERY_4_HOURS),
            lastGlobalSyncAt = prefs[Keys.LAST_GLOBAL_SYNC_AT]
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.oneHubDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.oneHubDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setHideSensitiveIdentifiers(hide: Boolean) {
        context.oneHubDataStore.edit { it[Keys.HIDE_SENSITIVE] = hide }
    }

    suspend fun setDemoModeEnabled(enabled: Boolean) {
        context.oneHubDataStore.edit { it[Keys.DEMO_MODE] = enabled }
    }

    suspend fun setPinLock(pin: String) {
        val salt = PinSecurity.generateSalt()
        val hash = PinSecurity.hashPin(pin, salt)
        context.oneHubDataStore.edit {
            it[Keys.APP_LOCK_ENABLED] = true
            it[Keys.APP_LOCK_PIN_HASH] = hash
            it[Keys.APP_LOCK_SALT] = salt
        }
    }

    suspend fun disablePinLock() {
        context.oneHubDataStore.edit {
            it[Keys.APP_LOCK_ENABLED] = false
            it[Keys.APP_LOCK_PIN_HASH] = ""
            it[Keys.APP_LOCK_SALT] = ""
        }
    }

    suspend fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        context.oneHubDataStore.edit { it[Keys.AUTO_LOCK_TIMEOUT] = timeout.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.oneHubDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setSyncInterval(interval: SyncInterval) {
        context.oneHubDataStore.edit { it[Keys.SYNC_INTERVAL] = interval.name }
    }

    suspend fun setLastGlobalSyncAt(timestamp: Long) {
        context.oneHubDataStore.edit { it[Keys.LAST_GLOBAL_SYNC_AT] = timestamp }
    }
}
