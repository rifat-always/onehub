package com.example.data.local

import com.example.core.database.ActivityLogEntity
import com.example.core.database.CategoryEntity
import com.example.core.database.ConnectedAccountEntity
import com.example.core.database.EmailCacheEntity
import com.example.core.database.NotificationEntity
import com.example.domain.model.ConnectionStatus

/**
 * Provides clearly labeled local-only Demo Mode records so users can explore ONEHUB's
 * multi-account isolation, inbox hierarchy, and dashboard health without live OAuth keys.
 */
object DemoDataSeeder {
    val defaultCategories = listOf(
        CategoryEntity("cat_work", "Work", 0xFF405BC5),
        CategoryEntity("cat_personal", "Personal", 0xFF1B8A6B),
        CategoryEntity("cat_creator", "Creator", 0xFF7255B8),
        CategoryEntity("cat_finance", "Finance", 0xFFC66D24)
    )

    fun demoAccounts(now: Long = System.currentTimeMillis()): List<ConnectedAccountEntity> = listOf(
        ConnectedAccountEntity(
            id = "demo_acc_gmail_work",
            providerId = "gmail",
            providerUserId = "demo_g_101",
            displayName = "Rifat — Studio Mail",
            email = "studio.rifat@example.com",
            avatarUrl = null,
            categoryId = "cat_work",
            colorHex = 0xFF405BC5,
            isFavorite = true,
            isDefault = true,
            connectionStatus = ConnectionStatus.CONNECTED.name,
            isDemoData = true,
            grantedScopesCsv = "openid,profile,email,gmail.readonly",
            connectedAt = now - 14 * 86_400_000L,
            lastSyncAt = now - 12 * 60_000L
        ),
        ConnectedAccountEntity(
            id = "demo_acc_gmail_personal",
            providerId = "gmail",
            providerUserId = "demo_g_102",
            displayName = "Personal Gmail",
            email = "personal.demo@example.com",
            avatarUrl = null,
            categoryId = "cat_personal",
            colorHex = 0xFF1B8A6B,
            isFavorite = true,
            isDefault = false,
            connectionStatus = ConnectionStatus.CONNECTED.name,
            isDemoData = true,
            grantedScopesCsv = "openid,profile,email,gmail.readonly",
            connectedAt = now - 10 * 86_400_000L,
            lastSyncAt = now - 28 * 60_000L
        ),
        ConnectedAccountEntity(
            id = "demo_acc_drive",
            providerId = "drive",
            providerUserId = "demo_dr_201",
            displayName = "Client Assets Drive",
            email = "assets.demo@example.com",
            avatarUrl = null,
            categoryId = "cat_work",
            colorHex = 0xFF287FA8,
            isFavorite = false,
            isDefault = false,
            connectionStatus = ConnectionStatus.NEEDS_PERMISSION.name,
            isDemoData = true,
            grantedScopesCsv = "openid,email",
            connectedAt = now - 8 * 86_400_000L,
            lastSyncAt = now - 3 * 3_600_000L
        ),
        ConnectedAccountEntity(
            id = "demo_acc_instagram",
            providerId = "instagram",
            providerUserId = "demo_ig_301",
            displayName = "OneHub Design Lab",
            email = "@onehub.demo.lab",
            avatarUrl = null,
            categoryId = "cat_creator",
            colorHex = 0xFFB64366,
            isFavorite = false,
            isDefault = false,
            connectionStatus = ConnectionStatus.EXPIRED.name,
            isDemoData = true,
            grantedScopesCsv = "instagram_basic",
            connectedAt = now - 6 * 86_400_000L,
            lastSyncAt = now - 2 * 86_400_000L
        ),
        ConnectedAccountEntity(
            id = "demo_acc_microsoft",
            providerId = "microsoft",
            providerUserId = "demo_ms_401",
            displayName = "Billing & Invoices",
            email = "billing.demo@example.org",
            avatarUrl = null,
            categoryId = "cat_finance",
            colorHex = 0xFFC66D24,
            isFavorite = false,
            isDefault = false,
            connectionStatus = ConnectionStatus.CONNECTED.name,
            isDemoData = true,
            grantedScopesCsv = "User.Read",
            connectedAt = now - 4 * 86_400_000L,
            lastSyncAt = now - 2 * 3_600_000L
        )
    )

