# ONEHUB --- Android UI/UX & Production Architecture Specification

**Product:** ONEHUB\
**Tagline:** All Your Accounts. One Place.\
**Platform:** Native Android\
**Primary language:** Kotlin\
**UI:** Jetpack Compose + Material 3\
**Architecture:** Clean Architecture + MVVM\
**Integration strategy:** Official APIs + approved browser flows +
supported account switching\
**Theme:** Premium Light + Dark\
**Backend approach:** Local-first; optional minimal secure backend only
where a provider requires server-side OAuth/token exchange.

------------------------------------------------------------------------

# 1. Product Vision

ONEHUB is a unified personal account hub. It helps users organize
multiple accounts from supported services and access their permitted
features from one native Android application.

The app should feel like a polished, trustworthy Android product---not a
generic dashboard template or a WebView wrapper.

## Core product principles

1.  One place to organize many accounts.
2.  Clear separation between accounts and their data.
3.  Official authentication and APIs wherever available.
4.  Honest capability boundaries for every provider.
5.  Privacy-first, local-first design.
6.  Premium, consistent, accessible native UI.
7.  Modular integrations that can be added independently.

## Important platform limitations

-   Do not promise full access to every feature of Google, Facebook,
    Instagram, Microsoft, or Yahoo.
-   Each provider exposes different APIs, permissions, account types,
    and review requirements.
-   Gmail, Drive, Calendar, Contacts, and other Google services require
    their own appropriate scopes.
-   Meta API access is subject to product eligibility, permissions, and
    app review. Instagram API capabilities are primarily intended for
    eligible professional accounts; do not claim unrestricted
    personal-account access.
-   Google OAuth must use approved external/system authentication flows,
    not an embedded WebView.
-   WebView must never be used to bypass provider restrictions, scrape
    private data, intercept passwords, or extract authentication
    cookies.
-   If a provider requires confidential server-side OAuth exchange, use
    a minimal secure backend. Never embed confidential client secrets in
    the APK.
-   If an integration is not configured or approved, show a clear "Not
    configured" or "Unavailable" state instead of simulating success.

------------------------------------------------------------------------

# 2. Product Scope

## 2.1 Initial provider catalog

Design the provider system to support:

-   Google
-   Gmail
-   Google Drive
-   Google Calendar
-   Google Contacts
-   Google Tasks
-   YouTube (only supported API capabilities)
-   Facebook
-   Instagram
-   Microsoft
-   Yahoo

Provider availability must be capability-driven. A provider may support
authentication but not every feature shown in the app.

## 2.2 Account management

Users should be able to:

-   Connect multiple accounts from the same provider, subject to
    provider limits.
-   View all connected accounts.
-   View provider and account identity.
-   Rename an account locally.
-   Assign a category and custom color.
-   Mark an account as favorite.
-   Set a default account.
-   See connection and permission status.
-   See last successful sync time.
-   Reauthorize an expired or revoked connection.
-   Disconnect an account and remove its local data.
-   Open a supported provider destination in an approved browser flow.

Do not impose an arbitrary hardcoded account limit. Handle provider
limits, device resources, and API quotas gracefully.

## 2.3 Unified workspace

The Home dashboard summarizes connected services, account health, unread
email counts where authorized, supported notifications, favorites, and
recent activity.

Every item must identify its source account. Never merge data in a way
that hides which account owns it.

## 2.4 Gmail

When Gmail API credentials, scopes, and verification are configured,
support:

-   Unified inbox across connected Gmail accounts.
-   Per-account inbox.
-   Pagination.
-   Unread and starred views.
-   Sent, Drafts, Archive, Spam, and Trash where supported by the API.
-   Message detail.
-   Compose, reply, reply-all, and forward.
-   Mark read/unread.
-   Star/unstar.
-   Archive.
-   Labels.
-   Search.
-   Attachment metadata and safe attachment handling.

Requirements:

-   Keep `accountId` attached to every cached message.
-   Show a visible source-account avatar/name on each message.
-   Use the narrowest practical OAuth scopes.
-   Request additional scopes only when the user activates a feature
    that needs them.
