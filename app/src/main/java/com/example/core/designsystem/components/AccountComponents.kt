package com.example.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.common.DateFormatter
import com.example.core.common.IdentifierMasker
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme
import com.example.domain.model.AccountCategory
import com.example.domain.model.ConnectedAccount
import com.example.domain.model.ConnectionStatus
import com.example.domain.model.ProviderInfo
import com.example.integrations.ProviderCatalog

@Composable
fun ProviderIcon(
    providerId: String,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val provider = ProviderCatalog.getById(providerId)
    val brandColor = provider?.let { Color(it.brandColorHex) } ?: MaterialTheme.colorScheme.primary
    val shortCode = provider?.shortCode ?: providerId.take(2).uppercase()

    Box(
        modifier = modifier
            .size(size)
            .clip(OneHubCorners.smallControl)
            .background(brandColor.copy(alpha = if (OneHubTheme.colors.isDark) 0.22f else 0.14f))
            .border(
                width = 1.dp,
                color = brandColor.copy(alpha = 0.35f),
                shape = OneHubCorners.smallControl
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = shortCode,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = if (OneHubTheme.colors.isDark) {
                Color.LerpCompat(brandColor, Color.White, 0.35f)
            } else {
                brandColor
            }
        )
    }
}

private fun Color.Companion.LerpCompat(start: Color, stop: Color, fraction: Float): Color {
    return Color(
        red = start.red + (stop.red - start.red) * fraction,
        green = start.green + (stop.green - start.green) * fraction,
        blue = start.blue + (stop.blue - start.blue) * fraction,
        alpha = start.alpha + (stop.alpha - start.alpha) * fraction
    )
}

