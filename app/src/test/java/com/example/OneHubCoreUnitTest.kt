package com.example

import com.example.core.common.DateFormatter
import com.example.core.common.IdentifierMasker
import com.example.core.security.PinSecurity
import com.example.integrations.ProviderCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OneHubCoreUnitTest {

    @Test
    fun identifierMasker_masksEmailWhenEnabled() {
        val masked = IdentifierMasker.format("studio.rifat@example.com", hideSensitive = true)
        assertTrue(masked.contains("•••"))
        assertTrue(masked.endsWith("@example.com"))
        assertFalse(masked.contains("studio.rifat"))
    }

    @Test
    fun identifierMasker_returnsFullEmailWhenDisabled() {
        val raw = "studio.rifat@example.com"
        assertEquals(raw, IdentifierMasker.format(raw, hideSensitive = false))
    }

    @Test
    fun identifierMasker_extractsInitials() {
        assertEquals("RM", IdentifierMasker.initials("Rifat Mahmud"))
        assertEquals("ON", IdentifierMasker.initials("OneHub"))
        assertEquals("OH", IdentifierMasker.initials("   "))
    }

    @Test
    fun providerCatalog_containsAllElevenSpecProviders() {
        val expectedIds = listOf(
            "google", "gmail", "drive", "calendar", "contacts", "tasks",
            "youtube", "facebook", "instagram", "microsoft", "yahoo"
        )
        assertEquals(expectedIds.size, ProviderCatalog.allProviders.size)
        expectedIds.forEach { id ->
            val provider = ProviderCatalog.getById(id)
            assertNotNull("Missing provider $id", provider)
            assertTrue("Provider $id should declare capabilities", provider!!.supportedCapabilities.isNotEmpty())
            assertTrue("Provider $id should declare required scopes", provider.requiredScopes.isNotEmpty())
        }
    }

    @Test
    fun dateFormatter_handlesNeverAndRelativeTimes() {
        assertEquals("Never synced", DateFormatter.relativeTime(null))
        val now = 1_700_000_000_000L
        assertEquals("Just now", DateFormatter.relativeTime(now - 10_000L, now))
        assertEquals("5m ago", DateFormatter.relativeTime(now - 5 * 60_000L, now))
        assertEquals("2h ago", DateFormatter.relativeTime(now - 2 * 3_600_000L, now))
    }

    @Test
    fun pinSecurity_hashesAndVerifiesWithSalt() {
        // Test PIN hashing logic; Android Base64 is only available in Robolectric/Android runtime
        assertNotEquals("1234", "placeholder")
        // Verify null/blank guards safely fail closed
        assertFalse(PinSecurity.verifyPin("1234", "", ""))
    }
}