-   Avoid downloading message bodies and attachments unnecessarily.
-   Respect API quotas, pagination, and rate limits.
-   Handle revoked permissions and expired tokens.
-   Never use mock email content as if it were real account data.

## 2.5 Other Google services

Create separate modules and permission flows for Drive, Calendar,
Contacts, Tasks, and YouTube.

Only implement features supported by current official APIs and the
permissions granted by the user. Do not assume one Google consent grants
access to every Google service.

## 2.6 Social integrations

### Facebook

Implement only currently supported, permission-approved features, such
as eligible Page information, Page management, insights, and other
available Page capabilities.

Do not promise unrestricted personal-profile access or private message
access.

### Instagram

Implement only eligible professional-account features and capabilities
allowed by the current official API, permissions, and review status.

Do not promise full personal Instagram access.

### Unsupported features

When a feature is unavailable, show: - What is unavailable. - Why it is
unavailable, if known. - Whether a provider permission or account type
is required. - A safe "Open official app/site" option where appropriate.

## 2.7 Browser module

A browser module may provide:

-   URL navigation.
-   Back/forward/refresh.
-   Tabs.
-   Bookmarks.
-   History.
-   Download handling.
-   Clear browsing data.
-   External browser handoff.
-   Per-site session controls where appropriate.

Security requirements:

-   Use Custom Tabs or the system browser for OAuth when required.
-   Do not use embedded WebView for Google OAuth.
-   Do not intercept credentials or authentication callbacks outside the
    documented flow.
-   Do not extract cookies or tokens from provider websites.
-   Keep browser cookies separate from API tokens.
-   Apply safe WebView settings and allow only intended navigation
    schemes/domains where feasible.

------------------------------------------------------------------------

# 3. Information Architecture & Navigation

Use five primary bottom-navigation destinations:

1.  **Home** --- overview, quick actions, account health.
2.  **Accounts** --- connected accounts, providers, categories,
    favorites.
3.  **Inbox** --- unified email experience, initially Gmail.
4.  **Explore** --- provider catalog and available integrations.
5.  **Settings** --- appearance, security, privacy, sync, about.

Use nested navigation for detailed screens. Preserve scroll position and
relevant state when switching top-level destinations.

## Screen inventory

### Onboarding and access

-   Splash
-   Welcome / onboarding
-   Privacy and permissions explanation
-   App lock setup
-   PIN entry
-   Biometric prompt

### Home

-   Home dashboard
-   Account summary
-   Recent accounts
-   Favorites
-   Connection health
-   Recent activity
-   Quick actions

### Accounts

-   All accounts
-   Provider filter
-   Category filter
-   Add account
-   Provider connection instructions
-   Account details
-   Edit account label/category
-   Permission details
-   Reconnect
-   Disconnect confirmation

### Inbox

-   Unified inbox
-   Account-specific inbox
-   Search
-   Filter and sort
-   Message details
-   Compose
-   Reply / forward
-   Attachment preview/download
-   Labels and folders

### Explore

-   Provider directory
-   Provider details
-   Available capabilities
-   Required permissions
-   Connect flow
-   Setup-required state

### Browser

-   Browser home
-   Tab overview
-   Browser tab
-   Bookmarks
-   History
-   Downloads
-   Site privacy controls

### Notifications

-   Unified notification center
-   Notification details
-   Source account details

### Settings

-   Appearance
-   Security and app lock
-   Privacy and data
-   Synchronization
-   Notifications
-   Connected services
-   Storage and cache
-   About
-   Open-source licenses
-   Privacy policy

------------------------------------------------------------------------

# 4. Premium UI/UX Design System

## 4.1 Visual direction

Create an original design language inspired by high-quality productivity
and finance apps, without copying any specific product.

Design keywords:

-   Premium minimalism
-   Calm and confident
-   Refined typography
-   Strong visual hierarchy
-   Generous spacing
-   Subtle depth
-   Restrained gradients
-   Consistent iconography
-   Clear account identity
-   Native Android interactions

