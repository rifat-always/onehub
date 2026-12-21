package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.core.designsystem.theme.OneHubTheme
import com.example.core.security.SafeExternalLauncher
import com.example.di.AppContainer
import com.example.domain.model.HomeLayoutMode
import com.example.domain.model.ThemeMode
import com.example.features.parallel.InstalledAppsHelper
import com.example.features.parallel.ParallelHomeScreen
import com.example.features.parallel.ParallelSessionScreen
import com.example.features.parallel.ParallelViewModel
import com.example.features.parallel.ShortcutHelper
import com.example.features.security.PinLockScreen
import com.example.features.security.PinMode
import com.example.features.settings.SettingsScreen

class MainActivity : FragmentActivity() {
    private lateinit var appContainer: AppContainer
    private val pendingShortcutAppId = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appContainer = AppContainer(applicationContext)
        pendingShortcutAppId.value = intent?.getStringExtra(ShortcutHelper.EXTRA_LAUNCH_APP_ID)

        setContent {
            val viewModel: ParallelViewModel = viewModel(
                factory = ParallelViewModel.Factory(
                    parallelDao = appContainer.parallelDao,
                    preferencesManager = appContainer.preferencesManager
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isAppLocked by viewModel.isAppLocked.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_STOP -> viewModel.onAppBackgrounded()
                        Lifecycle.Event.ON_START -> viewModel.onAppForegrounded()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val darkTheme = when (uiState.preferences.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            OneHubTheme(darkTheme = darkTheme) {
                OneHubParallelRoot(
                    viewModel = viewModel,
                    isAppLocked = isAppLocked,
                    shortcutAppId = pendingShortcutAppId.value,
                    onShortcutConsumed = { pendingShortcutAppId.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingShortcutAppId.value = intent.getStringExtra(ShortcutHelper.EXTRA_LAUNCH_APP_ID)
    }
}

private enum class AuthPurpose {
    VAULT,
    SPACE,
    APP
}

private data class PendingAuthRequest(
    val purpose: AuthPurpose,
    val targetId: String,
    val title: String
)

@Composable
private fun OneHubParallelRoot(
    viewModel: ParallelViewModel,
    isAppLocked: Boolean,
    shortcutAppId: String?,
    onShortcutConsumed: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showPinSetup by rememberSaveable { mutableStateOf(false) }
    var activeAppId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingAuth by remember { mutableStateOf<PendingAuthRequest?>(null) }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    when {
        uiState.isLoading -> {
            Scaffold(containerColor = OneHubTheme.colors.background) { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(inner),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        showPinSetup -> {
            PinLockScreen(
                mode = PinMode.SETUP,
                onPinConfirmed = { pin ->
                    viewModel.enablePinLock(pin)
                    showPinSetup = false
                },
                onUnlocked = {},
                onCancel = { showPinSetup = false }
            )
        }

        isAppLocked -> {
            PinLockScreen(
                mode = PinMode.UNLOCK,
                expectedHash = uiState.preferences.appLockPinHash,
                salt = uiState.preferences.appLockSalt,
                biometricEnabled = uiState.preferences.biometricEnabled,
                onPinConfirmed = {},
                onUnlocked = { viewModel.unlockApp() },
                onResetPinLock = { viewModel.disablePinLock() }
            )
        }

        else -> {
            val navController = rememberNavController()
            val pinEnabled = uiState.preferences.appLockEnabled && uiState.preferences.appLockPinHash.isNotBlank()

            fun performLaunchApp(appId: String) {
                val app = uiState.clonedApps.firstOrNull { it.id == appId } ?: return
                viewModel.markAppOpened(app.id)
                when {
                    app.isInstalledApp -> {
                        val launched = InstalledAppsHelper.launchInstalledApp(
                            context = context,
                            packageName = app.packageName.orEmpty(),
                            userSerial = app.userSerial
                        )
                        if (!launched) {
                            viewModel.notify("Could not launch ${app.name}. It may have been uninstalled.")
                        }
                    }
                    app.requiresSystemBrowser -> {
                        SafeExternalLauncher.openOfficialSite(context, app.url)
                        viewModel.notify("Opened ${app.name} in system browser")
                    }
                    else -> {
                        activeAppId = app.id
                        navController.navigate("session") {
                            launchSingleTop = true
                        }
                    }
                }
            }

            fun requestOpenApp(appId: String) {
                val app = uiState.clonedApps.firstOrNull { it.id == appId } ?: return
                val parentSpace = uiState.spaceFor(app.spaceId)
                if (pinEnabled && (app.isLocked || parentSpace?.isLocked == true)) {
                    pendingAuth = PendingAuthRequest(
                        purpose = AuthPurpose.APP,
                        targetId = app.id,
                        title = "Unlock ${app.name}"
                    )
                } else {
                    performLaunchApp(app.id)
                }
            }

            fun requestSelectSpace(spaceId: String) {
                if (spaceId == "all") {
                    viewModel.selectSpace("all")
                    return
                }
                val space = uiState.spaceFor(spaceId) ?: return
                if (pinEnabled && space.isLocked && uiState.selectedSpaceId != spaceId) {
                    pendingAuth = PendingAuthRequest(
                        purpose = AuthPurpose.SPACE,
                        targetId = space.id,
                        title = "Unlock ${space.name}"
                    )
                } else {
                    viewModel.selectSpace(spaceId)
                }
            }

            fun requestToggleVault() {
                if (uiState.vaultUnlocked) {
                    viewModel.setVaultUnlocked(false)
                } else if (pinEnabled) {
                    pendingAuth = PendingAuthRequest(
                        purpose = AuthPurpose.VAULT,
                        targetId = "vault",
                        title = "Unlock Hidden Vault"
                    )
                } else {
                    viewModel.setVaultUnlocked(true)
                    viewModel.notify("Tip: enable PIN / Biometric in Settings to lock Vault")
                }
            }

            LaunchedEffect(shortcutAppId, uiState.clonedApps) {
                if (!shortcutAppId.isNullOrBlank() && uiState.clonedApps.isNotEmpty()) {
                    onShortcutConsumed()
                    requestOpenApp(shortcutAppId)
                }
            }

            if (pendingAuth != null) {
                val req = pendingAuth!!
                PinLockScreen(
                    mode = PinMode.UNLOCK,
                    expectedHash = uiState.preferences.appLockPinHash,
                    salt = uiState.preferences.appLockSalt,
                    biometricEnabled = uiState.preferences.biometricEnabled,
                    promptTitle = req.title,
                    promptSubtitle = "Verify identity to continue.",
                    onPinConfirmed = {},
                    onUnlocked = {
                        pendingAuth = null
                        when (req.purpose) {
                            AuthPurpose.VAULT -> viewModel.setVaultUnlocked(true)
                            AuthPurpose.SPACE -> viewModel.selectSpace(req.targetId)
                            AuthPurpose.APP -> performLaunchApp(req.targetId)
                        }
                    },
                    onCancel = { pendingAuth = null }
                )
            } else {
                Scaffold(
                    containerColor = OneHubTheme.colors.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                        composable("home") {
                            ParallelHomeScreen(
                                uiState = uiState,
                                onSelectSpace = { requestSelectSpace(it) },
                                onToggleVault = { requestToggleVault() },
                                onCreateSpace = { name, color, hidden, locked ->
                                    viewModel.createSpace(name, color, hidden, locked)
                                },
                                onApplyTemplate = { pack -> viewModel.applySpaceTemplate(pack) },
                                onUpdateSpace = { id, name, color, hidden, locked, muted, start, end ->
                                    viewModel.updateSpaceSettings(id, name, color, hidden, locked, muted, start, end)
                                },
                                onToggleSpaceFocusMute = { space -> viewModel.toggleSpaceFocusMute(space) },
                                onClearSpaceSessions = { id -> viewModel.clearSpaceSessions(id) },
                                onDeleteSpace = { id -> viewModel.deleteSpace(id) },
                                onOpenApp = { app -> requestOpenApp(app.id) },
                                onAddTemplateClone = { template, spaceId ->
                                    viewModel.addCloneFromTemplate(template, spaceId)
                                },
                                onAddInstalledApp = { item, spaceId ->
                                    viewModel.addInstalledApp(item, spaceId)
                                },
                                onAddCustomClone = { name, url, color, spaceId ->
                                    viewModel.addCustomClone(name, url, color, spaceId)
                                },
                                onCloneExisting = { app -> viewModel.cloneExistingApp(app) },
                                onCustomizeApp = { app, name, color, badge, iconPath, locked ->
                                    viewModel.updateAppAppearance(app, name, color, badge, iconPath, locked)
                                },
                                onPinShortcut = { app ->
                                    val ok = ShortcutHelper.pinAppShortcut(context, app)
                                    viewModel.notify(
                                        if (ok) "Shortcut requested for ${app.name}"
                                        else "Launcher does not support pinned shortcuts"
                                    )
                                },
                                onConvertToSandbox = { app -> viewModel.convertShortcutToWebSandbox(app) },
                                onToggleEphemeral = { app ->
                                    viewModel.setAppEphemeralSandbox(app, !app.isEphemeralSandbox)
                                },
                                onClearAllSessions = { viewModel.clearAllSessions() },
                                onMoveApp = { id, delta -> viewModel.moveAppInVisibleList(id, delta) },
                                onToggleLayoutMode = {
                                    val next = if (uiState.preferences.homeLayoutMode == HomeLayoutMode.GRID) {
                                        HomeLayoutMode.LIST
                                    } else {
                                        HomeLayoutMode.GRID
                                    }
                                    viewModel.setHomeLayoutMode(next)
                                },
                                onClearAppSession = { app -> viewModel.clearAppSession(app) },
                                onRemoveApp = { app -> viewModel.removeApp(app) },
                                onOpenSettings = { navController.navigate("settings") }
                            )
                        }

                        composable("session") {
                            val currentApp = uiState.clonedApps.firstOrNull { it.id == activeAppId }
                            if (currentApp == null) {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                            } else {
                                ParallelSessionScreen(
                                    app = currentApp,
                                    spaceName = uiState.spaceFor(currentApp.spaceId)?.name ?: "Space",
                                    allApps = uiState.availableApps.filterNot {
                                        it.requiresSystemBrowser || it.isInstalledApp
                                    },
                                    adBlockerEnabled = uiState.preferences.adBlockerEnabled,
                                    linkGuardEnabled = uiState.preferences.linkGuardEnabled,
                                    onToggleAdBlocker = { viewModel.setAdBlockerEnabled(it) },
                                    onToggleEphemeral = { enabled ->
                                        viewModel.setAppEphemeralSandbox(currentApp, enabled)
                                    },
                                    onUpdateWebPrefs = { desktop, dark, zoom ->
                                        viewModel.updateAppWebPrefs(currentApp.id, desktop, dark, zoom)
                                    },
                                    onSwitchApp = { target ->
                                        viewModel.markAppOpened(target.id)
                                        activeAppId = target.id
                                    },
                                    onExit = {
                                        activeAppId = null
                                        navController.popBackStack()
                                    },
                                    onNotify = { viewModel.notify(it) }
                                )
                            }
                        }

                        composable("settings") {
                            SettingsScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onThemeModeChange = { viewModel.setThemeMode(it) },
                                onAutoLockTimeoutChange = { viewModel.setAutoLockTimeout(it) },
                                onSetupPinLock = { showPinSetup = true },
                                onDisablePinLock = { viewModel.disablePinLock() },
                                onBiometricChange = { viewModel.setBiometricEnabled(it) },
                                onAdBlockerChange = { viewModel.setAdBlockerEnabled(it) },
                                onLinkGuardChange = { viewModel.setLinkGuardEnabled(it) },
                                onExportBackupJson = { viewModel.exportBackupJson() },
                                onImportBackupJson = { viewModel.importBackupJson(it) },
                                onClearSpaceSessions = { viewModel.clearSpaceSessions(it) },
                                onClearAllSessions = { viewModel.clearAllSessions() },
                                onNotify = { viewModel.notify(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
