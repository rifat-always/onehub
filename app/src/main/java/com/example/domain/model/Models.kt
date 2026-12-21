package com.example.domain.model

enum class ConnectionStatus(val label: String) {
    CONNECTED("Connected"),
    EXPIRED("Expired"),
    NEEDS_PERMISSION("Needs permission"),
    DISCONNECTED("Disconnected"),
    ERROR("Error")
}

enum class ProviderCapability(val label: String, val description: String) {
    CAN_AUTHENTICATE("Sign-in", "Verify account identity via official OAuth flow"),
    CAN_READ_EMAIL("Read email", "Sync inbox headers, folders, and message bodies"),
    CAN_SEND_EMAIL("Send email", "Compose, reply, and forward messages"),
    CAN_READ_FILES("Cloud files", "Browse file metadata and authorized documents"),
    CAN_READ_CALENDAR("Calendar", "View calendars and upcoming events"),
    CAN_READ_CONTACTS("Contacts", "Read authorized contact directory"),
    CAN_READ_TASKS("Tasks", "View and organize task lists"),
    CAN_READ_CHANNELS("Video & channels", "Read permitted channel stats and playlists"),
    CAN_MANAGE_PAGES("Manage Pages", "Access eligible Facebook Page metadata"),
    CAN_READ_INSIGHTS("Insights", "View permitted analytics for eligible Pages or pro accounts"),
    CAN_PUBLISH_MEDIA("Publish media", "Publish content on eligible professional accounts")
}

enum class ProviderGroup(val label: String) {
    GOOGLE("Google Workspace"),
    EMAIL("Email"),
    SOCIAL("Social")
}

enum class ProviderAvailability(val label: String) {
    CONFIG_REQUIRED("Setup required"),
    REVIEW_REQUIRED("App review required"),
    LIMITED_API("Limited API")
}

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

enum class SyncInterval(val label: String, val minutes: Int) {
    MANUAL("Manual only", 0),
    HOURLY("Every hour", 60),
    EVERY_4_HOURS("Every 4 hours", 240),
    DAILY("Once daily", 1440)
}

data class ProviderInfo(
    val providerId: String,
    val displayName: String,
    val shortCode: String,
    val group: ProviderGroup,
    val summary: String,
    val availability: ProviderAvailability,
    val officialUrl: String,
    val brandColorHex: Long,
    val supportedCapabilities: List<ProviderCapability>,
    val requiredScopes: List<String>,
    val setupNotes: String,
    val limitations: String
)

data class AccountCategory(
    val id: String,
    val name: String,
    val colorHex: Long
)

data class ConnectedAccount(
    val id: String,
    val providerId: String,
    val providerUserId: String,
    val displayName: String,
    val email: String?,
    val avatarUrl: String?,
    val categoryId: String?,
    val colorHex: Long,
    val isFavorite: Boolean,
    val isDefault: Boolean,
    val connectionStatus: ConnectionStatus,
    val isDemoData: Boolean,
    val grantedScopes: List<String>,
    val connectedAt: Long,
    val lastSyncAt: Long?
)

data class CachedEmail(
    val id: String,
    val accountId: String,
    val senderName: String,
    val senderEmail: String,
    val recipientEmail: String,
    val subject: String,
    val snippet: String,
    val bodyPreview: String,
    val folder: String, // INBOX, SENT, DRAFT, ARCHIVE, STARRED
    val isUnread: Boolean,
    val isStarred: Boolean,
    val hasAttachment: Boolean,
    val attachmentName: String?,
    val receivedAt: Long,
    val isDemoData: Boolean
)

data class AppNotification(
    val id: String,
    val accountId: String?,
    val providerId: String?,
    val title: String,
    val message: String,
    val category: String, // SYNC, SECURITY, ACCOUNT, MAIL
    val isRead: Boolean,
    val createdAt: Long,
    val isDemoData: Boolean
)

data class ActivityLog(
    val id: String,
    val accountId: String?,
    val action: String,
    val detail: String,
    val createdAt: Long
)

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val hideSensitiveIdentifiers: Boolean = true,
    val demoModeEnabled: Boolean = false,
    val appLockEnabled: Boolean = false,
    val appLockPinHash: String = "",
    val appLockSalt: String = "",
    val biometricEnabled: Boolean = false,
    val autoLockTimeout: AutoLockTimeout = AutoLockTimeout.IMMEDIATE,
    val adBlockerEnabled: Boolean = true,
    val linkGuardEnabled: Boolean = true,
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.GRID,
    val notificationsEnabled: Boolean = true,
    val syncInterval: SyncInterval = SyncInterval.EVERY_4_HOURS,
    val lastGlobalSyncAt: Long? = null
)