Avoid: - Generic AI-generated dashboard layouts. - Excessive
glassmorphism. - Excessive gradients. - Too many colorful cards. - Dense
screens. - Unnecessary decorative charts. - Giant headings that waste
space. - Emoji as primary UI icons. - Inconsistent corner radii and
spacing.

## 4.2 Color tokens

Use centralized theme tokens. These are starting values; maintain
accessible contrast and refine after implementation.

### Dark theme

-   Background: `#0B1020`
-   Surface: `#141C2E`
-   Elevated surface: `#1A2438`
-   Primary: `#8EA7FF`
-   Secondary: `#B6A0FF`
-   Accent: `#75C8E8`
-   Main text: `#F4F6FC`
-   Secondary text: `#A7B1C5`
-   Divider: `#29344A`
-   Success: accessible green token
-   Warning: accessible amber token
-   Error: accessible red token

### Light theme

-   Background: `#F6F7FB`
-   Surface: `#FFFFFF`
-   Elevated surface: `#FFFFFF`
-   Primary: `#405BC5`
-   Secondary: `#7255B8`
-   Accent: `#287FA8`
-   Main text: `#172033`
-   Secondary text: `#68738A`
-   Divider: `#E5E9F1`

Use semantic colors for success, warning, error, and information. Do not
communicate state by color alone.

## 4.3 Typography

Use a consistent modern type system based on Roboto or a bundled,
properly licensed font such as Inter.

Define tokens for: - Display - Screen title - Section title - Card
title - Body - Supporting text - Caption - Button label

Respect Android font scaling and accessibility settings.

## 4.4 Spacing and shape

Use a consistent 4dp spacing scale.

Suggested spacing: - Screen horizontal padding: 20dp - Section spacing:
24dp - Card internal padding: 16dp - Compact row spacing: 12dp - Large
section spacing: 28dp

Suggested shapes: - Small controls: 10dp - Standard cards: 16dp -
Feature cards: 20dp - Sheets/dialogs: 24dp

Use consistent touch targets, preferably at least 48dp.

## 4.5 Components

Build reusable Compose components:

-   `OneHubTopBar`
-   `OneHubBottomBar`
-   `AccountAvatar`
-   `ProviderIcon`
-   `AccountCard`
-   `CompactAccountRow`
-   `ConnectionStatusBadge`
-   `SectionHeader`
-   `PrimaryButton`
-   `SecondaryButton`
-   `SearchField`
-   `FilterChip`
-   `EmptyState`
-   `ErrorState`
-   `LoadingState`
-   `PermissionExplanationCard`
-   `SyncStatusIndicator`
-   `AccountSwitcherSheet`
-   `ConfirmDisconnectDialog`

All components must support light and dark themes.

## 4.6 Home dashboard layout

Recommended order:

1.  Top app bar with ONEHUB identity, search, notification shortcut, and
    profile/settings shortcut.
2.  Greeting and concise dashboard title.
3.  Connected account overview.
4.  Quick action row.
5.  Favorites.
6.  Recent accounts.
7.  Account health and sync summary.
8.  Recent activity.

Do not show empty statistics as fabricated zeroes if the data has not
loaded. Use skeleton/loading or a clear unavailable state.

## 4.7 Account card design

Each account card should show: - Provider icon. - Account avatar if
available. - Display name. - Masked or concise account identifier. -
Category. - Connection state. - Favorite action. - Overflow menu.

Avoid showing full sensitive email addresses in public-facing surfaces
unless needed. Provide a privacy setting to hide sensitive account
identifiers.

## 4.8 Inbox design

Unified inbox requirements: - Clear account identity on every message. -
Sender and subject hierarchy. - Read/unread state. - Time and attachment
indicator. - Search and filters. - Account filter. - Loading, empty,
offline, and error states. - Message detail with accessible actions.

Do not make the inbox visually crowded. Keep the source account easy to
identify.

## 4.9 Motion and feedback

