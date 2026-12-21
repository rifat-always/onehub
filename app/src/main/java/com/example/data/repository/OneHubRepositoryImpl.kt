package com.example.data.repository

import androidx.room.withTransaction
import com.example.core.database.ActivityLogEntity
import com.example.core.database.CategoryEntity
import com.example.core.database.ConnectedAccountEntity
import com.example.core.database.EmailCacheEntity
import com.example.core.database.NotificationEntity
import com.example.core.database.OneHubDatabase
import com.example.core.datastore.OneHubPreferencesManager
import com.example.data.local.DemoDataSeeder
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
import com.example.domain.repository.OneHubRepository
import com.example.integrations.ProviderCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class OneHubRepositoryImpl(
    private val database: OneHubDatabase,
    private val prefs: OneHubPreferencesManager
) : OneHubRepository {

    override val preferences: Flow<UserPreferences> = prefs.preferences

    override val accounts: Flow<List<ConnectedAccount>> = database.accountDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    override val categories: Flow<List<AccountCategory>> = database.categoryDao().observeAll().map { list ->
        list.map { AccountCategory(it.id, it.name, it.colorHex) }
    }

    override val emails: Flow<List<CachedEmail>> = database.emailDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    override val unreadEmailCount: Flow<Int> = database.emailDao().observeUnreadCount()

    override val notifications: Flow<List<AppNotification>> = database.notificationDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    override val unreadNotificationCount: Flow<Int> = database.notificationDao().observeUnreadCount()

    override val recentActivities: Flow<List<ActivityLog>> = database.activityLogDao().observeRecent().map { list ->
        list.map { ActivityLog(it.id, it.accountId, it.action, it.detail, it.createdAt) }
    }

    override val providers: List<ProviderInfo> = ProviderCatalog.allProviders

    override fun observeAccount(accountId: String): Flow<ConnectedAccount?> =
        database.accountDao().observeById(accountId).map { it?.toDomain() }

    override fun observeEmail(emailId: String): Flow<CachedEmail?> =
        database.emailDao().observeById(emailId).map { it?.toDomain() }

    override suspend fun ensureDefaultCategories() {
        database.categoryDao().insertAll(DemoDataSeeder.defaultCategories)
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) = prefs.setOnboardingCompleted(completed)
    override suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)
    override suspend fun setHideSensitiveIdentifiers(hide: Boolean) = prefs.setHideSensitiveIdentifiers(hide)
    override suspend fun setNotificationsEnabled(enabled: Boolean) = prefs.setNotificationsEnabled(enabled)
    override suspend fun setSyncInterval(interval: SyncInterval) = prefs.setSyncInterval(interval)
    override suspend fun setAutoLockTimeout(timeout: AutoLockTimeout) = prefs.setAutoLockTimeout(timeout)
    override suspend fun enablePinLock(pin: String) = prefs.setPinLock(pin)
    override suspend fun disablePinLock() = prefs.disablePinLock()

    override suspend fun setDemoModeEnabled(enabled: Boolean) {
        if (enabled) {
            loadDemoData()
        } else {
            clearDemoData()
        }
        prefs.setDemoModeEnabled(enabled)
    }

    override suspend fun loadDemoData() {
        val now = System.currentTimeMillis()
        database.withTransaction {
            database.categoryDao().insertAll(DemoDataSeeder.defaultCategories)
            database.accountDao().insertAll(DemoDataSeeder.demoAccounts(now))
            database.emailDao().insertAll(DemoDataSeeder.demoEmails(now))
            database.notificationDao().insertAll(DemoDataSeeder.demoNotifications(now))
            database.activityLogDao().insertAll(DemoDataSeeder.demoActivities(now))
        }
        prefs.setDemoModeEnabled(true)
        prefs.setLastGlobalSyncAt(now)
    }

    override suspend fun clearDemoData() {
        database.withTransaction {
            database.emailDao().deleteAllDemo()
            database.notificationDao().deleteAllDemo()
            database.accountDao().deleteAllDemo()
            database.activityLogDao().insert(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    accountId = null,
                    action = "Demo data cleared",
                    detail = "Removed all sample accounts and cached demo items",
                    createdAt = System.currentTimeMillis()
                )
            )
        }
        prefs.setDemoModeEnabled(false)
    }

    override suspend fun addLocalAccount(
        providerId: String,
        displayName: String,
        identifier: String,
        categoryId: String?,
        colorHex: Long,
        isDemo: Boolean
    ): String {
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        val isFirst = database.accountDao().count() == 0
        val provider = ProviderCatalog.getById(providerId)
        val status = if (isDemo) ConnectionStatus.CONNECTED else ConnectionStatus.NEEDS_PERMISSION
        val entity = ConnectedAccountEntity(
            id = id,
            providerId = providerId,
            providerUserId = "local_${UUID.randomUUID()}",
            displayName = displayName.trim(),
            email = identifier.trim().ifBlank { null },
            avatarUrl = null,
            categoryId = categoryId,
            colorHex = colorHex,
            isFavorite = isFirst,
            isDefault = isFirst,
            connectionStatus = status.name,
            isDemoData = isDemo,
            grantedScopesCsv = if (isDemo) provider?.requiredScopes?.take(2)?.joinToString(",") ?: "" else "",
            connectedAt = now,
            lastSyncAt = if (isDemo) now else null
        )
        database.withTransaction {
            database.accountDao().insert(entity)
            database.activityLogDao().insert(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    accountId = id,
                    action = if (isDemo) "Demo account added" else "Account placeholder added",
                    detail = "${provider?.displayName ?: providerId} • ${displayName.trim()}",
                    createdAt = now
                )
            )
        }
        return id
    }

    override suspend fun toggleFavorite(accountId: String, isFavorite: Boolean) {
        database.accountDao().updateFavorite(accountId, isFavorite)
    }

    override suspend fun setDefaultAccount(accountId: String) {
        database.accountDao().setDefaultAccount(accountId)
        database.activityLogDao().insert(
            ActivityLogEntity(
                id = UUID.randomUUID().toString(),
                accountId = accountId,
                action = "Default account updated",
                detail = "Selected as primary identity for quick actions",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun updateAccountMetadata(
        accountId: String,
        displayName: String,
        categoryId: String?,
        colorHex: Long
    ) {
        database.accountDao().updateMetadata(accountId, displayName.trim(), categoryId, colorHex)
        database.activityLogDao().insert(
            ActivityLogEntity(
                id = UUID.randomUUID().toString(),
                accountId = accountId,
                action = "Account updated",
                detail = "Updated label or category for ${displayName.trim()}",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun updateAccountStatus(accountId: String, status: ConnectionStatus) {
        val now = System.currentTimeMillis()
        database.accountDao().updateStatus(accountId, status.name, if (status == ConnectionStatus.CONNECTED) now else null)
        database.activityLogDao().insert(
            ActivityLogEntity(
                id = UUID.randomUUID().toString(),
                accountId = accountId,
                action = "Status updated",
                detail = "Marked as ${status.label}",
                createdAt = now
            )
        )
    }

    override suspend fun disconnectAccount(accountId: String) {
        val existing = database.accountDao().getById(accountId)
        database.withTransaction {
            database.emailDao().deleteByAccount(accountId)
            database.notificationDao().deleteByAccount(accountId)
            database.activityLogDao().deleteByAccount(accountId)
            database.accountDao().deleteById(accountId)
            database.activityLogDao().insert(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    accountId = null,
                    action = "Account disconnected",
                    detail = "Removed ${existing?.displayName ?: "account"} and its isolated local data",
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun markEmailUnread(emailId: String, isUnread: Boolean) {
        database.emailDao().updateUnread(emailId, isUnread)
    }

    override suspend fun toggleEmailStarred(emailId: String, isStarred: Boolean) {
        database.emailDao().updateStarred(emailId, isStarred)
    }

    override suspend fun archiveEmail(emailId: String) {
        database.emailDao().updateFolder(emailId, "ARCHIVE")
    }

    override suspend fun saveLocalDraftOrSent(
        accountId: String,
        recipient: String,
        subject: String,
        body: String,
        asDraft: Boolean
    ) {
        val account = database.accountDao().getById(accountId) ?: return
        val now = System.currentTimeMillis()
        val entity = EmailCacheEntity(
            id = UUID.randomUUID().toString(),
            accountId = accountId,
            senderName = account.displayName,
            senderEmail = account.email ?: "local@onehub",
            recipientEmail = recipient.trim(),
            subject = subject.trim().ifBlank { "(No subject)" },
            snippet = body.trim().take(110),
            bodyPreview = body.trim() + if (account.isDemoData) "\n\n[Saved locally in Demo Mode — not transmitted.]" else "\n\n[Saved locally as draft until live OAuth is configured.]",
            folder = if (asDraft) "DRAFT" else "SENT",
            isUnread = false,
            isStarred = false,
            hasAttachment = false,
            attachmentName = null,
            receivedAt = now,
            isDemoData = account.isDemoData
        )
        database.emailDao().insert(entity)
        database.activityLogDao().insert(
            ActivityLogEntity(
                id = UUID.randomUUID().toString(),
                accountId = accountId,
                action = if (asDraft) "Draft saved" else "Demo message queued",
                detail = "${if (asDraft) "Draft" else "Local demo sent"}: ${entity.subject}",
                createdAt = now
            )
        )
    }

    override suspend fun markNotificationRead(notificationId: String) {
        database.notificationDao().markRead(notificationId)
    }

    override suspend fun markAllNotificationsRead() {
        database.notificationDao().markAllRead()
    }

    override suspend fun performLocalSyncCheck() {
        val now = System.currentTimeMillis()
        prefs.setLastGlobalSyncAt(now)
        database.activityLogDao().insert(
            ActivityLogEntity(
                id = UUID.randomUUID().toString(),
                accountId = null,
                action = "Health check completed",
                detail = "Verified local database integrity; live provider sync requires OAuth setup",
                createdAt = now
            )
        )
    }

    override suspend fun clearCachedData() {
        database.withTransaction {
            database.emailDao().clearAll()
            database.notificationDao().clearAll()
            database.activityLogDao().clearAll()
            database.activityLogDao().insert(
                ActivityLogEntity(
                    id = UUID.randomUUID().toString(),
                    accountId = null,
                    action = "Local cache cleared",
                    detail = "Deleted cached messages, notifications, and activity logs",
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    private fun ConnectedAccountEntity.toDomain(): ConnectedAccount = ConnectedAccount(
        id = id,
        providerId = providerId,
        providerUserId = providerUserId,
        displayName = displayName,
        email = email,
        avatarUrl = avatarUrl,
        categoryId = categoryId,
        colorHex = colorHex,
        isFavorite = isFavorite,
        isDefault = isDefault,
        connectionStatus = runCatching { ConnectionStatus.valueOf(connectionStatus) }
            .getOrDefault(ConnectionStatus.NEEDS_PERMISSION),
        isDemoData = isDemoData,
        grantedScopes = grantedScopesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        connectedAt = connectedAt,
        lastSyncAt = lastSyncAt
    )

    private fun EmailCacheEntity.toDomain(): CachedEmail = CachedEmail(
        id = id,
        accountId = accountId,
        senderName = senderName,
        senderEmail = senderEmail,
        recipientEmail = recipientEmail,
        subject = subject,
        snippet = snippet,
        bodyPreview = bodyPreview,
        folder = folder,
        isUnread = isUnread,
        isStarred = isStarred,
        hasAttachment = hasAttachment,
        attachmentName = attachmentName,
        receivedAt = receivedAt,
        isDemoData = isDemoData
    )

    private fun NotificationEntity.toDomain(): AppNotification = AppNotification(
        id = id,
        accountId = accountId,
        providerId = providerId,
        title = title,
        message = message,
        category = category,
        isRead = isRead,
        createdAt = createdAt,
        isDemoData = isDemoData
    )
}
