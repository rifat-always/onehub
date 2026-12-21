package com.example.features.parallel

import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import androidx.webkit.ProfileStore
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import java.util.Locale

data class AppTemplate(
    val id: String,
    val name: String,
    val shortCode: String,
    val url: String,
    val brandColorHex: Long,
    val category: String,
    val requiresSystemBrowser: Boolean = false
)

object ParallelCatalog {
    val allTemplates: List<AppTemplate> = listOf(
        AppTemplate("facebook", "Facebook", "f", "https://m.facebook.com", 0xFF1877F2, "Social"),
        AppTemplate("instagram", "Instagram", "IG", "https://www.instagram.com", 0xFFD62976, "Social"),
        AppTemplate("messenger", "Messenger", "M", "https://www.messenger.com", 0xFF0084FF, "Chat"),
        AppTemplate("whatsapp", "WhatsApp", "WA", "https://web.whatsapp.com", 0xFF25D366, "Chat"),
        AppTemplate("telegram", "Telegram", "TG", "https://web.telegram.org", 0xFF229ED9, "Chat"),
        AppTemplate("youtube", "YouTube", "YT", "https://m.youtube.com", 0xFFFF0000, "Video"),
        AppTemplate("x", "X", "X", "https://x.com", 0xFF1D9BF0, "Social"),
        AppTemplate("tiktok", "TikTok", "TT", "https://www.tiktok.com", 0xFFFE2C55, "Video"),
        AppTemplate("reddit", "Reddit", "r/", "https://www.reddit.com", 0xFFFF4500, "Social"),
        AppTemplate("linkedin", "LinkedIn", "in", "https://www.linkedin.com", 0xFF0A66C2, "Social"),
        AppTemplate("discord", "Discord", "DC", "https://discord.com/app", 0xFF5865F2, "Chat"),
        AppTemplate("outlook", "Outlook", "OL", "https://outlook.live.com", 0xFF0078D4, "Mail"),
        AppTemplate("yahoo", "Yahoo Mail", "Y!", "https://mail.yahoo.com", 0xFF720E9E, "Mail"),
        AppTemplate("gmail", "Gmail", "GM", "https://mail.google.com", 0xFFEA4335, "Google", requiresSystemBrowser = true),
        AppTemplate("google", "Google", "G", "https://myaccount.google.com", 0xFF4285F4, "Google", requiresSystemBrowser = true),
        AppTemplate("drive", "Drive", "Dr", "https://drive.google.com", 0xFF0F9D58, "Google", requiresSystemBrowser = true)
    )

    val spaceColors: List<Long> = listOf(
        0xFF405BC5,
        0xFF7255B8,
        0xFF158052,
        0xFFC66D24,
        0xFFB64366,
        0xFF287FA8
    )

    fun byId(id: String): AppTemplate? = allTemplates.firstOrNull { it.id == id }
}

object ParallelEngine {
    @Volatile
    private var cachedMultiProfileSupported: Boolean? = null

    /**
     * Returns cached multi-profile support without initializing Chromium/WebView.
     */
    fun peekMultiProfileSupported(): Boolean? = cachedMultiProfileSupported