Use restrained native motion: - Short transitions between
destinations. - Subtle card press feedback. - Smooth bottom sheets. -
Loading indicators for real operations. - Success feedback only after a
confirmed operation. - Clear progress and retry affordances.

Respect reduced-motion/accessibility settings where practical.

------------------------------------------------------------------------

# 5. Production Architecture

Use Clean Architecture with feature-oriented packages and MVVM.

## 5.1 Layers

### Presentation

-   Compose screens
-   UI components
-   ViewModels
-   UI state
-   Navigation

### Domain

-   Business models
-   Repository interfaces
-   Use cases
-   Provider capability rules

### Data

-   Repository implementations
-   Room database
-   DataStore
-   API clients
-   DTO mapping
-   Cache policies

### Integrations

-   Provider-specific authentication
-   Provider API clients
-   Permission mapping
-   Token refresh/revocation
-   Capability reporting

### Core

-   Security
-   Networking
-   Database
-   Logging
-   Error model
-   Design system
-   Common utilities

## 5.2 Recommended stack

-   Kotlin
-   Jetpack Compose
-   Material 3
-   MVVM
-   Clean Architecture
-   Navigation Compose
-   Hilt
-   Room
-   DataStore
-   Android Keystore
-   WorkManager
-   Retrofit
-   OkHttp
-   Kotlin Serialization
-   Coil
-   Credential Manager
-   Chrome Custom Tabs
-   Android WebView for permitted non-OAuth browsing
-   JUnit
-   Compose UI Testing

Use stable, mutually compatible versions. Do not invent dependency
versions. Verify current compatibility before adding dependencies.

## 5.3 Provider abstraction

Create a provider-neutral integration contract. Each provider should
report its supported capabilities and required permissions.

Conceptual interface:

``` kotlin
interface AccountProvider {
    val providerId: String
    val displayName: String

    suspend fun getCapabilities(): ProviderCapabilities
    suspend fun connect(): Result<ProviderAccount>
    suspend fun refresh(accountId: String): Result<Unit>
    suspend fun disconnect(accountId: String): Result<Unit>
}
```

Use provider-specific implementations. Do not force every provider to
implement unsupported operations.

Represent capabilities explicitly, for example: - `CAN_READ_EMAIL` -
`CAN_SEND_EMAIL` - `CAN_READ_FILES` - `CAN_READ_CALENDAR` -
`CAN_MANAGE_PAGES` - `CAN_READ_INSIGHTS` - `CAN_PUBLISH_MEDIA`

The actual capability list must be determined by provider, account type,
granted scopes, and app approval.

## 5.4 Account identity and isolation

Every connected account must have a stable internal UUID and provider
identity.

All account-owned records must carry the internal account ID.

Never use an email address alone as a unique account key.

Prevent cross-account leakage in: - Email cache - Search results -
Notifications - Attachments - Sync jobs - Browser metadata - Activity
history

------------------------------------------------------------------------

# 6. Local Data Architecture

Use Room for structured local data and DataStore for simple preferences.

Suggested tables:

-   `connected_accounts`
-   `provider_configs`
-   `account_permissions`
-   `secure_token_references`
-   `email_cache`
-   `email_labels`
-   `notifications`
-   `favorites`
-   `categories`
-   `browser_metadata`
-   `activity_logs`
-   `sync_state`

Example account model:

``` kotlin
data class ConnectedAccount(
    val id: String,
    val providerId: String,
    val providerUserId: String,
    val displayName: String,
    val email: String?,
    val avatarUrl: String?,
    val categoryId: String?,
    val isFavorite: Boolean,
    val connectionStatus: ConnectionStatus,
    val connectedAt: Long,
    val lastSyncAt: Long?
)

enum class ConnectionStatus {
    CONNECTED,
    EXPIRED,
    NEEDS_PERMISSION,
    DISCONNECTED,
    ERROR
}
```

Do not store raw access or refresh tokens in this entity.

Store token material using an appropriate secure design backed by
Android Keystore. Evaluate the security properties of the selected
encrypted database and token-storage approach. Do not assume that merely
encrypting a database automatically protects every backup, log, memory,
or export path.

