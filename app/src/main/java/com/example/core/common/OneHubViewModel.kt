package com.example.core.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class OneHubUiState(
    val isLoading: Boolean = true,
    val preferences: UserPreferences = UserPreferences(),
    val accounts: List<ConnectedAccount> = emptyList(),
    val categories: List<AccountCategory> = emptyList(),
    val emails: List<CachedEmail> = emptyList(),
    val unreadEmailCount: Int = 0,
    val notifications: List<AppNotification> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val recentActivities: List<ActivityLog> = emptyList(),
    val providers: List<ProviderInfo> = emptyList(),
    val isSyncing: Boolean = false
) {
    val favoriteAccounts: List<ConnectedAccount>
        get() = accounts.filter { it.isFavorite }

    val connectedCount: Int
        get() = accounts.count { it.connectionStatus == ConnectionStatus.CONNECTED }

    val attentionCount: Int
        get() = accounts.count {
            it.connectionStatus == ConnectionStatus.EXPIRED ||
                it.connectionStatus == ConnectionStatus.NEEDS_PERMISSION ||
                it.connectionStatus == ConnectionStatus.ERROR
        }

    fun categoryFor(categoryId: String?): AccountCategory? =
        categories.firstOrNull { it.id == categoryId }

    fun accountFor(accountId: String?): ConnectedAccount? =
        accounts.firstOrNull { it.id == accountId }

    fun providerFor(providerId: String?): ProviderInfo? =
        providers.firstOrNull { it.providerId == providerId }
}

private data class CoreBundle(
    val preferences: UserPreferences,
    val accounts: List<ConnectedAccount>,
    val categories: List<AccountCategory>,
    val emails: List<CachedEmail>,
    val notifications: List<AppNotification>
)

