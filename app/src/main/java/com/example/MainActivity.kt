package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.common.OneHubViewModel
import com.example.core.designsystem.components.BottomNavDestination
import com.example.core.designsystem.components.LoadingState
import com.example.core.designsystem.components.OneHubBottomBar
import com.example.core.designsystem.theme.OneHubTheme
import com.example.di.AppContainer
import com.example.domain.model.ThemeMode
import com.example.features.accounts.AccountsScreen
import com.example.features.dashboard.DashboardScreen
import com.example.features.explore.ExploreScreen
import com.example.features.inbox.InboxScreen
import com.example.features.notifications.NotificationsScreen
import com.example.features.onboarding.OnboardingScreen
import com.example.features.security.PinLockScreen
import com.example.features.security.PinMode
import com.example.features.settings.SettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = AppContainer(applicationContext)

        setContent {
            val viewModel: OneHubViewModel = viewModel(
                factory = OneHubViewModel.Factory(appContainer.repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isAppLocked by viewModel.isAppLocked.collectAsStateWithLifecycle()
            val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

            androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
                val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                    when (event) {
                        androidx.lifecycle.Lifecycle.Event.ON_STOP -> viewModel.onAppBackgrounded()
                        androidx.lifecycle.Lifecycle.Event.ON_START -> viewModel.onAppForegrounded()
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
                OneHubRoot(
                    viewModel = viewModel,
                    isAppLocked = isAppLocked
                )
            }
        }
    }
}

@Composable
private fun OneHubRoot(
    viewModel: OneHubViewModel,
    isAppLocked: Boolean
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showPinSetup by rememberSaveable { mutableStateOf(false) }
    var replayOnboarding by rememberSaveable { mutableStateOf(false) }
    var selectedAccountDetailId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddAccountDialog by rememberSaveable { mutableStateOf(false) }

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
                        .padding(inner)
                ) {
                    LoadingState(message = "Starting ONEHUB...")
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
                onPinConfirmed = {},
                onUnlocked = { viewModel.unlockApp() },
                onResetPinLock = { viewModel.disablePinLock() }
            )
        }

        !uiState.preferences.onboardingCompleted || replayOnboarding -> {
            OnboardingScreen(
                onComplete = { enableDemo ->
                    replayOnboarding = false
                    viewModel.completeOnboarding(enableDemo)
                },
                onSetupPinLock = { showPinSetup = true }
            )
        }

        else -> {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            val showBottomBar = BottomNavDestination.entries.any { it.route == currentRoute }

            fun navigateToTab(destination: BottomNavDestination) {
                navController.navigate(destination.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            Scaffold(
                containerColor = OneHubTheme.colors.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showBottomBar) {
                        OneHubBottomBar(
                            currentRoute = currentRoute,
                            onNavigate = ::navigateToTab,
                            unreadInboxCount = uiState.unreadEmailCount
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = BottomNavDestination.HOME.route,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    composable(BottomNavDestination.HOME.route) {
                        DashboardScreen(
                            uiState = uiState,
                            onOpenNotifications = { navController.navigate("notifications") },
                            onOpenSettings = { navigateToTab(BottomNavDestination.SETTINGS) },
                            onOpenSearch = { navigateToTab(BottomNavDestination.EXPLORE) },
                            onOpenAccounts = { navigateToTab(BottomNavDestination.ACCOUNTS) },
                            onOpenInbox = { navigateToTab(BottomNavDestination.INBOX) },
                            onOpenExplore = { navigateToTab(BottomNavDestination.EXPLORE) },
                            onAddAccount = {
                                showAddAccountDialog = true
                                navigateToTab(BottomNavDestination.ACCOUNTS)
                            },
                            onAccountClick = { id ->
                                selectedAccountDetailId = id
                                navigateToTab(BottomNavDestination.ACCOUNTS)
                            },
                            onRunHealthCheck = { viewModel.runHealthCheck() },
                            onEnableDemoMode = { viewModel.toggleDemoMode(true) }
                        )
                    }

                    composable(BottomNavDestination.ACCOUNTS.route) {
                        AccountsScreen(
                            uiState = uiState,
                            selectedAccountDetailId = selectedAccountDetailId,
                            showAddDialog = showAddAccountDialog,
                            onShowAddDialogChange = { showAddAccountDialog = it },
                            onSelectAccountDetail = { selectedAccountDetailId = it },
                            onAddAccount = { providerId, name, identifier, catId, color, isDemo ->
                                viewModel.addLocalAccount(providerId, name, identifier, catId, color, isDemo)
                            },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onSetDefault = { viewModel.setDefaultAccount(it) },
                            onUpdateMetadata = { id, name, catId, color ->
                                viewModel.updateAccountMetadata(id, name, catId, color)
                            },
                            onUpdateStatus = { id, status -> viewModel.updateAccountStatus(id, status) },
                            onDisconnect = { id -> viewModel.disconnectAccount(id) },
                            onEnableDemoMode = { viewModel.toggleDemoMode(true) }
                        )
                    }

                    composable(BottomNavDestination.INBOX.route) {
                        InboxScreen(
                            uiState = uiState,
                            onToggleUnread = { viewModel.toggleEmailUnread(it) },
                            onMarkRead = { viewModel.markEmailRead(it) },
                            onToggleStarred = { viewModel.toggleEmailStarred(it) },
                            onArchive = { viewModel.archiveEmail(it) },
                            onSaveMessage = { accId, to, subject, body, draft ->
                                viewModel.saveMessageLocally(accId, to, subject, body, draft)
                            },
                            onEnableDemoMode = { viewModel.toggleDemoMode(true) }
                        )
                    }

                    composable(BottomNavDestination.EXPLORE.route) {
                        ExploreScreen(
                            uiState = uiState,
                            onCreateSlotForProvider = { provider ->
                                viewModel.addLocalAccount(
                                    providerId = provider.providerId,
                                    displayName = "${provider.displayName} Account",
                                    identifier = "",
                                    categoryId = uiState.categories.firstOrNull()?.id,
                                    colorHex = provider.brandColorHex,
                                    isDemo = false,
                                    onCreated = { id ->
                                        selectedAccountDetailId = id
                                        navigateToTab(BottomNavDestination.ACCOUNTS)
                                    }
                                )
                            }
                        )
                    }

                    composable(BottomNavDestination.SETTINGS.route) {
                        SettingsScreen(
                            uiState = uiState,
                            onThemeModeChange = { viewModel.setThemeMode(it) },
                            onHideSensitiveChange = { viewModel.setHideSensitiveIdentifiers(it) },
                            onDemoModeChange = { viewModel.toggleDemoMode(it) },
                            onNotificationsChange = { viewModel.setNotificationsEnabled(it) },
                            onSyncIntervalChange = { viewModel.setSyncInterval(it) },
                            onAutoLockTimeoutChange = { viewModel.setAutoLockTimeout(it) },
                            onSetupPinLock = { showPinSetup = true },
                            onDisablePinLock = { viewModel.disablePinLock() },
                            onClearCache = { viewModel.clearCache() },
                            onRunHealthCheck = { viewModel.runHealthCheck() },
                            onReplayOnboarding = { replayOnboarding = true }
                        )
                    }

                    composable("notifications") {
                        NotificationsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onMarkRead = { viewModel.markNotificationRead(it) },
                            onMarkAllRead = { viewModel.markAllNotificationsRead() },
                            onOpenAccount = { accountId ->
                                selectedAccountDetailId = accountId
                                navigateToTab(BottomNavDestination.ACCOUNTS)
                            }
                        )
                    }
                }
            }
        }
    }
}
