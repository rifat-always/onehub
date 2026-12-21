package com.example.core.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(
        val type: ErrorType,
        val message: String,
        val cause: Throwable? = null
    ) : AppResult<Nothing>
}

enum class ErrorType {
    OFFLINE,
    PERMISSION_DENIED,
    AUTH_EXPIRED,
    PROVIDER_UNAVAILABLE,
    RATE_LIMITED,
    CONFIG_REQUIRED,
    RECOVERABLE
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val type: ErrorType = ErrorType.RECOVERABLE) : UiState<Nothing>
}

object IdentifierMasker {
    fun format(identifier: String?, hideSensitive: Boolean): String {
        if (identifier.isNullOrBlank()) return "No identifier"
        if (!hideSensitive) return identifier
        val atIndex = identifier.indexOf('@')
        if (atIndex <= 1) {
            return if (identifier.length <= 4) "••••"
            else "${identifier.take(2)}•••${identifier.takeLast(2)}"
        }
        val local = identifier.substring(0, atIndex)
        val domain = identifier.substring(atIndex)
        val visibleStart = local.take(2)
        val visibleEnd = if (local.length > 4) local.takeLast(1) else ""
        return "$visibleStart•••$visibleEnd$domain"
    }

    fun initials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "OH"
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.getDefault())
            else -> "${parts[0].first()}${parts[1].first()}".uppercase(Locale.getDefault())
        }
    }
}

object DateFormatter {
    fun relativeTime(timestampMillis: Long?, nowMillis: Long = System.currentTimeMillis()): String {
        if (timestampMillis == null) return "Never synced"
        val diff = (nowMillis - timestampMillis).coerceAtLeast(0L)
        val minute = 60_000L
        val hour = 60 * minute
        val day = 24 * hour
        return when {
            diff < minute -> "Just now"
            diff < hour -> "${diff / minute}m ago"
            diff < day -> "${diff / hour}h ago"
            diff < 2 * day -> "Yesterday"
            diff < 7 * day -> "${diff / day}d ago"
            else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestampMillis))
        }
    }

    fun shortTimeOrDate(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diff = (nowMillis - timestampMillis).coerceAtLeast(0L)
        val day = 24 * 60 * 60_000L
        return if (diff < day) {
            SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestampMillis))
        } else if (diff < 7 * day) {
            SimpleDateFormat("EEE", Locale.getDefault()).format(Date(timestampMillis))
        } else {
            SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestampMillis))
        }
    }
}