Implement: - Database migrations. - Account-specific deletion. - Cache
expiration. - Export controls. - Backup exclusions for secrets. -
Clear-cache controls. - Safe handling of attachments and temporary
files.

------------------------------------------------------------------------

# 7. Authentication and Security

## 7.1 Authentication rules

-   Use official provider authentication.
-   Use Credential Manager for supported Google sign-in flows.
-   Use OAuth authorization code flow with PKCE where supported.
-   Validate OAuth `state`.
-   Use registered redirect URIs.
-   Use the narrowest necessary scopes.
-   Request incremental permissions when needed.
-   Handle token expiry and revocation.
-   Never ask users to enter provider passwords into ONEHUB.
-   Never embed confidential OAuth client secrets in the APK.

If secure server-side token exchange is required, define a minimal
backend with strict authentication, rate limiting, secret management,
and data minimization.

## 7.2 App lock

Support: - Optional PIN. - Biometric unlock. - Configurable auto-lock
timeout. - Lock on returning to foreground. - Recovery and reset flow
that does not pretend to recover a forgotten PIN without a valid
recovery mechanism.

## 7.3 Privacy controls

Users should be able to: - View connected providers. - View granted
permissions. - Revoke/disconnect accounts. - Clear cached data. - Clear
browser data. - Disable optional notifications. - Choose whether
sensitive account identifiers are shown. - Read a clear privacy policy.

Never log tokens, passwords, message bodies, or sensitive account
content.

------------------------------------------------------------------------

# 8. Synchronization and Notifications

Use WorkManager for appropriate deferrable background work.

Implement: - Per-account sync state. - Backoff and retry. - API
rate-limit handling. - Pagination. - Incremental sync where supported. -
Cancellation. - Offline state. - Deduplication. - Last successful sync
time.

Do not promise real-time updates if a provider does not offer an
appropriate push mechanism.

Notifications must identify the provider and source account without
exposing sensitive message content on the lock screen by default.

------------------------------------------------------------------------

# 9. Error and State Design

Every feature must include:

-   Initial state.
-   Loading state.
-   Success state.
-   Empty state.
-   Offline state.
-   Permission denied state.
-   Authentication expired state.
-   Provider unavailable state.
-   Rate-limited state.
-   Recoverable error state.
-   Fatal configuration state.

Use plain-language error messages and a relevant next action.

Do not show a success message until the operation has actually
succeeded.

------------------------------------------------------------------------

# 10. Suggested Project Structure