    /**
     * Checks if the device's Android System WebView supports true isolated multi-profiles.
     * Call only when a WebView session is opening so app launch stays fast and quiet.
     */
    fun isMultiProfileSupported(): Boolean {
        cachedMultiProfileSupported?.let { return it }
        val supported = runCatching {
            WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)
        }.getOrDefault(false)
        cachedMultiProfileSupported = supported
        return supported
    }

    /**
     * Binds an isolated Chromium profile (separate cookies, storage, cache) to a WebView
     * BEFORE calling loadUrl(). Returns true if true multi-profile isolation succeeded.
     */
    fun bindIsolatedProfile(webView: WebView, profileName: String): Boolean {
        if (!isMultiProfileSupported()) return false
        return runCatching {
            val safeName = buildSafeProfileName(profileName)
            ProfileStore.getInstance().getOrCreateProfile(safeName)
            WebViewCompat.setProfile(webView, safeName)
            true
        }.getOrDefault(false)
    }

    /**
     * Flushes cookies for the active isolated profile so logins persist across restarts.
     */
    fun flushProfileCookies(profileName: String) {
        runCatching {
            if (isMultiProfileSupported()) {
                val safeName = buildSafeProfileName(profileName)
                val profile = ProfileStore.getInstance().getOrCreateProfile(safeName)
                profile.cookieManager.flush()
            } else {
                CookieManager.getInstance().flush()
            }
        }
    }

    /**
     * Deletes cookies, web storage, and cache for one specific cloned app session.
     */
    fun clearProfileSession(profileName: String, webView: WebView? = null) {
        val safeName = buildSafeProfileName(profileName)
        runCatching {
            if (isMultiProfileSupported()) {
                val store = ProfileStore.getInstance()
                val profile = store.getProfile(safeName)
                if (profile != null) {
                    profile.cookieManager.removeAllCookies(null)
                    profile.cookieManager.flush()
                    profile.webStorage.deleteAllData()
                }
            } else {
                CookieManager.getInstance().removeAllCookies(null)
                CookieManager.getInstance().flush()
                WebStorage.getInstance().deleteAllData()
            }
        }
        runCatching {
            webView?.clearCache(true)
            webView?.clearHistory()
            webView?.clearFormData()
        }
    }

    /**
     * Deletes an isolated WebView profile when a user removes a cloned app.
     */
    fun deleteProfile(profileName: String) {
        clearProfileSession(profileName, null)
        runCatching {
            if (isMultiProfileSupported()) {
                val safeName = buildSafeProfileName(profileName)
                if (safeName != "Default") {
                    ProfileStore.getInstance().deleteProfile(safeName)
                }
            }
        }
    }

    /**
     * Wipes all cloned profile sessions across the app.
     */
    fun clearAllSessions(profileNames: List<String>) {
        profileNames.distinct().forEach { clearProfileSession(it, null) }
        runCatching {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            WebStorage.getInstance().deleteAllData()
        }
    }

    fun isAllowedWebScheme(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val scheme = runCatching { Uri.parse(url).scheme?.lowercase(Locale.ROOT) }.getOrNull()
        return scheme == "https" || scheme == "http"
    }

    // Pure-Kotlin helpers (unit-testable on JVM without Robolectric)

    fun isGoogleAuthUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val lower = url.lowercase(Locale.ROOT)
        return lower.contains("://accounts.google.com") ||
            lower.contains(".google.com/signin") ||
            lower.contains(".google.com/servicelogin") ||
            lower.contains("oauth2.googleapis.com")
    }

    fun normalizeInputUrl(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null
        val lower = trimmed.lowercase(Locale.ROOT)
        if (lower.startsWith("javascript:") ||
            lower.startsWith("file:") ||
            lower.startsWith("content:") ||
            lower.startsWith("data:")
        ) {
            return null
        }
        return when {
            lower.startsWith("https://") || lower.startsWith("http://") -> trimmed
            trimmed.contains('.') && !trimmed.contains(' ') -> "https://$trimmed"
            else -> null
        }
    }

    fun buildSafeProfileName(rawId: String): String {
        val cleaned = rawId.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9_]"), "_")
            .trim('_')
            .take(40)
        return if (cleaned.isEmpty() || cleaned == "default") "space_default" else "p_$cleaned"
    }

    fun nextInstanceNumber(existingNumbers: List<Int>): Int {
        if (existingNumbers.isEmpty()) return 1
        return (existingNumbers.maxOrNull() ?: 0) + 1
    }

    fun formatShortCode(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "AP"
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.ROOT)
            else -> (parts[0].take(1) + parts[1].take(1)).uppercase(Locale.ROOT)
        }
    }
}
