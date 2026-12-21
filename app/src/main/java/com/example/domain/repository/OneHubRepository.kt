package com.example.domain.repository

import com.example.domain.model.AccountCategory
import com.example.domain.model.ActivityLog
import com.example.domain.model.AppNotification
import com.example.domain.model.AutoLockTimeout
import com.example.domain.model.CachedEmail
import com.example.domain.model.ConnectedAccount
import com.example.domain.model.ConnectionStatus
import com.example.domain.model.ProviderInfo
import com.example.domain.model.SyncInterval
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface OneHubRepository {
    val preferences: Flow<UserPreferences>
    val accounts: Flow<List<ConnectedAccount>>
    val categories: Flow<List<AccountCategory>>
    val emails: Flow<List<CachedEmail>>
    val unreadEmailCount: Flow<Int>
    val notifications: Flow<List<AppNotification>>
    val unreadNotificationCount: Flow<Int>
    val recentActivities: Flow<List<ActivityLog>>
    val providers: List<ProviderInfo>

    fun observeAccount(accountId: String): Flow<ConnectedAccount?>
    fun observeEmail(emailId: String): Flow<CachedEmail?>

    suspend fun ensureDefaultCategories()
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setHideSensitiveIdentifiers(hide: Boolean)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setSyncInterval(interval: SyncInterval)
    suspend fun setAutoLockTimeout(timeout: AutoLockTimeout)
    suspend fun enablePinLock(pin: String)
    suspend fun disablePinLock()

    suspend fun setDemoModeEnabled(enabled: Boolean)
    suspend fun loadDemoData()
    suspend fun clearDemoData()

    suspend fun addLocalAccount(
        providerId: String,
        displayName: String,
        identifier: String,
        categoryId: String?,
        colorHex: Long,
        isDemo: Boolean
    ): String

    suspend fun toggleFavorite(accountId: String, isFavorite: Boolean)
    suspend fun setDefaultAccount(accountId: String)
    suspend fun updateAccountMetadata(accountId: String, displayName: String, categoryId: String?, colorHex: Long)
    suspend fun updateAccountStatus(accountId: String, status: ConnectionStatus)
    suspend fun disconnectAccount(accountId: String)

    suspend fun markEmailUnread(emailId: String, isUnread: Boolean)
    suspend fun toggleEmailStarred(emailId: String, isStarred: Boolean)
    suspend fun archiveEmail(emailId: String)
    suspend fun saveLocalDraftOrSent(
        accountId: String,
        recipient: String,
        subject: String,
        body: String,
        asDraft: Boolean
    )

    suspend fun markNotificationRead(notificationId: String)
    suspend fun markAllNotificationsRead()

    suspend fun performLocalSyncCheck()
    suspend fun clearCachedData()
}
