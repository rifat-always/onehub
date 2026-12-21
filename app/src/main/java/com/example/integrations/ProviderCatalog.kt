package com.example.integrations

import com.example.domain.model.ProviderAvailability
import com.example.domain.model.ProviderCapability
import com.example.domain.model.ProviderGroup
import com.example.domain.model.ProviderInfo

/**
 * Capability-driven provider catalog matching ONEHUB specification Section 2.1.
 * Every provider explicitly declares honest capability boundaries, required scopes,
 * and setup prerequisites without simulating live API access.
 */
object ProviderCatalog {
    val allProviders: List<ProviderInfo> = listOf(
        ProviderInfo(
            providerId = "google",
            displayName = "Google",
            shortCode = "G",
            group = ProviderGroup.GOOGLE,
            summary = "Core Google identity via Credential Manager and incremental service scopes.",
            availability = ProviderAvailability.CONFIG_REQUIRED,
            officialUrl = "https://myaccount.google.com",
            brandColorHex = 0xFF4285F4,
            supportedCapabilities = listOf(ProviderCapability.CAN_AUTHENTICATE),
            requiredScopes = listOf("openid", "profile", "email"),
            setupNotes = "Requires a Google Cloud OAuth 2.0 Android client ID matching this app's package name and SHA-1 fingerprint.",
            limitations = "Signing in with Google does not grant access to Gmail, Drive, Calendar, or Contacts. Each service requires its own explicit consent."
        ),
        ProviderInfo(
            providerId = "gmail",
            displayName = "Gmail",
            shortCode = "M",
            group = ProviderGroup.EMAIL,
            summary = "Unified and per-account inbox with labels, search, and compose actions.",
            availability = ProviderAvailability.CONFIG_REQUIRED,
            officialUrl = "https://mail.google.com",
            brandColorHex = 0xFFEA4335,
            supportedCapabilities = listOf(
                ProviderCapability.CAN_AUTHENTICATE,
                ProviderCapability.CAN_READ_EMAIL,
                ProviderCapability.CAN_SEND_EMAIL
            ),
            requiredScopes = listOf(
                "https://www.googleapis.com/auth/gmail.readonly",
                "https://www.googleapis.com/auth/gmail.modify (optional, on compose/archive)"
            ),
            setupNotes = "Requires Gmail API enabled, restricted-scope OAuth verification, and approved Google sign-in credentials.",
            limitations = "Live email sync is disabled until verified OAuth credentials are configured. Demo Mode lets you preview the inbox layout locally."
        ),
        ProviderInfo(
            providerId = "drive",
            displayName = "Google Drive",
            shortCode = "Dr",
            group = ProviderGroup.GOOGLE,
            summary = "Browse authorized file metadata and documents with narrowest Drive scopes.",
            availability = ProviderAvailability.CONFIG_REQUIRED,
            officialUrl = "https://drive.google.com",
            brandColorHex = 0xFF0F9D58,
            supportedCapabilities = listOf(
                ProviderCapability.CAN_AUTHENTICATE,
                ProviderCapability.CAN_READ_FILES
            ),
            requiredScopes = listOf("https://www.googleapis.com/auth/drive.metadata.readonly"),
            setupNotes = "Requires Drive API enablement and explicit user consent separate from Gmail.",
            limitations = "Phase 5 integration. Only read-only metadata scopes are planned initially."
        ),
        ProviderInfo(
            providerId = "calendar",
            displayName = "Google Calendar",
            shortCode = "Ca",
            group = ProviderGroup.GOOGLE,
            summary = "Upcoming schedules and event summaries across authorized calendars.",
            availability = ProviderAvailability.CONFIG_REQUIRED,
            officialUrl = "https://calendar.google.com",
            brandColorHex = 0xFF4285F4,
            supportedCapabilities = listOf(
                ProviderCapability.CAN_AUTHENTICATE,
                ProviderCapability.CAN_READ_CALENDAR
            ),
            requiredScopes = listOf("https://www.googleapis.com/auth/calendar.readonly"),
            setupNotes = "Requires Calendar API enablement and separate OAuth consent.",
            limitations = "Phase 5 integration. Real-time push requires a configured notification channel."
        ),
        ProviderInfo(
            providerId = "contacts",
            displayName = "Google Contacts",
            shortCode = "Co",
            group = ProviderGroup.GOOGLE,
            summary = "Read-only contact directory via People API with explicit consent.",
            availability = ProviderAvailability.CONFIG_REQUIRED,
            officialUrl = "https://contacts.google.com",
            brandColorHex = 0xFF34A853,
            supportedCapabilities = listOf(
                ProviderCapability.CAN_AUTHENTICATE,
                ProviderCapability.CAN_READ_CONTACTS
            ),
            requiredScopes = listOf("https://www.googleapis.com/auth/contacts.readonly"),
            setupNotes = "Requires People API enablement and OAuth consent screen review.",
            limitations = "Phase 5 integration. Contact writes are excluded by default for safety."
        ),
        ProviderInfo(
            providerId = "tasks",
            displayName = "Google Tasks",
            shortCode = "Tk",
            group = ProviderGroup.GOOGLE,
            summary = "View and organize authorized Google Tasks lists.",
            availability = ProviderAvailability.CONFIG_REQUIRED,
            officialUrl = "https://tasks.google.com",
            brandColorHex = 0xFF287FA8,
            supportedCapabilities = listOf(
                ProviderCapability.CAN_AUTHENTICATE,
                ProviderCapability.CAN_READ_TASKS
            ),
            requiredScopes = listOf("https://www.googleapis.com/auth/tasks.readonly"),
            setupNotes = "Requires Google Tasks API enablement and incremental OAuth consent.",
            limitations = "Phase 5 integration."
        ),
        ProviderInfo(
            providerId = "youtube",
            displayName = "YouTube",
            shortCode = "YT",
            group = ProviderGroup.SOCIAL,
            summary = "Supported YouTube Data API channel stats, playlists, and subscriptions.",
            availability = ProviderAvailability.LIMITED_API,
            officialUrl = "https://www.youtube.com",
            brandColorHex = 0xFFE53935,
            supportedCapabilities = listOf(
                ProviderCapability.CAN_AUTHENTICATE,
                ProviderCapability.CAN_READ_CHANNELS
            ),
            requiredScopes = listOf("https://www.googleapis.com/auth/youtube.readonly"),
            setupNotes = "Requires YouTube Data API v3 quota allocation and OAuth verification.",
            limitations = "Only official API capabilities are supported. No video downloading or scraping."
        ),
        ProviderInfo(
            providerId = "facebook",
            displayName = "Facebook",
            shortCode = "fb",
            group = ProviderGroup.SOCIAL,
            summary = "Eligible Page metadata, Page management, and permitted insights via Meta API.",
            availability = ProviderAvailability.REVIEW_REQUIRED,
            officialUrl = "https://www.facebook.com",
            brandColorHex = 0xFF1877F2,
            supportedCapabilities = listOf(
                ProviderCapability.CAN_AUTHENTICATE,
                ProviderCapability.CAN_MANAGE_PAGES,
                ProviderCapability.CAN_READ_INSIGHTS
            ),
            requiredScopes = listOf("pages_show_list", "pages_read_engagement"),
            setupNotes = "Requires Meta Developer app configuration, confidential server-side token exchange, and Meta App Review.",
            limitations = "Unrestricted personal profile access and private Messenger inbox reading are not supported by Meta APIs."
        ),
        ProviderInfo(
            providerId = "instagram",
            displayName = "Instagram",
            shortCode = "IG",
            group = ProviderGroup.SOCIAL,
            summary = "Professional account insights and media publishing where approved by Meta.",
            availability = ProviderAvailability.REVIEW_REQUIRED,
            officialUrl = "https://www.instagram.com",
            brandColorHex = 0xFFC13584,
            supportedCapabilities = listOf(
                ProviderCapability.CAN_AUTHENTICATE,
                ProviderCapability.CAN_READ_INSIGHTS,
                ProviderCapability.CAN_PUBLISH_MEDIA
            ),
            requiredScopes = listOf("instagram_basic", "instagram_manage_insights"),
            setupNotes = "Requires an eligible Instagram Business or Creator account linked to a Meta app.",
            limitations = "Personal Instagram accounts are not supported by the official Graph API. No private DM scraping."
        ),
        ProviderInfo(
            providerId = "microsoft",
            displayName = "Microsoft",
            shortCode = "MS",
            group = ProviderGroup.EMAIL,
            summary = "Outlook mail, OneDrive, and Calendar through Microsoft Graph API.",
            availability = ProviderAvailability.CONFIG_REQUIRED,
            officialUrl = "https://account.microsoft.com",
            brandColorHex = 0xFF0078D4,
            supportedCapabilities = listOf(
                ProviderCapability.CAN_AUTHENTICATE,
                ProviderCapability.CAN_READ_EMAIL,
                ProviderCapability.CAN_SEND_EMAIL,
                ProviderCapability.CAN_READ_FILES,
                ProviderCapability.CAN_READ_CALENDAR
            ),
            requiredScopes = listOf("User.Read", "Mail.Read (incremental)"),
            setupNotes = "Requires Azure App Registration with redirect URI and PKCE configured.",
            limitations = "Phase 5 integration. Not yet connected in this build."
        ),
        ProviderInfo(
            providerId = "yahoo",
            displayName = "Yahoo",
            shortCode = "Y!",
            group = ProviderGroup.EMAIL,
            summary = "Yahoo identity and Mail access through approved OAuth configuration.",
            availability = ProviderAvailability.CONFIG_REQUIRED,
            officialUrl = "https://login.yahoo.com",
            brandColorHex = 0xFF720E9E,
            supportedCapabilities = listOf(
                ProviderCapability.CAN_AUTHENTICATE,
                ProviderCapability.CAN_READ_EMAIL
            ),
            requiredScopes = listOf("openid", "mail-r (requires Yahoo approval)"),
            setupNotes = "Requires Yahoo Developer client registration and server-side confidential exchange where required.",
            limitations = "Phase 5 integration. Live mail sync depends on Yahoo API approval."
        )
    )

    private val byId = allProviders.associateBy { it.providerId }

    fun getById(providerId: String): ProviderInfo? = byId[providerId]
}
