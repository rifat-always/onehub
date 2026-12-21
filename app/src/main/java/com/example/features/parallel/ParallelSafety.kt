package com.example.features.parallel

import com.example.core.database.ParallelSpaceEntity
import java.net.URI
import java.util.Locale

object ParallelSafety {
    private val blockedDomainSuffixes = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "analytics.google.com",
        "google-analytics.com",
        "googletagmanager.com",
        "pagead2.googlesyndication.com",
        "taboola.com",
        "outbrain.com",
        "criteo.com",
        "criteo.net",
        "adsrvr.org",
        "adnxs.com",
        "scorecardresearch.com",
        "quantserve.com",
        "mixpanel.com",
        "hotjar.com",
        "segment.io",
        "pubmatic.com",
        "rubiconproject.com",
        "openx.net",
        "casalemedia.com",
        "moatads.com",
        "adroll.com",
        "amazon-adsystem.com",
        "app-measurement.com"
    )

    private val blockedPathHints = listOf(
        "connect.facebook.net/en_us/fbevents.js",
        "facebook.com/tr?",
        "facebook.com/tr/",
        "bat.bing.com/bat.js"
    )

    fun extractHost(url: String?): String? {
        if (url.isNullOrBlank()) return null
        return runCatching {
            URI(url).host?.lowercase(Locale.ROOT)?.removePrefix("www.")
        }.getOrNull()
    }

    /**
     * Returns true if the URL belongs to a known ad or tracker domain.
     * Pure-Kotlin so it can be unit tested directly on the JVM.
     */
    fun shouldBlockTrackerUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val lower = url.lowercase(Locale.ROOT)
        if (blockedPathHints.any { lower.contains(it) }) return true
        val host = extractHost(lower) ?: return false
        return blockedDomainSuffixes.any { suffix ->
            host == suffix || host.endsWith(".$suffix")
        }
    }

    /**
     * Extracts a lightweight registrable domain (e.g., "m.facebook.com" -> "facebook.com")
     * so normal subdomain switches inside an app do not trigger Link Guard.
     */
    fun registrableDomain(url: String?): String? {
        val host = extractHost(url) ?: return null
        val parts = host.split('.').filter { it.isNotBlank() }
        return if (parts.size >= 2) {
            parts.takeLast(2).joinToString(".")
        } else {
            host
        }
    }

    fun isExternalDomainNavigation(appBaseUrl: String, targetUrl: String): Boolean {
        val baseDomain = registrableDomain(appBaseUrl) ?: return false
        val targetDomain = registrableDomain(targetUrl) ?: return false
        return baseDomain != targetDomain
    }

    /**
     * Evaluates whether a space is currently in quiet Focus Mode.
     */
    fun isSpaceInFocusMute(space: ParallelSpaceEntity, currentHourOfDay: Int): Boolean {
        if (!space.focusMuted) return false
        val start = space.focusStartHour.coerceIn(0, 23)
        val end = space.focusEndHour.coerceIn(0, 23)
        val hour = currentHourOfDay.coerceIn(0, 23)
        return when {
            start == end -> true // Always muted when enabled with equal hours
            start < end -> hour in start until end
            else -> hour >= start || hour < end // Overnight window (e.g. 18 -> 8)
        }
    }

    const val DESKTOP_USER_AGENT =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
}