@Composable
fun AccountAvatar(
    displayName: String,
    colorHex: Long,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    providerBadgeId: String? = null
) {
    val baseColor = Color(colorHex)
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(baseColor.copy(alpha = 0.2f))
                .border(1.dp, baseColor.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = IdentifierMasker.initials(displayName),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (OneHubTheme.colors.isDark) {
                    Color.LerpCompat(baseColor, Color.White, 0.45f)
                } else {
                    baseColor
                }
            )
        }
        if (providerBadgeId != null) {
            val provider = ProviderCatalog.getById(providerBadgeId)
            val badgeColor = provider?.let { Color(it.brandColorHex) } ?: MaterialTheme.colorScheme.primary
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(badgeColor)
                    .border(2.dp, OneHubTheme.colors.surface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (provider?.shortCode ?: "?").take(1),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun ConnectionStatusBadge(
    status: ConnectionStatus,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val colors = OneHubTheme.colors
    val (fg, bg, icon) = when (status) {
        ConnectionStatus.CONNECTED -> Triple(colors.success, colors.successContainer, Icons.Rounded.CheckCircle)
        ConnectionStatus.EXPIRED -> Triple(colors.warning, colors.warningContainer, Icons.Rounded.Schedule)
        ConnectionStatus.NEEDS_PERMISSION -> Triple(colors.warning, colors.warningContainer, Icons.Rounded.WarningAmber)
        ConnectionStatus.DISCONNECTED -> Triple(colors.textSecondary, colors.divider.copy(alpha = 0.6f), Icons.Rounded.CloudOff)
        ConnectionStatus.ERROR -> Triple(colors.error, colors.errorContainer, Icons.Rounded.ErrorOutline)
    }

    Surface(
        modifier = modifier,
        shape = OneHubCorners.pill,
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(if (compact) 12.dp else 14.dp)
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SyncStatusIndicator(
    lastSyncAt: Long?,
    modifier: Modifier = Modifier,
    isSyncing: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Sync,
            contentDescription = null,
            tint = if (isSyncing) MaterialTheme.colorScheme.primary else OneHubTheme.colors.textSecondary,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = if (isSyncing) "Syncing..." else DateFormatter.relativeTime(lastSyncAt),
            style = MaterialTheme.typography.bodySmall,
            color = if (isSyncing) MaterialTheme.colorScheme.primary else OneHubTheme.colors.textSecondary,
            maxLines = 1
        )
    }
}

@Composable
fun AccountCard(
    account: ConnectedAccount,
    provider: ProviderInfo?,
    category: AccountCategory?,
    hideSensitive: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDisconnectClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSetDefaultClick: (() -> Unit)? = null
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("account_card_${account.id}"),
        shape = OneHubCorners.standardCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(1.dp, OneHubTheme.colors.divider)
    ) {
        Column(modifier = Modifier.padding(OneHubSpacing.cardPadding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AccountAvatar(
                    displayName = account.displayName,
                    colorHex = account.colorHex,
                    size = 46.dp,
                    providerBadgeId = account.providerId
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = account.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = OneHubTheme.colors.textMain,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (account.isDefault) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = "Default account",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = IdentifierMasker.format(account.email, hideSensitive),
                        style = MaterialTheme.typography.bodySmall,
                        color = OneHubTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("favorite_toggle_${account.id}")
                ) {
                    Icon(
                        imageVector = if (account.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (account.isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (account.isFavorite) OneHubTheme.colors.warning else OneHubTheme.colors.textSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("account_menu_${account.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Account options",
                            tint = OneHubTheme.colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = OneHubTheme.colors.elevatedSurface
                    ) {
                        DropdownMenuItem(
                            text = { Text("View details") },
                            onClick = {
                                menuExpanded = false
                                onClick()
                            }
                        )
                        if (!account.isDefault && onSetDefaultClick != null) {
                            DropdownMenuItem(
                                text = { Text("Set as default") },
                                onClick = {
                                    menuExpanded = false
                                    onSetDefaultClick()
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Disconnect",
                                    color = OneHubTheme.colors.error
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDisconnectClick()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ConnectionStatusBadge(status = account.connectionStatus, compact = true)
                    if (category != null) {
                        Surface(
                            shape = OneHubCorners.pill,
                            color = Color(category.colorHex).copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (OneHubTheme.colors.isDark) {
                                    Color.LerpCompat(Color(category.colorHex), Color.White, 0.35f)
                                } else {
                                    Color(category.colorHex)
                                },
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (account.isDemoData) {
                        Surface(
                            shape = OneHubCorners.pill,
                            color = OneHubTheme.colors.warningContainer
                        ) {
                            Text(
                                text = "Demo",
                                style = MaterialTheme.typography.labelSmall,
                                color = OneHubTheme.colors.warning,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text(
                    text = provider?.displayName ?: account.providerId,
                    style = MaterialTheme.typography.labelSmall,
                    color = OneHubTheme.colors.textSecondary
                )
            }
        }
    }
}

@Composable
fun CompactAccountRow(
    account: ConnectedAccount,
    hideSensitive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: @Composable (() -> Unit)? = null
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = OneHubCorners.standardCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(1.dp, OneHubTheme.colors.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AccountAvatar(
                displayName = account.displayName,
                colorHex = account.colorHex,
                size = 40.dp,
                providerBadgeId = account.providerId
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = OneHubTheme.colors.textMain,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = IdentifierMasker.format(account.email, hideSensitive),
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (trailingContent != null) {
                trailingContent()
            } else {
                ConnectionStatusBadge(status = account.connectionStatus, compact = true)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSwitcherSheet(
    accounts: List<ConnectedAccount>,
    selectedAccountId: String?,
    hideSensitive: Boolean,
    onSelectAccount: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Switch account",
                style = MaterialTheme.typography.titleLarge,
                color = OneHubTheme.colors.textMain
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Every record stays scoped to its source account.",
                style = MaterialTheme.typography.bodySmall,
                color = OneHubTheme.colors.textSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                onClick = {
                    onSelectAccount(null)
                    onDismiss()
                },
                shape = OneHubCorners.standardCard,
                color = if (selectedAccountId == null) MaterialTheme.colorScheme.primaryContainer else OneHubTheme.colors.surface,
                border = BorderStroke(
                    1.dp,
                    if (selectedAccountId == null) MaterialTheme.colorScheme.primary else OneHubTheme.colors.divider
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OneHubBrandMark(size = 28.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "All accounts (Unified)",
                            style = MaterialTheme.typography.titleSmall,
                            color = OneHubTheme.colors.textMain
                        )
                        Text(
                            text = "${accounts.size} account(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = OneHubTheme.colors.textSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(accounts, key = { it.id }) { account ->
                    val isSelected = account.id == selectedAccountId
                    CompactAccountRow(
                        account = account,
                        hideSensitive = hideSensitive,
                        onClick = {
                            onSelectAccount(account.id)
                            onDismiss()
                        },
                        trailingContent = {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
