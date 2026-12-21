package com.example.features.parallel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.database.ClonedAppEntity
import com.example.core.database.ParallelDao
import com.example.core.database.ParallelSpaceEntity
import com.example.core.datastore.OneHubPreferencesManager
import com.example.domain.model.AutoLockTimeout
import com.example.domain.model.HomeLayoutMode
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class ParallelUiState(
    val isLoading: Boolean = true,
    val spaces: List<ParallelSpaceEntity> = emptyList(),
    val clonedApps: List<ClonedAppEntity> = emptyList(),
    val selectedSpaceId: String = "all",
    val vaultUnlocked: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val multiProfileSupported: Boolean? = null
) {
    val hiddenSpacesCount: Int get() = spaces.count { it.isHidden }

    val displayedSpaces: List<ParallelSpaceEntity>
        get() = if (vaultUnlocked) spaces else spaces.filterNot { it.isHidden }

    private val hiddenSpaceIds: Set<String>
        get() = if (vaultUnlocked) emptySet() else spaces.filter { it.isHidden }.map { it.id }.toSet()

    val availableApps: List<ClonedAppEntity>
        get() = clonedApps.filterNot { it.spaceId in hiddenSpaceIds }

    val visibleApps: List<ClonedAppEntity>
        get() = if (selectedSpaceId == "all") {
            availableApps
        } else {
            availableApps.filter { it.spaceId == selectedSpaceId }
        }

    val recentApps: List<ClonedAppEntity>
        get() = availableApps
            .filter { it.lastOpenedAt != null }
            .sortedByDescending { it.lastOpenedAt }
            .take(6)

    fun spaceFor(spaceId: String): ParallelSpaceEntity? = spaces.firstOrNull { it.id == spaceId }
}

