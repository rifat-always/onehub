package com.example.features.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.common.DateFormatter
import com.example.core.common.OneHubUiState
import com.example.core.designsystem.components.OneHubFilterChip
import com.example.core.designsystem.components.OneHubTopBar
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme
import com.example.domain.model.AutoLockTimeout
import com.example.domain.model.SyncInterval
import com.example.domain.model.ThemeMode

@Composable
fun SettingsScreen(
    uiState: OneHubUiState,
    onThemeModeChange: (ThemeMode) -> Unit,
    onHideSensitiveChange: (Boolean) -> Unit,
    onDemoModeChange: (Boolean) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onSyncIntervalChange: (SyncInterval) -> Unit,
    onAutoLockTimeoutChange: (AutoLockTimeout) -> Unit,
    onSetupPinLock: () -> Unit,
    onDisablePinLock: () -> Unit,
    onClearCache: () -> Unit,
    onRunHealthCheck: () -> Unit,
    onReplayOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val prefs = uiState.preferences

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OneHubTheme.colors.background)
    ) {
        OneHubTopBar(
            title = "Settings",
            subtitle = "Appearance, security, privacy, and local storage"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = OneHubSpacing.screenHorizontal,
                end = OneHubSpacing.screenHorizontal,
                top = 8.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Appearance
            item {
                SettingsGroupCard(title = "Appearance") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingsIconBadge(Icons.Rounded.DarkMode)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Theme",
                                style = MaterialTheme.typography.titleSmall,
                                color = OneHubTheme.colors.textMain
                            )
                            Text(
                                text = "Choose Light, Dark, or follow system",
                                style = MaterialTheme.typography.bodySmall,
                                color = OneHubTheme.colors.textSecondary
                            )
                        }
                    }
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ThemeMode.entries) { mode ->
                            OneHubFilterChip(
                                label = mode.label,
                                selected = prefs.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Security & App Lock
            item {
                SettingsGroupCard(title = "Security & App Lock") {
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Lock,
                        title = "PIN App Lock",
                        subtitle = if (prefs.appLockEnabled) "Enabled (salted local SHA-256 hash)" else "Protect ONEHUB with a 4-digit PIN",
                        checked = prefs.appLockEnabled,
                        onCheckedChange = { enable ->
                            if (enable) onSetupPinLock() else onDisablePinLock()
                        }
                    )
                    if (prefs.appLockEnabled) {
                        SettingsDivider()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Auto-lock timeout",
                                style = MaterialTheme.typography.labelMedium,
                                color = OneHubTheme.colors.textSecondary
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(AutoLockTimeout.entries) { timeout ->
                                    OneHubFilterChip(
                                        label = timeout.label,
                                        selected = prefs.autoLockTimeout == timeout,
                                        onClick = { onAutoLockTimeoutChange(timeout) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Privacy & Data
            item {
                SettingsGroupCard(title = "Privacy & Data") {
                    SettingsSwitchRow(
                        icon = Icons.Rounded.VisibilityOff,
                        title = "Hide sensitive identifiers",
                        subtitle = "Mask email addresses across dashboard, accounts, and inbox",
                        checked = prefs.hideSensitiveIdentifiers,
                        onCheckedChange = onHideSensitiveChange
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Science,
                        title = "Demo Mode (local samples)",
                        subtitle = "Clearly labeled sample accounts and inbox threads for preview",
                        checked = prefs.demoModeEnabled,
                        onCheckedChange = onDemoModeChange
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.PrivacyTip,
                        title = "Privacy policy",
                        subtitle = "Local-first storage & backup exclusion summary",
                        onClick = { showPrivacyDialog = true }
                    )
                }
            }

            // Synchronization & Notifications
            item {
                SettingsGroupCard(title = "Sync & Notifications") {
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Notifications,
                        title = "Notifications",
                        subtitle = "Account health and permission reminders",
                        checked = prefs.notificationsEnabled,
                        onCheckedChange = onNotificationsChange
                    )
                    SettingsDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SettingsIconBadge(Icons.Rounded.Sync)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Background sync interval",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = OneHubTheme.colors.textMain
                                )
                                Text(
                                    text = "Last check: ${DateFormatter.relativeTime(prefs.lastGlobalSyncAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OneHubTheme.colors.textSecondary
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SyncInterval.entries) { interval ->
                                OneHubFilterChip(
                                    label = interval.label,
                                    selected = prefs.syncInterval == interval,
                                    onClick = { onSyncIntervalChange(interval) }
                                )
                            }
                        }
                    }
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.Sync,
                        title = "Run local health check",
                        subtitle = "Verify database integrity (live API sync awaits OAuth)",
                        onClick = onRunHealthCheck
                    )
                }
            }

            // Storage & About
            item {
                SettingsGroupCard(title = "Storage & About") {
                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteSweep,
                        title = "Clear local cache",
                        subtitle = "${uiState.emails.size} cached messages, ${uiState.notifications.size} notifications",
                        onClick = { showClearCacheDialog = true }
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.Info,
                        title = "About ONEHUB",
                        subtitle = "Phase 1 Foundation • v1.0.0",
                        onClick = { showAboutDialog = true }
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.Info,
                        title = "View onboarding tour",
                        subtitle = "Replay welcome and privacy explanation",
                        onClick = onReplayOnboarding
                    )
                }
            }
        }
    }

    if (showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            shape = OneHubCorners.sheetDialog,
            containerColor = OneHubTheme.colors.elevatedSurface,
            title = { Text("Clear local cache?") },
            text = {
                Text(
                    "This deletes cached inbox messages, notifications, and activity logs from this device. Your connected account slots stay intact.",
                    color = OneHubTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearCache()
                        showClearCacheDialog = false
                    }
                ) {
                    Text("Clear cache", color = OneHubTheme.colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            shape = OneHubCorners.sheetDialog,
            containerColor = OneHubTheme.colors.elevatedSurface,
            title = { Text("Privacy Policy Summary") },
            text = {
                Text(
                    "ONEHUB is designed as a privacy-first, local-first Android account hub.\n\n" +
                        "• All account metadata, labels, categories, and Demo Mode items remain strictly on this device.\n" +
                        "• onehub.db and DataStore preferences are excluded from Android Auto Backup and device transfer.\n" +
                        "• ONEHUB never asks for provider passwords and never scrapes private pages inside a WebView.\n" +
                        "• Optional App Lock PINs are stored only as salted SHA-256 hashes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Done")
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            shape = OneHubCorners.sheetDialog,
            containerColor = OneHubTheme.colors.elevatedSurface,
            title = { Text("About ONEHUB") },
            text = {
                Text(
                    "ONEHUB — All Your Accounts. One Place.\n\n" +
                        "Version: 1.0.0 (Phase 1 Foundation)\n" +
                        "Architecture: Clean Architecture + MVVM (Kotlin, Jetpack Compose, Material 3, Room, DataStore)\n\n" +
                        "Typography: Inter (SIL Open Font License).\n\n" +
                        "Phase 1 establishes the design system, navigation, local persistence, onboarding, security PIN foundation, and honest provider catalog. Live OAuth integrations for Gmail, Google Workspace, Meta, Microsoft, and Yahoo are configured in subsequent phases.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = OneHubCorners.standardCard,
            color = OneHubTheme.colors.surface,
            border = BorderStroke(1.dp, OneHubTheme.colors.divider)
        ) {
            Column(content = { content() })
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = OneHubTheme.colors.divider,
        modifier = Modifier.padding(start = 64.dp)
    )
}

@Composable
private fun SettingsIconBadge(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(OneHubCorners.smallControl)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = OneHubTheme.colors.textMain
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = OneHubTheme.colors.textSecondary
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = OneHubTheme.colors.textMain
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = OneHubTheme.colors.textSecondary
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = OneHubTheme.colors.textSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}
