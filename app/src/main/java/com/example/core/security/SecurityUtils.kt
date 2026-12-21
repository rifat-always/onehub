package com.example.core.security

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Security helper for salted PIN hashing (never stores plaintext PINs)
 * and safe external official URL launching.
 */
object PinSecurity {
    private const val SALT_BYTES = 16

    fun generateSalt(): String {
        val bytes = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val combined = "$salt:$pin".toByteArray(Charsets.UTF_8)
        var result = digest.digest(combined)
        // Multiple rounds for basic local key-stretching without external dependencies
        repeat(1000) {
            digest.reset()
            result = digest.digest(result + combined)
        }
        return Base64.encodeToString(result, Base64.NO_WRAP)
    }

    fun verifyPin(pin: String, expectedHash: String, salt: String): Boolean {
        if (expectedHash.isBlank() || salt.isBlank()) return false
        val actual = hashPin(pin, salt)
        return MessageDigest.isEqual(
            actual.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }
}

object SafeExternalLauncher {
    fun openOfficialSite(context: Context, url: String): Boolean {
        return runCatching {
            val uri = Uri.parse(url)
            if (uri.scheme != "https" && uri.scheme != "http") return false
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