class ParallelViewModel(
    private val parallelDao: ParallelDao,
    private val preferencesManager: OneHubPreferencesManager
) : ViewModel() {

    private val _selectedSpaceId = MutableStateFlow("all")
    private val _vaultUnlocked = MutableStateFlow(false)
    private val _isAppLocked = MutableStateFlow(false)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private var backgroundedAt: Long? = null
    private var initialLockEvaluated = false

    val uiState: StateFlow<ParallelUiState> = combine(
        parallelDao.observeSpaces(),
        parallelDao.observeClonedApps(),
        _selectedSpaceId,
        _vaultUnlocked,
        preferencesManager.preferences
    ) { spaces, apps, selectedSpaceId, vaultUnlocked, prefs ->
        if (!initialLockEvaluated) {
            initialLockEvaluated = true
            if (prefs.appLockEnabled && prefs.appLockPinHash.isNotBlank()) {
                _isAppLocked.value = true
            }
        }
        val effectiveSpaces = if (vaultUnlocked) spaces else spaces.filterNot { it.isHidden }
        val effectiveSelected = if (selectedSpaceId != "all" && effectiveSpaces.none { it.id == selectedSpaceId }) {
            "all"
        } else {
            selectedSpaceId
        }
        ParallelUiState(
            isLoading = false,
            spaces = spaces,
            clonedApps = apps,
            selectedSpaceId = effectiveSelected,
            vaultUnlocked = vaultUnlocked,
            preferences = prefs,
            multiProfileSupported = ParallelEngine.peekMultiProfileSupported()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ParallelUiState())

    init {
        viewModelScope.launch {
            seedDefaultsIfEmpty()
        }
    }

    private suspend fun seedDefaultsIfEmpty() {
        if (parallelDao.countSpaces() > 0) return
        val now = System.currentTimeMillis()
        val space1 = ParallelSpaceEntity(
            id = "space_1",
            name = "Space 1",
            colorHex = 0xFF405BC5,
            sortOrder = 0,
            createdAt = now
        )
        val space2 = ParallelSpaceEntity(
            id = "space_2",
            name = "Space 2",
            colorHex = 0xFF7255B8,
            sortOrder = 1,
            createdAt = now + 1
        )
        parallelDao.insertSpace(space1)
        parallelDao.insertSpace(space2)

        val starterApps = listOf(
            createEntity("space_1", ParallelCatalog.byId("facebook")!!, 1, 0, now),
            createEntity("space_1", ParallelCatalog.byId("instagram")!!, 1, 1, now + 1),
            createEntity("space_1", ParallelCatalog.byId("youtube")!!, 1, 2, now + 2),
            createEntity("space_1", ParallelCatalog.byId("outlook")!!, 1, 3, now + 3),
            createEntity("space_1", ParallelCatalog.byId("yahoo")!!, 1, 4, now + 4),
            createEntity("space_2", ParallelCatalog.byId("facebook")!!, 2, 0, now + 5),
            createEntity("space_2", ParallelCatalog.byId("instagram")!!, 2, 1, now + 6)
        )
        parallelDao.insertClonedApps(starterApps)
    }

    private fun createEntity(
        spaceId: String,
        template: AppTemplate,
        instanceNumber: Int,
        sortOrder: Int,
        createdAt: Long
    ): ClonedAppEntity {
        val id = UUID.randomUUID().toString()
        val label = if (instanceNumber > 1) "${template.name} $instanceNumber" else template.name
        return ClonedAppEntity(
            id = id,
            spaceId = spaceId,
            templateId = template.id,
            name = label,
            shortCode = template.shortCode,
            url = template.url,
            brandColorHex = template.brandColorHex,
            profileName = ParallelEngine.buildSafeProfileName("${template.id}_${id.take(12)}"),
            instanceNumber = instanceNumber,
            requiresSystemBrowser = template.requiresSystemBrowser,
            sortOrder = sortOrder,
            createdAt = createdAt
        )
    }

    fun selectSpace(spaceId: String) {
        _selectedSpaceId.value = spaceId
    }

    fun setVaultUnlocked(unlocked: Boolean) {
        _vaultUnlocked.value = unlocked
        if (!unlocked) {
            val selected = uiState.value.spaceFor(_selectedSpaceId.value)
            if (selected?.isHidden == true) {
                _selectedSpaceId.value = "all"
            }
        }
        notify(if (unlocked) "Vault unlocked" else "Vault hidden")
    }

    fun createSpace(name: String, colorHex: Long, isHidden: Boolean = false, isLocked: Boolean = false) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val spaces = uiState.value.spaces
            val id = "space_${UUID.randomUUID().toString().take(8)}"
            parallelDao.insertSpace(
                ParallelSpaceEntity(
                    id = id,
                    name = trimmed,
                    colorHex = colorHex,
                    sortOrder = spaces.size,
                    createdAt = System.currentTimeMillis(),
                    isHidden = isHidden,
                    isLocked = isLocked
                )
            )
            if (isHidden) {
                _vaultUnlocked.value = true
            }
            _selectedSpaceId.value = id
            notify(if (isHidden) "Created hidden vault $trimmed" else "Created $trimmed")
        }
    }

    fun applySpaceTemplate(pack: SpaceTemplatePack) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val id = "space_${UUID.randomUUID().toString().take(8)}"
            val sortOrder = uiState.value.spaces.size
            parallelDao.insertSpace(
                ParallelSpaceEntity(
                    id = id,
                    name = pack.spaceName,
                    colorHex = pack.colorHex,
                    sortOrder = sortOrder,
                    createdAt = now
                )
            )
            val apps = pack.templateIds.mapIndexedNotNull { idx, tid ->
                val template = ParallelCatalog.byId(tid) ?: return@mapIndexedNotNull null
                val existing = uiState.value.clonedApps.filter { it.templateId == tid }
                val nextNum = ParallelEngine.nextInstanceNumber(existing.map { it.instanceNumber })
                createEntity(id, template, nextNum, idx, now + idx)
            }
            parallelDao.insertClonedApps(apps)
            _selectedSpaceId.value = id
            notify("Created ${pack.spaceName} (${apps.size} clones)")
        }
    }

    fun updateSpaceSettings(
        spaceId: String,
        newName: String,
        colorHex: Long,
        isHidden: Boolean,
        isLocked: Boolean,
        focusMuted: Boolean,
        focusStartHour: Int,
        focusEndHour: Int
    ) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            parallelDao.updateSpaceSettings(
                id = spaceId,
                name = trimmed,
                colorHex = colorHex,
                isHidden = isHidden,
                isLocked = isLocked,
                focusMuted = focusMuted,
                focusStartHour = focusStartHour.coerceIn(0, 23),
                focusEndHour = focusEndHour.coerceIn(0, 23)
            )
            if (isHidden && !_vaultUnlocked.value && _selectedSpaceId.value == spaceId) {
                _selectedSpaceId.value = "all"
            }
            notify("Updated $trimmed")
        }
    }

    fun toggleSpaceFocusMute(space: ParallelSpaceEntity) {
        viewModelScope.launch {
            val next = !space.focusMuted
            parallelDao.setSpaceFocusMuted(space.id, next)
            notify(if (next) "Focus mute on for ${space.name}" else "Focus mute off for ${space.name}")
        }
    }

    fun deleteSpace(spaceId: String) {
        viewModelScope.launch {
            if (uiState.value.spaces.size <= 1) {
                notify("Keep at least one space")
                return@launch
            }
            val appsToDelete = parallelDao.getAppsInSpace(spaceId)
            appsToDelete.forEach {
                ParallelEngine.deleteProfile(it.profileName)
                CustomIconHelper.deleteCustomIcon(it.customIconPath)
            }
            parallelDao.deleteAppsInSpace(spaceId)
            parallelDao.deleteSpace(spaceId)
            if (_selectedSpaceId.value == spaceId) {
                _selectedSpaceId.value = "all"
            }
            notify("Space removed")
        }
    }

    fun addCloneFromTemplate(template: AppTemplate, targetSpaceId: String? = null) {
        viewModelScope.launch {
            val spaceId = targetSpaceId
                ?: _selectedSpaceId.value.takeIf { it != "all" }
                ?: uiState.value.displayedSpaces.firstOrNull()?.id
                ?: uiState.value.spaces.firstOrNull()?.id
                ?: return@launch

            val existing = uiState.value.clonedApps.filter { it.templateId == template.id }
            val nextNum = ParallelEngine.nextInstanceNumber(existing.map { it.instanceNumber })
            val sortOrder = uiState.value.clonedApps.count { it.spaceId == spaceId }
            val entity = createEntity(spaceId, template, nextNum, sortOrder, System.currentTimeMillis())
            parallelDao.insertClonedApp(entity)
            notify("Added ${entity.name}")
        }
    }

    fun addCustomClone(name: String, rawUrl: String, colorHex: Long, targetSpaceId: String? = null) {
        val trimmedName = name.trim()
        val normalizedUrl = ParallelEngine.normalizeInputUrl(rawUrl)
        if (trimmedName.isEmpty() || normalizedUrl == null) {
            notify("Enter a valid app name and https:// URL")
            return
        }
        viewModelScope.launch {
            val spaceId = targetSpaceId
                ?: _selectedSpaceId.value.takeIf { it != "all" }
                ?: uiState.value.displayedSpaces.firstOrNull()?.id
                ?: uiState.value.spaces.firstOrNull()?.id
                ?: return@launch
            val id = UUID.randomUUID().toString()
            val isGoogle = ParallelEngine.isGoogleAuthUrl(normalizedUrl)
            val entity = ClonedAppEntity(
                id = id,
                spaceId = spaceId,
                templateId = "custom",
                name = trimmedName,
                shortCode = ParallelEngine.formatShortCode(trimmedName),
                url = normalizedUrl,
                brandColorHex = colorHex,
                profileName = ParallelEngine.buildSafeProfileName("custom_${id.take(12)}"),
                instanceNumber = 1,
                requiresSystemBrowser = isGoogle,
                sortOrder = uiState.value.clonedApps.count { it.spaceId == spaceId },
                createdAt = System.currentTimeMillis()
            )
            parallelDao.insertClonedApp(entity)
            notify("Added $trimmedName")
        }
    }

    fun addInstalledApp(item: InstalledAppItem, targetSpaceId: String? = null) {
        viewModelScope.launch {
            val spaceId = targetSpaceId
                ?: _selectedSpaceId.value.takeIf { it != "all" }
                ?: uiState.value.displayedSpaces.firstOrNull()?.id
                ?: uiState.value.spaces.firstOrNull()?.id
                ?: return@launch

            val duplicate = uiState.value.clonedApps.any {
                it.spaceId == spaceId &&
                    it.packageName == item.packageName &&
                    it.userSerial == item.userSerial
            }
            if (duplicate) {
                notify("${item.label} is already in this space")
                return@launch
            }

            val id = UUID.randomUUID().toString()
            val entity = ClonedAppEntity(
                id = id,
                spaceId = spaceId,
                templateId = "android_app",
                name = if (item.isWorkProfile) "${item.label} (Work)" else item.label,
                shortCode = ParallelEngine.formatShortCode(item.label),
                url = "",
                brandColorHex = 0xFF3DDC84,
                profileName = "",
                instanceNumber = 1,
                requiresSystemBrowser = false,
                sortOrder = uiState.value.clonedApps.count { it.spaceId == spaceId },
                createdAt = System.currentTimeMillis(),
                packageName = item.packageName,
                userSerial = item.userSerial
            )
            parallelDao.insertClonedApp(entity)
            notify("Added ${entity.name}")
        }
    }

    fun cloneExistingApp(app: ClonedAppEntity) {
        if (app.isInstalledApp) {
            notify("Use Android Work Profile / Dual Apps for a second native copy.")
            return
        }
        viewModelScope.launch {
            val template = ParallelCatalog.byId(app.templateId)
            if (template != null) {
                addCloneFromTemplate(template, app.spaceId)
            } else {
                val existingSame = uiState.value.clonedApps.filter { it.url == app.url }
                val nextNum = ParallelEngine.nextInstanceNumber(existingSame.map { it.instanceNumber })
                val id = UUID.randomUUID().toString()
                val copy = app.copy(
                    id = id,
                    name = "${app.name.replace(Regex("\\s+\\d+$"), "")} $nextNum",
                    profileName = ParallelEngine.buildSafeProfileName("clone_${id.take(12)}"),
                    instanceNumber = nextNum,
                    createdAt = System.currentTimeMillis(),
                    lastOpenedAt = null
                )
                parallelDao.insertClonedApp(copy)
                notify("Cloned ${copy.name}")
            }
        }
    }

    fun updateAppAppearance(
        app: ClonedAppEntity,
        newName: String,
        brandColorHex: Long,
        customBadge: String?,
        customIconPath: String?,
        isLocked: Boolean
    ) {
        val trimmedName = newName.trim()
        if (trimmedName.isEmpty()) return
        val cleanedBadge = customBadge?.trim()?.take(10)?.takeIf { it.isNotEmpty() }
        val shortCode = if (app.templateId == "custom" || app.templateId == "android_app") {
            ParallelEngine.formatShortCode(trimmedName)
        } else {
            app.shortCode
        }
        viewModelScope.launch {
            if (app.customIconPath != null && app.customIconPath != customIconPath) {
                CustomIconHelper.deleteCustomIcon(app.customIconPath)
            }
            parallelDao.updateClonedAppAppearance(
                id = app.id,
                name = trimmedName,
                shortCode = shortCode,
                brandColorHex = brandColorHex,
                customBadge = cleanedBadge,
                customIconPath = customIconPath,
                isLocked = isLocked
            )
            notify("Saved $trimmedName")
        }
    }

    fun updateAppWebPrefs(appId: String, desktopMode: Boolean, forceDark: Boolean, textZoom: Int) {
        viewModelScope.launch {
            parallelDao.updateClonedAppWebPrefs(
                id = appId,
                desktopMode = desktopMode,
                forceDark = forceDark,
                textZoom = textZoom.coerceIn(75, 150)
            )
        }
    }

    fun setAppEphemeralSandbox(app: ClonedAppEntity, ephemeral: Boolean) {
        viewModelScope.launch {
            parallelDao.updateClonedAppEphemeral(app.id, ephemeral)
            notify(
                if (ephemeral) "${app.name}: Fresh sandbox on every open"
                else "${app.name}: Keeps login session saved"
            )
        }
    }

    fun convertShortcutToWebSandbox(app: ClonedAppEntity) {
        val template = ParallelCatalog.findByPackageName(app.packageName) ?: return
        viewModelScope.launch {
            val freshProfile = ParallelEngine.buildSafeProfileName("${template.id}_${app.id.take(12)}")
            parallelDao.convertToWebSandbox(
                id = app.id,
                templateId = template.id,
                url = template.url,
                profileName = freshProfile,
                requiresSystemBrowser = template.requiresSystemBrowser,
                brandColorHex = template.brandColorHex,
                shortCode = template.shortCode
            )
            notify("${app.name} now opens in a fresh isolated sandbox!")
        }
    }

    fun moveAppInVisibleList(appId: String, delta: Int) {
        viewModelScope.launch {
            val currentList = uiState.value.visibleApps.toMutableList()
            val index = currentList.indexOfFirst { it.id == appId }
            if (index == -1) return@launch
            val target = index + delta
            if (target !in currentList.indices) return@launch
            val moved = currentList.removeAt(index)
            currentList.add(target, moved)

            val visibleIds = currentList.map { it.id }
            val visibleSet = visibleIds.toSet()
            val allOrdered = uiState.value.clonedApps.toMutableList()
            var nextSlot = 0
            val finalIds = allOrdered.map { existing ->
                if (existing.id in visibleSet) visibleIds[nextSlot++] else existing.id
            }
            parallelDao.reorderApps(finalIds)
        }
    }

    fun clearAppSession(app: ClonedAppEntity) {
        if (app.isInstalledApp) return
        ParallelEngine.clearProfileSession(app.profileName)
        notify("Cleared session for ${app.name}")
    }

    fun clearSpaceSessions(spaceId: String) {
        viewModelScope.launch {
            val apps = parallelDao.getAppsInSpace(spaceId).filterNot { it.isInstalledApp }
            apps.forEach { ParallelEngine.clearProfileSession(it.profileName) }
            notify("Cleared ${apps.size} session(s) in space")
        }
    }

    fun removeApp(app: ClonedAppEntity) {
        viewModelScope.launch {
            if (!app.isInstalledApp && app.profileName.isNotBlank()) {
                ParallelEngine.deleteProfile(app.profileName)
            }
            CustomIconHelper.deleteCustomIcon(app.customIconPath)
            parallelDao.deleteClonedApp(app.id)
            notify("Removed ${app.name}")
        }
    }

    fun markAppOpened(appId: String) {
        viewModelScope.launch {
            parallelDao.updateLastOpened(appId, System.currentTimeMillis())
        }
    }

    fun clearAllSessions() {
        val profiles = uiState.value.clonedApps
            .filterNot { it.isInstalledApp }
            .map { it.profileName }
            .filter { it.isNotBlank() }
        ParallelEngine.clearAllSessions(profiles)
        notify("All parallel sessions cleared")
    }

    suspend fun exportBackupJson(): String {
        val spaces = parallelDao.getAllSpaces()
        val apps = parallelDao.getAllClonedApps()
        return SpaceBackupHelper.exportToJson(spaces, apps)
    }

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val payload = SpaceBackupHelper.importFromJson(rawJson)
            if (payload == null) {
                notify("Invalid backup file")
                return@launch
            }
            payload.spaces.forEach { parallelDao.insertSpace(it) }
            parallelDao.insertClonedApps(payload.apps)
            if (payload.spaces.any { it.isHidden }) {
                _vaultUnlocked.value = true
            }
            notify("Imported ${payload.spaces.size} space(s) & ${payload.apps.size} app(s)")
        }
    }

    // Preferences & App Lock

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setBiometricEnabled(enabled)
            notify(if (enabled) "Biometric unlock enabled" else "Biometric unlock disabled")
        }
    }

    fun setAdBlockerEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setAdBlockerEnabled(enabled)
            notify(if (enabled) "Ad & tracker blocker enabled" else "Ad blocker paused")
        }
    }

    fun setLinkGuardEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setLinkGuardEnabled(enabled)
            notify(if (enabled) "Link guard enabled" else "Link guard disabled")
        }
    }

    fun setHomeLayoutMode(mode: HomeLayoutMode) {
        viewModelScope.launch { preferencesManager.setHomeLayoutMode(mode) }
    }

    fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        viewModelScope.launch { preferencesManager.setAutoLockTimeout(timeout) }
    }

    fun enablePinLock(pin: String) {
        viewModelScope.launch {
            preferencesManager.setPinLock(pin)
            _isAppLocked.value = false
            notify("PIN lock enabled")
        }
    }

    fun disablePinLock() {
        viewModelScope.launch {
            preferencesManager.disablePinLock()
            _isAppLocked.value = false
            notify("PIN lock disabled")
        }
    }

    fun unlockApp() {
        _isAppLocked.value = false
        backgroundedAt = null
    }

    fun onAppBackgrounded() {
        backgroundedAt = System.currentTimeMillis()
    }

    fun onAppForegrounded() {
        val prefs = uiState.value.preferences
        val leftAt = backgroundedAt
        if (prefs.appLockEnabled && prefs.appLockPinHash.isNotBlank() && leftAt != null) {
            val elapsed = System.currentTimeMillis() - leftAt
            if (elapsed >= prefs.autoLockTimeout.millis) {
                _isAppLocked.value = true
                _vaultUnlocked.value = false
            }
        }
        backgroundedAt = null
    }

    fun notify(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    class Factory(
        private val parallelDao: ParallelDao,
        private val preferencesManager: OneHubPreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ParallelViewModel(parallelDao, preferencesManager) as T
        }
    }
}