class OneHubViewModel(
    private val repository: OneHubRepository
) : ViewModel() {

    private val _isSyncing = MutableStateFlow(false)
    private val _isAppLocked = MutableStateFlow(false)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private val _hasInitializedLock = MutableStateFlow(false)

    val uiState: StateFlow<OneHubUiState> = combine(
        combine(
            repository.preferences,
            repository.accounts,
            repository.categories,
            repository.emails,
            repository.notifications
        ) { prefs, accounts, categories, emails, notifications ->
            CoreBundle(prefs, accounts, categories, emails, notifications)
        },
        repository.recentActivities,
        _isSyncing
    ) { bundle, activities, isSyncing ->
        if (!_hasInitializedLock.value) {
            _hasInitializedLock.value = true
            if (bundle.preferences.appLockEnabled && bundle.preferences.appLockPinHash.isNotBlank()) {
                _isAppLocked.value = true
            }
        }
        OneHubUiState(
            isLoading = false,
            preferences = bundle.preferences,
            accounts = bundle.accounts,
            categories = bundle.categories,
            emails = bundle.emails,
            unreadEmailCount = bundle.emails.count { it.isUnread && it.folder != "ARCHIVE" },
            notifications = bundle.notifications,
            unreadNotificationCount = bundle.notifications.count { !it.isRead },
            recentActivities = activities,
            providers = repository.providers,
            isSyncing = isSyncing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OneHubUiState(isLoading = true, providers = repository.providers)
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultCategories()
        }
    }

    fun unlockApp() {
        _isAppLocked.value = false
    }

    private var lastBackgroundedAt: Long? = null

    fun onAppBackgrounded() {
        lastBackgroundedAt = System.currentTimeMillis()
    }

    fun onAppForegrounded() {
        val prefs = uiState.value.preferences
        val backgroundedAt = lastBackgroundedAt ?: return
        lastBackgroundedAt = null
        if (prefs.appLockEnabled && prefs.appLockPinHash.isNotBlank()) {
            val elapsed = (System.currentTimeMillis() - backgroundedAt).coerceAtLeast(0L)
            if (elapsed >= prefs.autoLockTimeout.millis) {
                _isAppLocked.value = true
            }
        }
    }

    fun lockAppIfEnabled() {
        val prefs = uiState.value.preferences
        if (prefs.appLockEnabled && prefs.appLockPinHash.isNotBlank()) {
            _isAppLocked.value = true
        }
    }

    fun completeOnboarding(enableDemoMode: Boolean) {
        viewModelScope.launch {
            repository.ensureDefaultCategories()
            if (enableDemoMode) {
                repository.loadDemoData()
                emitMessage("Demo Mode enabled with sample local accounts")
            }
            repository.setOnboardingCompleted(true)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun setHideSensitiveIdentifiers(hide: Boolean) {
        viewModelScope.launch {
            repository.setHideSensitiveIdentifiers(hide)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
        }
    }

    fun setSyncInterval(interval: SyncInterval) {
        viewModelScope.launch {
            repository.setSyncInterval(interval)
            emitMessage("Sync schedule set to ${interval.label}")
        }
    }

    fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        viewModelScope.launch {
            repository.setAutoLockTimeout(timeout)
        }
    }

    fun enablePinLock(pin: String) {
        viewModelScope.launch {
            repository.enablePinLock(pin)
            emitMessage("App lock PIN enabled")
        }
    }

    fun disablePinLock() {
        viewModelScope.launch {
            repository.disablePinLock()
            _isAppLocked.value = false
            emitMessage("App lock disabled")
        }
    }

    fun toggleDemoMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDemoModeEnabled(enabled)
            emitMessage(if (enabled) "Loaded local Demo Mode samples" else "Cleared Demo Mode samples")
        }
    }

    fun addLocalAccount(
        providerId: String,
        displayName: String,
        identifier: String,
        categoryId: String?,
        colorHex: Long,
        isDemo: Boolean,
        onCreated: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.addLocalAccount(
                providerId = providerId,
                displayName = displayName,
                identifier = identifier,
                categoryId = categoryId,
                colorHex = colorHex,
                isDemo = isDemo
            )
            emitMessage(
                if (isDemo) "Added Demo account locally"
                else "Saved account slot — OAuth setup required to sync"
            )
            onCreated(id)
        }
    }

    fun toggleFavorite(account: ConnectedAccount) {
        viewModelScope.launch {
            repository.toggleFavorite(account.id, !account.isFavorite)
        }
    }

    fun setDefaultAccount(accountId: String) {
        viewModelScope.launch {
            repository.setDefaultAccount(accountId)
            emitMessage("Default account updated")
        }
    }

    fun updateAccountMetadata(
        accountId: String,
        displayName: String,
        categoryId: String?,
        colorHex: Long
    ) {
        viewModelScope.launch {
            repository.updateAccountMetadata(accountId, displayName, categoryId, colorHex)
            emitMessage("Account details saved")
        }
    }

    fun updateAccountStatus(accountId: String, status: ConnectionStatus) {
        viewModelScope.launch {
            repository.updateAccountStatus(accountId, status)
        }
    }

    fun disconnectAccount(accountId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.disconnectAccount(accountId)
            emitMessage("Account disconnected and local data removed")
            onDone()
        }
    }

    fun toggleEmailUnread(email: CachedEmail) {
        viewModelScope.launch {
            repository.markEmailUnread(email.id, !email.isUnread)
        }
    }

    fun markEmailRead(emailId: String) {
        viewModelScope.launch {
            repository.markEmailUnread(emailId, false)
        }
    }

    fun toggleEmailStarred(email: CachedEmail) {
        viewModelScope.launch {
            repository.toggleEmailStarred(email.id, !email.isStarred)
        }
    }

    fun archiveEmail(emailId: String) {
        viewModelScope.launch {
            repository.archiveEmail(emailId)
            emitMessage("Moved message to Archive")
        }
    }

    fun saveMessageLocally(
        accountId: String,
        recipient: String,
        subject: String,
        body: String,
        asDraft: Boolean
    ) {
        viewModelScope.launch {
            repository.saveLocalDraftOrSent(accountId, recipient, subject, body, asDraft)
            emitMessage(if (asDraft) "Saved draft locally" else "Saved in local Sent folder (Demo)")
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            emitMessage("All notifications marked read")
        }
    }

    fun runHealthCheck() {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            delay(500)
            repository.performLocalSyncCheck()
            _isSyncing.value = false
            emitMessage("Local health check complete. Live sync awaits provider OAuth.")
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            repository.clearCachedData()
            emitMessage("Cleared local cached messages and activity logs")
        }
    }

    private fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    class Factory(private val repository: OneHubRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OneHubViewModel(repository) as T
        }
    }
}
