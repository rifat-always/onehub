package com.example.features.parallel

import com.example.core.database.ClonedAppEntity
import com.example.core.database.ParallelSpaceEntity
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class SpaceTemplatePack(
    val id: String,
    val title: String,
    val subtitle: String,
    val spaceName: String,
    val colorHex: Long,
    val templateIds: List<String>
)

data class BackupPayload(
    val spaces: List<ParallelSpaceEntity>,
    val apps: List<ClonedAppEntity>
)

object SpaceBackupHelper {
    val templatePacks: List<SpaceTemplatePack> = listOf(
        SpaceTemplatePack(
            id = "freelancer",
            title = "Freelancer Pack",
            subtitle = "LinkedIn, Outlook, Discord & X",
            spaceName = "Freelance",
            colorHex = 0xFF2563EB,
            templateIds = listOf("linkedin", "outlook", "discord", "x")
        ),
        SpaceTemplatePack(
            id = "social_dual",
            title = "Social Dual",
            subtitle = "Facebook, Instagram, Messenger & TikTok",
            spaceName = "Social Alt",
            colorHex = 0xFFDB2777,
            templateIds = listOf("facebook", "instagram", "messenger", "tiktok")
        ),
        SpaceTemplatePack(
            id = "ecommerce",
            title = "E-Commerce",
            subtitle = "WhatsApp, Telegram, Facebook & Instagram",
            spaceName = "Shop",
            colorHex = 0xFF059669,
            templateIds = listOf("whatsapp", "telegram", "facebook", "instagram")
        )
    )

    /**
     * Exports spaces and clone definitions (NO cookies, passwords, or PIN hashes).
     */
    fun exportToJson(spaces: List<ParallelSpaceEntity>, apps: List<ClonedAppEntity>): String {
        val root = JSONObject()
        root.put("format", "onehub_backup")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val spacesArr = JSONArray()
        spaces.forEach { s ->
            spacesArr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("colorHex", s.colorHex)
                    put("sortOrder", s.sortOrder)
                    put("isHidden", s.isHidden)
                    put("isLocked", s.isLocked)
                    put("focusMuted", s.focusMuted)
                    put("focusStartHour", s.focusStartHour)
                    put("focusEndHour", s.focusEndHour)
                }
            )
        }
        root.put("spaces", spacesArr)

        val appsArr = JSONArray()
        apps.forEach { a ->
            appsArr.put(
                JSONObject().apply {
                    put("spaceId", a.spaceId)
                    put("templateId", a.templateId)
                    put("name", a.name)
                    put("shortCode", a.shortCode)
                    put("url", a.url)
                    put("brandColorHex", a.brandColorHex)
                    put("instanceNumber", a.instanceNumber)
                    put("requiresSystemBrowser", a.requiresSystemBrowser)
                    put("sortOrder", a.sortOrder)
                    put("packageName", a.packageName ?: JSONObject.NULL)
                    put("customBadge", a.customBadge ?: JSONObject.NULL)
                    put("isLocked", a.isLocked)
                    put("desktopMode", a.desktopMode)
                    put("forceDark", a.forceDark)
                    put("textZoom", a.textZoom)
                }
            )
        }
        root.put("apps", appsArr)
        return root.toString(2)
    }

    /**
     * Parses a ONEHUB JSON backup into fresh entities with safe remapped IDs & isolated profiles.
     */
    fun importFromJson(rawJson: String): BackupPayload? {
        return runCatching {
            val root = JSONObject(rawJson)
            if (root.optString("format") != "onehub_backup") return null
            val now = System.currentTimeMillis()
            val spaceIdMap = mutableMapOf<String, String>()
            val spaces = mutableListOf<ParallelSpaceEntity>()
            val spacesArr = root.optJSONArray("spaces") ?: JSONArray()
            for (i in 0 until spacesArr.length()) {
                val o = spacesArr.getJSONObject(i)
                val oldId = o.optString("id")
                val newId = "space_${UUID.randomUUID().toString().take(8)}"
                if (oldId.isNotBlank()) spaceIdMap[oldId] = newId
                val name = o.optString("name").trim().ifEmpty { "Imported Space ${i + 1}" }
                spaces.add(
                    ParallelSpaceEntity(
                        id = newId,
                        name = name,
                        colorHex = o.optLong("colorHex", ParallelCatalog.spaceColors[i % ParallelCatalog.spaceColors.size]),
                        sortOrder = o.optInt("sortOrder", i),
                        createdAt = now + i,
                        isHidden = o.optBoolean("isHidden", false),
                        isLocked = o.optBoolean("isLocked", false),
                        focusMuted = o.optBoolean("focusMuted", false),
                        focusStartHour = o.optInt("focusStartHour", 18).coerceIn(0, 23),
                        focusEndHour = o.optInt("focusEndHour", 8).coerceIn(0, 23)
                    )
                )
            }
            if (spaces.isEmpty()) return null

            val apps = mutableListOf<ClonedAppEntity>()
            val appsArr = root.optJSONArray("apps") ?: JSONArray()
            for (i in 0 until appsArr.length()) {
                val o = appsArr.getJSONObject(i)
                val mappedSpaceId = spaceIdMap[o.optString("spaceId")] ?: spaces.first().id
                val pkg = if (o.isNull("packageName")) null else o.optString("packageName").takeIf { it.isNotBlank() }
                val rawUrl = o.optString("url")
                val safeUrl = if (pkg != null) "" else (ParallelEngine.normalizeInputUrl(rawUrl) ?: continue)
                val id = UUID.randomUUID().toString()
                val templateId = o.optString("templateId", if (pkg != null) "android_app" else "custom")
                val name = o.optString("name").trim().ifEmpty { "App" }
                apps.add(
                    ClonedAppEntity(
                        id = id,
                        spaceId = mappedSpaceId,
                        templateId = templateId,
                        name = name,
                        shortCode = o.optString("shortCode").ifBlank { ParallelEngine.formatShortCode(name) },
                        url = safeUrl,
                        brandColorHex = o.optLong("brandColorHex", 0xFF405BC5),
                        profileName = if (pkg != null) "" else ParallelEngine.buildSafeProfileName("${templateId}_${id.take(12)}"),
                        instanceNumber = o.optInt("instanceNumber", 1).coerceAtLeast(1),
                        requiresSystemBrowser = if (pkg != null) false else (o.optBoolean("requiresSystemBrowser", false) || ParallelEngine.isGoogleAuthUrl(safeUrl)),
                        sortOrder = o.optInt("sortOrder", i),
                        createdAt = now + i,
                        packageName = pkg,
                        isLocked = o.optBoolean("isLocked", false),
                        customBadge = if (o.isNull("customBadge")) null else o.optString("customBadge").take(10).takeIf { it.isNotBlank() },
                        desktopMode = o.optBoolean("desktopMode", false),
                        forceDark = o.optBoolean("forceDark", false),
                        textZoom = o.optInt("textZoom", 100).coerceIn(75, 150)
                    )
                )
            }
            BackupPayload(spaces = spaces, apps = apps)
        }.getOrNull()
    }
}
