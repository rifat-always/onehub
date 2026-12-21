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
    val requiresSystemBrowser: Boolean = false,
    val packageNames: List<String> = emptyList()
)

object ParallelCatalog {
    val allTemplates: List<AppTemplate> = listOf(
        AppTemplate(
            "facebook", "Facebook", "f", "https://m.facebook.com", 0xFF1877F2, "Social",
            packageNames = listOf("com.facebook.katana", "com.facebook.lite")
        ),
        AppTemplate(
            "instagram", "Instagram", "IG", "https://www.instagram.com", 0xFFD62976, "Social",
            packageNames = listOf("com.instagram.android", "com.instagram.lite")
        ),
        AppTemplate(
            "messenger", "Messenger", "M", "https://www.messenger.com", 0xFF0084FF, "Chat",
            packageNames = listOf("com.facebook.orca", "com.facebook.mlite")
        ),
        AppTemplate(
            "whatsapp", "WhatsApp", "WA", "https://web.whatsapp.com", 0xFF25D366, "Chat",
            packageNames = listOf("com.whatsapp", "com.whatsapp.w4b")
        ),
        AppTemplate(
            "telegram", "Telegram", "TG", "https://web.telegram.org", 0xFF229ED9, "Chat",
            packageNames = listOf("org.telegram.messenger", "org.telegram.messenger.web", "org.thunderdog.challegram")
        ),
        AppTemplate(
            "youtube", "YouTube", "YT", "https://m.youtube.com", 0xFFFF0000, "Video",
            packageNames = listOf("com.google.android.youtube")
        ),
        AppTemplate(
            "x", "X", "X", "https://x.com", 0xFF1D9BF0, "Social",
            packageNames = listOf("com.twitter.android")
        ),
        AppTemplate(
            "tiktok", "TikTok", "TT", "https://www.tiktok.com", 0xFFFE2C55, "Video",
            packageNames = listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")
        ),
        AppTemplate(
            "snapchat", "Snapchat", "SC", "https://web.snapchat.com", 0xFFF5C400, "Social",
            packageNames = listOf("com.snapchat.android")
        ),
        AppTemplate(
            "threads", "Threads", "@", "https://www.threads.net", 0xFF111827, "Social",
            packageNames = listOf("com.instagram.barcelona")
        ),
        AppTemplate(
            "reddit", "Reddit", "r/", "https://www.reddit.com", 0xFFFF4500, "Social",
            packageNames = listOf("com.reddit.frontpage")
        ),
        AppTemplate(
            "linkedin", "LinkedIn", "in", "https://www.linkedin.com", 0xFF0A66C2, "Social",
            packageNames = listOf("com.linkedin.android")
        ),
        AppTemplate(
            "discord", "Discord", "DC", "https://discord.com/app", 0xFF5865F2, "Chat",
            packageNames = listOf("com.discord")
        ),
        AppTemplate(
            "pinterest", "Pinterest", "P", "https://www.pinterest.com", 0xFFE60023, "Social",
            packageNames = listOf("com.pinterest")
        ),
        AppTemplate(
            "spotify", "Spotify", "SP", "https://open.spotify.com", 0xFF1DB954, "Media",
            packageNames = listOf("com.spotify.music")
        ),
        AppTemplate(
            "twitch", "Twitch", "TW", "https://m.twitch.tv", 0xFF9146FF, "Video",
            packageNames = listOf("tv.twitch.android.app")
        ),
        AppTemplate(
            "outlook", "Outlook", "OL", "https://outlook.live.com", 0xFF0078D4, "Mail",
            packageNames = listOf("com.microsoft.office.outlook")
        ),
        AppTemplate(
            "yahoo", "Yahoo Mail", "Y!", "https://mail.yahoo.com", 0xFF720E9E, "Mail",
            packageNames = listOf("com.yahoo.mobile.client.android.mail")
        ),
        AppTemplate(
            "slack", "Slack", "SL", "https://app.slack.com", 0xFF4A154B, "Work",
            packageNames = listOf("com.Slack")
        ),
        AppTemplate(
            "teams", "Teams", "TM", "https://teams.microsoft.com", 0xFF6264A7, "Work",
            packageNames = listOf("com.microsoft.teams")
        ),
        AppTemplate(
            "github", "GitHub", "GH", "https://github.com", 0xFF24292E, "Work",
            packageNames = listOf("com.github.android")
        ),
        AppTemplate(
            "notion", "Notion", "N", "https://www.notion.so", 0xFF191919, "Work",
            packageNames = listOf("notion.id")
        ),
        AppTemplate(
            "chatgpt", "ChatGPT", "AI", "https://chatgpt.com", 0xFF10A37F, "Work",
            packageNames = listOf("com.openai.chatgpt")
        ),
        AppTemplate(
            "amazon", "Amazon", "a", "https://www.amazon.com", 0xFFFF9900, "Shop",
            packageNames = listOf("com.amazon.mShop.android.shopping")
        ),
        AppTemplate(
            "aliexpress", "AliExpress", "AE", "https://m.aliexpress.com", 0xFFE62E04, "Shop",
            packageNames = listOf("com.alibaba.aliexpresshd")
        ),
        AppTemplate(
            "daraz", "Daraz", "DZ", "https://www.daraz.com.bd", 0xFFF85606, "Shop",
            packageNames = listOf("com.daraz.android")
        ),
        AppTemplate(
            "ebay", "eBay", "eB", "https://www.ebay.com", 0xFF0064D2, "Shop",
            packageNames = listOf("com.ebay.mobile")
        ),
        AppTemplate(
            "paypal", "PayPal", "PP", "https://www.paypal.com", 0xFF003087, "Finance",
            packageNames = listOf("com.paypal.android.p2pmobile")
        ),
        AppTemplate(
            "canva", "Canva", "CV", "https://www.canva.com", 0xFF00C4CC, "Work",
            packageNames = listOf("com.canva.editor")
        ),
        AppTemplate(
            "gmail", "Gmail", "GM", "https://mail.google.com", 0xFFEA4335, "Google",
            requiresSystemBrowser = true,
            packageNames = listOf("com.google.android.gm")
        ),
        AppTemplate(
            "google", "Google", "G", "https://myaccount.google.com", 0xFF4285F4, "Google",
            requiresSystemBrowser = true
        ),
        AppTemplate(
            "drive", "Drive", "Dr", "https://drive.google.com", 0xFF0F9D58, "Google",
            requiresSystemBrowser = true,
            packageNames = listOf("com.google.android.apps.docs")
        )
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

    /**
     * Maps an installed Android package name to a matching isolated web sandbox template,
     * allowing users to launch a 100% fresh sandboxed account instead of opening the main app.
     */
    fun findByPackageName(packageName: String?): AppTemplate? {
        if (packageName.isNullOrBlank()) return null
        val lower = packageName.lowercase(Locale.ROOT)
        return allTemplates.firstOrNull { template ->
            !template.requiresSystemBrowser &&
                template.packageNames.any { it.lowercase(Locale.ROOT) == lower }
        }
    }
}

object ParallelEngine {
    @Volatile
    private var cachedMultiProfileSupported: Boolean? = null

    fun peekMultiProfileSupported(): Boolean? = cachedMultiProfileSupported

    fun isMultiProfileSupported(): Boolean {
        cachedMultiProfileSupported?.let { return it }
        val supported = runCatching {
            WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)
        }.getOrDefault(false)
        cachedMultiProfileSupported = supported
        return supported
    }

    fun bindIsolatedProfile(webView: WebView, profileName: String): Boolean {
        if (!isMultiProfileSupported()) return false
        return runCatching {
            val safeName = buildSafeProfileName(profileName)
            ProfileStore.getInstance().getOrCreateProfile(safeName)
            WebViewCompat.setProfile(webView, safeName)
            true
        }.getOrDefault(false)
    }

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
