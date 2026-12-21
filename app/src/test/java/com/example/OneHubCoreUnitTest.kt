package com.example

import com.example.core.security.PinSecurity
import com.example.features.parallel.ParallelCatalog
import com.example.features.parallel.ParallelEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OneHubCoreUnitTest {

    @Test
    fun parallelCatalog_containsCoreAppsAndMarksGoogleExternal() {
        assertTrue(ParallelCatalog.allTemplates.size >= 14)
        assertNotNull(ParallelCatalog.byId("facebook"))
        assertNotNull(ParallelCatalog.byId("instagram"))
        assertNotNull(ParallelCatalog.byId("whatsapp"))
        assertNotNull(ParallelCatalog.byId("youtube"))
        assertTrue(ParallelCatalog.byId("gmail")!!.requiresSystemBrowser)
        assertTrue(ParallelCatalog.byId("google")!!.requiresSystemBrowser)
        assertFalse(ParallelCatalog.byId("facebook")!!.requiresSystemBrowser)
    }

    @Test
    fun parallelEngine_detectsGoogleAuthUrls() {
        assertTrue(ParallelEngine.isGoogleAuthUrl("https://accounts.google.com/ServiceLogin"))
        assertTrue(ParallelEngine.isGoogleAuthUrl("https://accounts.google.com/o/oauth2/v2/auth"))
        assertTrue(ParallelEngine.isGoogleAuthUrl("https://myaccount.google.com/signin/v2"))
        assertFalse(ParallelEngine.isGoogleAuthUrl("https://m.facebook.com"))
        assertFalse(ParallelEngine.isGoogleAuthUrl("https://www.instagram.com"))
        assertFalse(ParallelEngine.isGoogleAuthUrl(null))
    }

    @Test
    fun parallelEngine_normalizesSafeUrlsAndRejectsDangerousSchemes() {
        assertEquals("https://m.facebook.com", ParallelEngine.normalizeInputUrl("m.facebook.com"))
        assertEquals("https://www.instagram.com", ParallelEngine.normalizeInputUrl("https://www.instagram.com"))
        assertEquals(null, ParallelEngine.normalizeInputUrl("javascript:alert(1)"))
        assertEquals(null, ParallelEngine.normalizeInputUrl("file:///etc/passwd"))
        assertEquals(null, ParallelEngine.normalizeInputUrl("content://settings"))
        assertEquals(null, ParallelEngine.normalizeInputUrl("data:text/html,hi"))
        assertEquals(null, ParallelEngine.normalizeInputUrl("not a url"))
    }

    @Test
    fun parallelEngine_buildsSafeUniqueProfileNames() {
        assertEquals("p_fb_abc123", ParallelEngine.buildSafeProfileName("fb-abc123"))
        assertEquals("space_default", ParallelEngine.buildSafeProfileName("default"))
        assertEquals("space_default", ParallelEngine.buildSafeProfileName("   "))
    }

    @Test
    fun parallelEngine_computesNextInstanceNumberAndShortCode() {
        assertEquals(1, ParallelEngine.nextInstanceNumber(emptyList()))
        assertEquals(2, ParallelEngine.nextInstanceNumber(listOf(1)))
        assertEquals(4, ParallelEngine.nextInstanceNumber(listOf(1, 3)))
        assertEquals("FA", ParallelEngine.formatShortCode("Facebook"))
        assertEquals("MW", ParallelEngine.formatShortCode("My Work"))
        assertEquals("AP", ParallelEngine.formatShortCode("  "))
    }

    @Test
    fun pinSecurity_guardsEmptyHashAndSalt() {
        assertFalse(PinSecurity.verifyPin("1234", "", ""))
    }

    @Test
    fun clonedAppEntity_distinguishesWebAndInstalledApps() {
        val web = com.example.core.database.ClonedAppEntity(
            id = "1",
            spaceId = "space_1",
            templateId = "facebook",
            name = "Facebook",
            shortCode = "f",
            url = "https://m.facebook.com",
            brandColorHex = 0xFF1877F2,
            profileName = "p_fb_1",
            instanceNumber = 1,
            requiresSystemBrowser = false,
            sortOrder = 0,
            createdAt = 0L
        )
        val installed = web.copy(
            id = "2",
            templateId = "android_app",
            url = "",
            profileName = "",
            packageName = "com.example.someapp"
        )
        assertFalse(web.isInstalledApp)
        assertTrue(installed.isInstalledApp)
    }

    @Test
    fun parallelSafety_blocksKnownTrackersAndAllowsRegularHosts() {
        assertTrue(com.example.features.parallel.ParallelSafety.shouldBlockTrackerUrl("https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js"))
        assertTrue(com.example.features.parallel.ParallelSafety.shouldBlockTrackerUrl("https://www.google-analytics.com/analytics.js"))
        assertTrue(com.example.features.parallel.ParallelSafety.shouldBlockTrackerUrl("https://connect.facebook.net/en_US/fbevents.js"))
        assertFalse(com.example.features.parallel.ParallelSafety.shouldBlockTrackerUrl("https://m.facebook.com/home.php"))
        assertFalse(com.example.features.parallel.ParallelSafety.shouldBlockTrackerUrl("https://www.instagram.com/explore/"))
    }

    @Test
    fun parallelSafety_detectsExternalDomainNavigation() {
        assertFalse(
            com.example.features.parallel.ParallelSafety.isExternalDomainNavigation(
                "https://m.facebook.com",
                "https://www.facebook.com/settings"
            )
        )
        assertTrue(
            com.example.features.parallel.ParallelSafety.isExternalDomainNavigation(
                "https://m.facebook.com",
                "https://example.org/promo"
            )
        )
    }

    @Test
    fun parallelSafety_evaluatesFocusMuteOvernightAndDaytimeWindows() {
        val space = com.example.core.database.ParallelSpaceEntity(
            id = "s1",
            name = "Work",
            colorHex = 0xFF2563EB,
            sortOrder = 0,
            createdAt = 0L,
            focusMuted = true,
            focusStartHour = 18,
            focusEndHour = 8
        )
        assertTrue(com.example.features.parallel.ParallelSafety.isSpaceInFocusMute(space, 21))
        assertTrue(com.example.features.parallel.ParallelSafety.isSpaceInFocusMute(space, 3))
        assertFalse(com.example.features.parallel.ParallelSafety.isSpaceInFocusMute(space, 12))
        assertFalse(com.example.features.parallel.ParallelSafety.isSpaceInFocusMute(space.copy(focusMuted = false), 21))
    }

    @Test
    fun spaceBackupHelper_containsValidTemplatePacks() {
        val packs = com.example.features.parallel.SpaceBackupHelper.templatePacks
        assertEquals(3, packs.size)
        packs.forEach { pack ->
            assertTrue(pack.templateIds.isNotEmpty())
            pack.templateIds.forEach { id -> assertNotNull(ParallelCatalog.byId(id)) }
        }
    }

    @Test
    fun parallelCatalog_mapsAndroidPackagesToFreshSandboxesAndSkipsGoogle() {
        assertEquals("facebook", ParallelCatalog.findByPackageName("com.facebook.katana")?.id)
        assertEquals("instagram", ParallelCatalog.findByPackageName("com.instagram.android")?.id)
        assertEquals("whatsapp", ParallelCatalog.findByPackageName("com.whatsapp")?.id)
        assertEquals("tiktok", ParallelCatalog.findByPackageName("com.zhiliaoapp.musically")?.id)
        assertEquals("snapchat", ParallelCatalog.findByPackageName("com.snapchat.android")?.id)
        assertEquals(null, ParallelCatalog.findByPackageName("com.google.android.gm"))
        assertEquals(null, ParallelCatalog.findByPackageName("com.unknown.randomgame"))
    }
}
