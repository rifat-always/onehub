package com.example.features.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme
import com.example.domain.model.AutoLockTimeout
import com.example.domain.model.ThemeMode
import com.example.features.parallel.ParallelUiState
import com.example.features.security.BiometricHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    uiState: ParallelUiState,
    onBack: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAutoLockTimeoutChange: (AutoLockTimeout) -> Unit,
    onSetupPinLock: () -> Unit,
    onDisablePinLock: () -> Unit,
    onBiometricChange: (Boolean) -> Unit,
    onAdBlockerChange: (Boolean) -> Unit,
    onLinkGuardChange: (Boolean) -> Unit,
    onExportBackupJson: suspend () -> String,
    onImportBackupJson: (String) -> Unit,
    onClearSpaceSessions: (String) -> Unit,
    onClearAllSessions: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showClearDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showMonitorSheet by remember { mutableStateOf(false) }
    val prefs = uiState.preferences
    val biometricSupported = remember(context) { BiometricHelper.canAuthenticate(context) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onExportBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                    onNotify("Backup exported")
                }.onFailure {
                    onNotify("Could not export backup")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val content = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }
                    if (!content.isNullOrBlank()) {
                        onImportBackupJson(content)
                    } else {
                        onNotify("Selected file is empty")
                    }
                }.onFailure {
                    onNotify("Could not read backup file")
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OneHubTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = OneHubTheme.colors.textMain
                )
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall,
                color = OneHubTheme.colors.textMain
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = OneHubSpacing.screenHorizontal,
                end = OneHubSpacing.screenHorizontal,
                top = 4.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Atmospheric Status Banner
            item {
                Surface(
                    shape = OneHubCorners.featureCard,
                    color = Color(0xFF0A1020),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_space_hero_1797843556536),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF070A14).copy(alpha = 0.90f),
                                            Color(0xFF070A14).copy(alpha = 0.56f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF34D399).copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = Color(0xFF34D399),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${uiState.spaces.size} Spaces • ${uiState.clonedApps.size} Apps",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = when (uiState.multiProfileSupported) {
                                        true -> "Multi-profile isolation active"
                                        false -> "Shared profile fallback active"
                                        null -> "Isolation starts when a web app opens"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }
            }

            // Visual Theme Swatch Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("APPEARANCE")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemeSwatchCard(
                            label = "System",
                            icon = Icons.Rounded.BrightnessAuto,
                            selected = prefs.themeMode == ThemeMode.SYSTEM,
                            previewBg = Color(0xFF1E293B),
                            onClick = { onThemeModeChange(ThemeMode.SYSTEM) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_chip_system")
                        )
                        ThemeSwatchCard(
                            label = "Light",
                            icon = Icons.Rounded.LightMode,
                            selected = prefs.themeMode == ThemeMode.LIGHT,
                            previewBg = Color(0xFFF4F7FC),
                            onClick = { onThemeModeChange(ThemeMode.LIGHT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_chip_light")
                        )
                        ThemeSwatchCard(
                            label = "Dark",
                            icon = Icons.Rounded.DarkMode,
                            selected = prefs.themeMode == ThemeMode.DARK,
                            previewBg = Color(0xFF070A14),
                            onClick = { onThemeModeChange(ThemeMode.DARK) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_chip_dark")
                        )
                    }
                }
            }

            // Security & Biometrics
            item {
                SettingsCard(title = "SECURITY & VAULT") {
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Lock,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "4-digit PIN Lock",
                        subtitle = if (prefs.appLockEnabled) "Enabled on this device" else "Protect spaces & hidden vaults",
                        checked = prefs.appLockEnabled,
                        onCheckedChange = { enable ->
                            if (enable) onSetupPinLock() else onDisablePinLock()
                        }
                    )
                    if (prefs.appLockEnabled) {
                        HorizontalDivider(color = OneHubTheme.colors.divider, modifier = Modifier.padding(start = 64.dp))
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Fingerprint,
                            tint = OneHubTheme.colorSchemeOrAccent(),
                            title = "Fingerprint / Face Unlock",
                            subtitle = if (biometricSupported) {
                                "Unlock app, vault & locked clones faster"
                            } else {
                                "No biometrics enrolled on this device"
                            },
                            checked = prefs.biometricEnabled && biometricSupported,
                            enabled = biometricSupported,
                            onCheckedChange = onBiometricChange
                        )
                        HorizontalDivider(color = OneHubTheme.colors.divider, modifier = Modifier.padding(start = 64.dp))
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(AutoLockTimeout.entries) { timeout ->
                                FilterChip(
                                    selected = prefs.autoLockTimeout == timeout,
                                    onClick = { onAutoLockTimeoutChange(timeout) },
                                    label = { Text(timeout.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Privacy Shield
            item {
                SettingsCard(title = "PRIVACY SHIELD") {
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Shield,
                        tint = OneHubTheme.colors.success,
                        title = "Ad & Tracker Blocker",
                        subtitle = "Block known ad/analytics domains in web clones",
                        checked = prefs.adBlockerEnabled,
                        onCheckedChange = onAdBlockerChange
                    )
                    HorizontalDivider(color = OneHubTheme.colors.divider, modifier = Modifier.padding(start = 64.dp))
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Link,
                        tint = OneHubTheme.colors.accent,
                        title = "Link Guard",
                        subtitle = "Ask before opening external domains",
                        checked = prefs.linkGuardEnabled,
                        onCheckedChange = onLinkGuardChange
                    )
                }
            }

            // Backup & System Monitor
            item {
                SettingsCard(title = "BACKUP & MONITOR") {
                    SettingsActionRow(
                        icon = Icons.Rounded.Memory,
                        tint = MaterialTheme.colorScheme.primary,
                        title = "Storage & RAM Monitor",
                        subtitle = "Live memory usage & cache cleanup",
                        onClick = { showMonitorSheet = true }
                    )
                    HorizontalDivider(color = OneHubTheme.colors.divider, modifier = Modifier.padding(start = 64.dp))
                    SettingsActionRow(
                        icon = Icons.Rounded.Upload,
                        tint = OneHubTheme.colors.success,
                        title = "Export backup (JSON)",
                        subtitle = "Save spaces & clone layout (no passwords)",
                        onClick = { exportLauncher.launch("onehub_backup.json") }
                    )
                    HorizontalDivider(color = OneHubTheme.colors.divider, modifier = Modifier.padding(start = 64.dp))
                    SettingsActionRow(
                        icon = Icons.Rounded.Download,
                        tint = OneHubTheme.colors.accent,
                        title = "Import backup (JSON)",
                        subtitle = "Restore spaces from a ONEHUB backup file",
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
                    )
                }
            }

            // Data & About
            item {
                SettingsCard(title = "DATA & ABOUT") {
                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteSweep,
                        tint = OneHubTheme.colors.error,
                        title = "Clear all sessions",
                        subtitle = "Log out of all isolated web clones",
                        onClick = { showClearDialog = true }
                    )
                    HorizontalDivider(color = OneHubTheme.colors.divider, modifier = Modifier.padding(start = 64.dp))
                    SettingsActionRow(
                        icon = Icons.Rounded.Info,
                        tint = OneHubTheme.colors.accent,
                        title = "About ONEHUB",
                        subtitle = "Dual & Parallel Spaces • v1.0",
                        onClick = { showAboutDialog = true }
                    )
                }
            }
        }
    }

    if (showMonitorSheet) {
        SystemMonitorSheet(
            spaces = uiState.spaces,
            apps = uiState.clonedApps,
            onClearSpaceSessions = onClearSpaceSessions,
            onCacheCleaned = onNotify,
            onDismiss = { showMonitorSheet = false }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            shape = OneHubCorners.sheetDialog,
            containerColor = OneHubTheme.colors.elevatedSurface,
            title = { Text("Clear all sessions?") },
            text = {
                Text(
                    "Logs out and deletes cookies/cache for every cloned web app. Your spaces and icons remain.",
                    color = OneHubTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllSessions()
                        showClearDialog = false
                    }
                ) {
                    Text("Clear all", color = OneHubTheme.colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            shape = OneHubCorners.sheetDialog,
            containerColor = OneHubTheme.colors.elevatedSurface,
            title = { Text("ONEHUB") },
            text = {
                Text(
                    "Run multiple isolated web accounts side-by-side inside separate spaces, plus launch your installed phone apps from one sleek workspace.\n\nIncludes Biometric Lock, Hidden Vault Spaces, Custom Icons, Ad & Tracker Blocker, Link Guard, Desktop Mode, Shortcuts, Templates, Backup/Restore, and RAM/Storage Monitoring.\n\nGoogle services open safely in your system browser because Google blocks embedded WebViews.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun OneHubTheme.colorSchemeOrAccent(): Color = colors.accent

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.1.sp
        ),
        color = OneHubTheme.colors.textSecondary,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun ThemeSwatchCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    previewBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = OneHubCorners.standardCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else OneHubTheme.colors.divider
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(OneHubCorners.smallControl)
                    .background(previewBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (label == "Light") Color(0xFF0F172A) else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) MaterialTheme.colorScheme.primary else OneHubTheme.colors.textMain
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(title)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = OneHubCorners.standardCard,
            color = OneHubTheme.colors.surface,
            border = BorderStroke(1.dp, OneHubTheme.colors.divider)
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon, tint)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) OneHubTheme.colors.textMain else OneHubTheme.colors.textSecondary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = OneHubTheme.colors.textSecondary
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    tint: Color,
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
        SettingsIconBadge(icon, tint)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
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
