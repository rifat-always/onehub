package com.example.features.parallel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoDelete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SandboxInspectorSheet(
    uiState: ParallelUiState,
    onResetAllSandboxes: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val workProfileActive = remember(context) { InstalledAppsHelper.hasWorkProfile(context) }

    val webSandboxCount = uiState.clonedApps.count { !it.isInstalledApp && !it.requiresSystemBrowser }
    val ephemeralCount = uiState.clonedApps.count { it.isEphemeralSandbox }
    val workAppCount = uiState.clonedApps.count { it.isInstalledApp && it.userSerial != null }
    val shortcutCount = uiState.clonedApps.count { it.isInstalledApp && it.userSerial == null }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = OneHubCorners.sheetDialog,
        containerColor = OneHubTheme.colors.elevatedSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = OneHubSpacing.screenHorizontal)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Parallel Sandbox Engine",
                style = MaterialTheme.typography.titleLarge,
                color = OneHubTheme.colors.textMain
            )

            SandboxStatusRow(
                icon = Icons.Rounded.VerifiedUser,
                tint = OneHubTheme.colors.success,
                title = "Isolated Web Sandboxes ($webSandboxCount)",
                subtitle = when (uiState.multiProfileSupported) {
                    true -> "Chromium ProfileStore active — separate cookies, cache & logins per clone"
                    false -> "Fallback profile mode on this WebView version"
                    null -> "Initializes lazily when you open a web clone"
                }
            )

            SandboxStatusRow(
                icon = Icons.Rounded.AutoDelete,
                tint = MaterialTheme.colorScheme.primary,
                title = "Fresh-on-Exit Sandboxes ($ephemeralCount)",
                subtitle = "Auto-wipe cookies & cache every time you close them"
            )

            SandboxStatusRow(
                icon = Icons.Rounded.WorkOutline,
                tint = if (workProfileActive) OneHubTheme.colors.success else OneHubTheme.colors.accent,
                title = if (workProfileActive) "Android Work Profile Active ($workAppCount apps)" else "Native OS Sandbox (Not Set Up)",
                subtitle = if (workProfileActive) {
                    "Native apps inside Work Profile run in a real OS-level fresh sandbox"
                } else {
                    "For a fresh 2nd copy of native-only APKs (games/banking), enable Android Work Profile / Dual Apps"
                }
            )

            if (shortcutCount > 0) {
                Surface(
                    shape = OneHubCorners.smallControl,
                    color = OneHubTheme.colors.infoContainer,
                    border = BorderStroke(1.dp, OneHubTheme.colors.info.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = OneHubTheme.colors.info,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "You have $shortcutCount main-app shortcut(s). Long-press apps like Facebook, Instagram, or WhatsApp to switch them to Fresh Web Sandbox in 1 tap.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OneHubTheme.colors.textMain
                        )
                    }
                }
            }

            Button(
                onClick = {
                    InstalledAppsHelper.openSystemDualOrWorkSettings(context)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open OS Dual Apps / Work Profile")
            }

            OutlinedButton(
                onClick = {
                    InstalledAppsHelper.openPlayStore(context)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.WorkOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Google Play Store")
            }

            OutlinedButton(
                onClick = {
                    onResetAllSandboxes()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    Icons.Rounded.DeleteSweep,
                    contentDescription = null,
                    tint = OneHubTheme.colors.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Wipe all sandbox logins", color = OneHubTheme.colors.error)
            }
        }
    }
}

@Composable
private fun SandboxStatusRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String
) {
    Surface(
        shape = OneHubCorners.standardCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(1.dp, OneHubTheme.colors.divider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = OneHubTheme.colors.textMain
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary
                )
            }
        }
    }
}