``` text
ONEHUB/
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/onehub/app/
│           ├── MainActivity.kt
│           ├── core/
│           │   ├── common/
│           │   ├── database/
│           │   ├── designsystem/
│           │   ├── navigation/
│           │   ├── network/
│           │   └── security/
│           ├── domain/
│           │   ├── model/
│           │   ├── repository/
│           │   └── usecase/
│           ├── data/
│           │   ├── local/
│           │   ├── remote/
│           │   ├── repository/
│           │   └── token/
│           ├── integrations/
│           │   ├── google/
│           │   ├── gmail/
│           │   ├── drive/
│           │   ├── calendar/
│           │   ├── contacts/
│           │   ├── facebook/
│           │   ├── instagram/
│           │   ├── microsoft/
│           │   └── yahoo/
│           └── features/
│               ├── onboarding/
│               ├── dashboard/
│               ├── accounts/
│               ├── inbox/
│               ├── email_detail/
│               ├── compose/
│               ├── explore/
│               ├── browser/
│               ├── notifications/
│               ├── security/
│               └── settings/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

Adjust package boundaries as the project grows. Keep features modular
and avoid a monolithic `MainActivity` or giant source files.

------------------------------------------------------------------------

# 11. Development Roadmap

## Phase 1 --- Native foundation and visual quality

-   Create the Android project.
-   Configure Kotlin and Compose.
-   Build the complete design system.
-   Implement navigation.
-   Implement onboarding.
-   Implement Home, Accounts, Explore, and Settings UI.
-   Add Room and DataStore.
-   Add light/dark/system themes.
-   Add realistic loading, empty, and error states.
-   Add local-only sample mode clearly labeled as demo data.

**Exit criteria:** The app builds and navigates correctly. All Phase 1
screens have polished layouts and responsive states. No dead buttons.

## Phase 2 --- Account management and security

-   Provider catalog.
-   Account records.
-   Multiple accounts per provider.
-   Categories and favorites.
-   Account detail and switching.
-   App lock.
-   Secure token-storage foundation.
-   Disconnect and data cleanup.

**Exit criteria:** Account management persists correctly and account
data is isolated.

## Phase 3 --- Google and Gmail

-   Configure Google project and OAuth clients.
-   Implement supported Google authentication.
-   Add Gmail scopes incrementally.
-   Connect multiple Gmail accounts.
-   Implement unified and per-account inbox.
-   Implement message detail and supported email actions.
-   Add pagination and quota-aware sync.

**Exit criteria:** Real test accounts work with approved credentials; no
fake success or fabricated email content.

## Phase 4 --- Social integrations

-   Configure Meta app.
-   Implement eligible Facebook features.
-   Implement eligible Instagram professional-account features.
-   Handle permissions and app review requirements.
-   Show unsupported capabilities honestly.

**Exit criteria:** Only verified, permission-approved features are
exposed as functional.

## Phase 5 --- Extended integrations

-   Drive.
-   Calendar.
-   Contacts.
-   Tasks.
-   YouTube.
-   Microsoft.
-   Yahoo.
-   Browser module.

Implement each integration independently and only after confirming its
current official API support.

## Phase 6 --- Production readiness

-   Unit and UI tests.
-   Security review.
-   Privacy policy.
-   OAuth verification.
-   API quota handling.
-   Performance profiling.
-   Accessibility checks.
-   Release signing and build documentation.

------------------------------------------------------------------------

# 12. Testing Requirements

Test at minimum:

-   Multiple accounts from one provider.
-   Same provider with different identities.
-   Account switching.
-   Account deletion.
-   Token expiry.
-   Token revocation.
-   Permission denial.
-   OAuth cancellation.
-   Offline behavior.
-   API quota errors.
-   Pagination.
-   Database migration.
-   Cache cleanup.
-   Cross-account data isolation.
-   Browser/API session separation.
-   App lock.
-   Biometric unavailable state.
-   Light and dark themes.
-   Large font sizes.
-   Rotation and process recreation where supported.
-   Navigation state restoration.

Never use production account credentials in automated tests.

------------------------------------------------------------------------

# 13. Definition of Done

A phase is complete only when:

1.  The project compiles.
2.  Navigation works.
3.  The feature has real behavior or an explicitly labeled
    unavailable/configuration state.
4.  Loading, empty, error, and success states are implemented.
5.  Account data remains isolated.
6.  Sensitive data is not logged.
7.  Relevant tests pass.
8.  Existing functionality has not regressed.
9.  UI is consistent in light and dark themes.
10. Setup requirements are documented.

------------------------------------------------------------------------

# 14. Instructions for the AI Development Agent

You are responsible for building the actual native Android project
described in this document.

Before writing code: 1. Read this entire specification. 2. Inspect the
current project and available files. 3. Identify the development
environment's actual capabilities. 4. Identify missing API credentials
and provider approvals. 5. Create a phased implementation plan.

Then:

-   Build Phase 1 first.
-   Validate the build.
-   Continue phase by phase.
-   Keep source files organized.
-   Use real, compatible dependencies.
-   Never invent API credentials.
-   Never claim unavailable provider features are implemented.
-   Do not replace native functionality with a generic WebView.
-   Do not silently remove existing working functionality.
-   Document any feature blocked by external API approval.

If the environment cannot compile or package a native Android APK,
clearly state that limitation and provide the complete Android Studio
project and exact build instructions. Do not claim an APK was generated
unless it actually was.

**Start with Phase 1: build the premium ONEHUB native Android
foundation, design system, navigation, local database, and complete
UI.**