    fun demoEmails(now: Long = System.currentTimeMillis()): List<EmailCacheEntity> = listOf(
        EmailCacheEntity(
            id = "demo_mail_1",
            accountId = "demo_acc_gmail_work",
            senderName = "Hannah Lin",
            senderEmail = "hannah@northstar.example",
            recipientEmail = "studio.rifat@example.com",
            subject = "Q1 design tokens approved for mobile release",
            snippet = "Everything in the light and dark contrast audit passed. Sharing the final spacing sheet...",
            bodyPreview = "Hi Rifat,\n\n[Demo Sample Message]\n\nEverything in the light and dark contrast audit passed. We confirmed the 4dp spacing rhythm, rounded card radii, and accessible status badges across Android compact and tablet layouts.\n\nLet us know when you're ready to proceed with Phase 2 security verification.\n\nBest,\nHannah",
            folder = "INBOX",
            isUnread = true,
            isStarred = true,
            hasAttachment = true,
            attachmentName = "onehub_tokens_audit.pdf",
            receivedAt = now - 18 * 60_000L,
            isDemoData = true
        ),
        EmailCacheEntity(
            id = "demo_mail_2",
            accountId = "demo_acc_gmail_personal",
            senderName = "Cloud Storage Notice",
            senderEmail = "alerts@storage.example",
            recipientEmail = "personal.demo@example.com",
            subject = "Monthly privacy checkup reminder",
            snippet = "Review apps with access to your account and confirm active devices in your security panel.",
            bodyPreview = "Hello,\n\n[Demo Sample Message]\n\nThis is a sample reminder showing how personal account messages remain clearly separated from your work inbox in ONEHUB.\n\nReview third-party OAuth permissions regularly and revoke any unused connections.",
            folder = "INBOX",
            isUnread = true,
            isStarred = false,
            hasAttachment = false,
            attachmentName = null,
            receivedAt = now - 95 * 60_000L,
            isDemoData = true
        ),
        EmailCacheEntity(
            id = "demo_mail_3",
            accountId = "demo_acc_gmail_work",
            senderName = "Devon Park",
            senderEmail = "devon@mobileops.example",
            recipientEmail = "studio.rifat@example.com",
            subject = "OAuth verification checklist notes",
            snippet = "Remember to keep redirect URIs strict and avoid embedding client secrets in the APK.",
            bodyPreview = "Hey team,\n\n[Demo Sample Message]\n\nQuick checklist before submitting our Google OAuth consent screen:\n1. Use narrowest practical read scopes first.\n2. Document incremental consent for compose actions.\n3. Verify SHA-1 fingerprint for release signing.\n\nThanks,\nDevon",
            folder = "INBOX",
            isUnread = false,
            isStarred = true,
            hasAttachment = false,
            attachmentName = null,
            receivedAt = now - 5 * 3_600_000L,
            isDemoData = true
        ),
        EmailCacheEntity(
            id = "demo_mail_4",
            accountId = "demo_acc_gmail_personal",
            senderName = "Maya Patel",
            senderEmail = "maya@example.com",
            recipientEmail = "personal.demo@example.com",
            subject = "Weekend hiking trail itinerary",
            snippet = "Attached the route map and offline parking pin for Saturday morning.",
            bodyPreview = "Hi!\n\n[Demo Sample Message]\n\nLooking forward to Saturday! Meeting at the trailhead around 8:30 AM. Let me know if you need a ride.\n\nBest,\nMaya",
            folder = "INBOX",
            isUnread = false,
            isStarred = false,
            hasAttachment = true,
            attachmentName = "trail_route.gpx",
            receivedAt = now - 26 * 3_600_000L,
            isDemoData = true
        ),
        EmailCacheEntity(
            id = "demo_mail_5",
            accountId = "demo_acc_gmail_work",
            senderName = "Rifat — Studio Mail",
            senderEmail = "studio.rifat@example.com",
            recipientEmail = "security@northstar.example",
            subject = "Re: Backup exclusion rules confirmed",
            snippet = "Confirmed onehub.db and datastore preferences are excluded from Auto Backup.",
            bodyPreview = "[Demo Sample Sent Message]\n\nWe updated both backup_rules.xml and data_extraction_rules.xml to exclude local databases and preferences from cloud backup and device transfer.",
            folder = "SENT",
            isUnread = false,
            isStarred = false,
            hasAttachment = false,
            attachmentName = null,
            receivedAt = now - 2 * 86_400_000L,
            isDemoData = true
        )
    )

    fun demoNotifications(now: Long = System.currentTimeMillis()): List<NotificationEntity> = listOf(
        NotificationEntity(
            id = "demo_notif_1",
            accountId = "demo_acc_instagram",
            providerId = "instagram",
            title = "Reauthorization required (Demo)",
            message = "OneHub Design Lab session token expired in this sample scenario. Open the account to review status.",
            category = "SECURITY",
            isRead = false,
            createdAt = now - 35 * 60_000L,
            isDemoData = true
        ),
        NotificationEntity(
            id = "demo_notif_2",
            accountId = "demo_acc_drive",
            providerId = "drive",
            title = "Additional scope needed (Demo)",
            message = "Client Assets Drive requires read-only metadata consent before browsing file headers.",
            category = "ACCOUNT",
            isRead = false,
            createdAt = now - 3 * 3_600_000L,
            isDemoData = true
        ),
        NotificationEntity(
            id = "demo_notif_3",
            accountId = "demo_acc_gmail_work",
            providerId = "gmail",
            title = "Demo workspace loaded",
            message = "Sample accounts and inbox messages are stored strictly locally and never touch external servers.",
            category = "SYNC",
            isRead = true,
            createdAt = now - 6 * 3_600_000L,
            isDemoData = true
        )
    )

    fun demoActivities(now: Long = System.currentTimeMillis()): List<ActivityLogEntity> = listOf(
        ActivityLogEntity(
            id = "demo_act_1",
            accountId = "demo_acc_gmail_work",
            action = "Sample sync completed",
            detail = "Loaded isolated demo headers for Studio Mail",
            createdAt = now - 12 * 60_000L
        ),
        ActivityLogEntity(
            id = "demo_act_2",
            accountId = "demo_acc_drive",
            action = "Permission check",
            detail = "Read-only metadata scope pending user approval",
            createdAt = now - 3 * 3_600_000L
        ),
        ActivityLogEntity(
            id = "demo_act_3",
            accountId = "demo_acc_instagram",
            action = "Status flagged",
            detail = "Session expired — reconnect required when live API is configured",
            createdAt = now - 2 * 86_400_000L
        )
    )
}
