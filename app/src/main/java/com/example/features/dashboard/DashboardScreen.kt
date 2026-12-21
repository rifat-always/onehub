package com.example.features.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.common.DateFormatter
import com.example.core.common.IdentifierMasker
import com.example.core.common.OneHubUiState
import com.example.core.designsystem.components.AccountAvatar
import com.example.core.designsystem.components.CompactAccountRow
import com.example.core.designsystem.components.ConnectionStatusBadge
import com.example.core.designsystem.components.DemoModeBanner
import com.example.core.designsystem.components.EmptyState
import com.example.core.designsystem.components.OneHubTopBar
import com.example.core.designsystem.components.SectionHeader
import com.example.core.designsystem.components.SkeletonCard
import com.example.core.designsystem.components.SyncStatusIndicator
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme
import com.example.domain.model.ConnectedAccount
import java.util.Calendar

@Composable
fun DashboardScreen(
    uiState: OneHubUiState,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenInbox: () -> Unit,
    onOpenExplore: () -> Unit,
    onAddAccount: () -> Unit,
    onAccountClick: (String) -> Unit,
    onRunHealthCheck: () -> Unit,
    onEnableDemoMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OneHubTheme.colors.background)
    ) {
        // 1. Top app bar with ONEHUB identity, search, notification shortcut, settings shortcut
        OneHubTopBar(
            title = "ONEHUB",
            showBrandMark = true,
            actions = {
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("home_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search providers and accounts",
                        tint = OneHubTheme.colors.textMain
                    )
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("home_notifications_button")
                ) {
                    if (uiState.unreadNotificationCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ) {
                                    Text(uiState.unreadNotificationCount.toString())
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifications",
                                tint = OneHubTheme.colors.textMain
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = OneHubTheme.colors.textMain
                        )
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = OneHubTheme.colors.textMain
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = OneHubSpacing.screenHorizontal,
                end = OneHubSpacing.screenHorizontal,
                top = 8.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(OneHubSpacing.section)
        ) {
            // Optional Demo Mode banner
            if (uiState.preferences.demoModeEnabled || uiState.accounts.any { it.isDemoData }) {
                item {
                    DemoModeBanner(
                        onActionClick = onOpenSettings,
                        actionLabel = "Settings"
                    )
                }
            }

            // 2. Greeting and concise dashboard title
            item {
                Column {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OneHubTheme.colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Your account workspace",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OneHubTheme.colors.textMain
                    )
                }
            }

            // 3. Connected account overview
            item {
                if (uiState.isLoading) {
                    SkeletonCard()
                } else {
                    OverviewSummaryCard(
                        totalAccounts = uiState.accounts.size,
                        connectedCount = uiState.connectedCount,
                        attentionCount = uiState.attentionCount,
                        unreadInboxCount = uiState.unreadEmailCount,
                        hasAccounts = uiState.accounts.isNotEmpty(),
                        lastSyncAt = uiState.preferences.lastGlobalSyncAt,
                        isSyncing = uiState.isSyncing,
                        onSyncClick = onRunHealthCheck,
                        onInboxClick = onOpenInbox
                    )
                }
            }

            // 4. Quick action row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.Add,
                        label = "Add",
                        onClick = onAddAccount,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_add")
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Inbox,
                        label = "Inbox",
                        onClick = onOpenInbox,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_inbox")
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Explore,
                        label = "Explore",
                        onClick = onOpenExplore,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_explore")
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Refresh,
                        label = "Check",
                        onClick = onRunHealthCheck,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_sync")
                    )
                }
            }

            // Empty workspace prompt if zero accounts exist
            if (!uiState.isLoading && uiState.accounts.isEmpty()) {
                item {
                    EmptyState(
                        title = "No accounts added yet",
                        description = "Live OAuth providers are ready to be configured in later phases. You can add local account slots now or turn on Demo Mode to preview the full interface.",
                        icon = Icons.Rounded.Explore,
                        actionLabel = "Load Demo Mode Samples",
                        onActionClick = onEnableDemoMode,
                        secondaryActionLabel = "Browse Provider Catalog",
                        onSecondaryActionClick = onOpenExplore
                    )
                }
            } else {
                // 5. Favorites
                if (uiState.favoriteAccounts.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionHeader(
                                title = "Favorites",
                                actionLabel = "All",
                                onActionClick = onOpenAccounts
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(uiState.favoriteAccounts, key = { it.id }) { account ->
                                    FavoriteAccountTile(
                                        account = account,
                                        hideSensitive = uiState.preferences.hideSensitiveIdentifiers,
                                        onClick = { onAccountClick(account.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 6. Recent accounts
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "Recent accounts",
                            actionLabel = "View all",
                            onActionClick = onOpenAccounts
                        )
                        uiState.accounts.take(4).forEach { account ->
                            CompactAccountRow(
                                account = account,
                                hideSensitive = uiState.preferences.hideSensitiveIdentifiers,
                                onClick = { onAccountClick(account.id) }
                            )
                        }
                    }
                }

                // 7. Account health and sync summary
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(title = "Connection health")
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = OneHubCorners.standardCard,
                            color = OneHubTheme.colors.surface,
                            border = BorderStroke(1.dp, OneHubTheme.colors.divider)
                        ) {
                            Column(
                                modifier = Modifier.padding(OneHubSpacing.cardPadding),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                HealthRow(
                                    icon = Icons.Rounded.CheckCircle,
                                    tint = OneHubTheme.colors.success,
                                    label = "Active connections",
                                    value = "${uiState.connectedCount} of ${uiState.accounts.size}"
                                )
                                HealthRow(
                                    icon = Icons.Rounded.WarningAmber,
                                    tint = if (uiState.attentionCount > 0) OneHubTheme.colors.warning else OneHubTheme.colors.textSecondary,
                                    label = "Needs attention or permission",
                                    value = uiState.attentionCount.toString()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Last local check",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OneHubTheme.colors.textSecondary
                                    )
                                    SyncStatusIndicator(
                                        lastSyncAt = uiState.preferences.lastGlobalSyncAt,
                                        isSyncing = uiState.isSyncing
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 8. Recent activity
            if (uiState.recentActivities.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = "Recent activity")
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = OneHubCorners.standardCard,
                            color = OneHubTheme.colors.surface,
                            border = BorderStroke(1.dp, OneHubTheme.colors.divider)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                uiState.recentActivities.take(4).forEach { log ->
                                    val account = uiState.accountFor(log.accountId)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.History,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = log.action,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = OneHubTheme.colors.textMain
                                            )
                                            Text(
                                                text = if (account != null) "${account.displayName} • ${log.detail}" else log.detail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OneHubTheme.colors.textSecondary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = DateFormatter.relativeTime(log.createdAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OneHubTheme.colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewSummaryCard(
    totalAccounts: Int,
    connectedCount: Int,
    attentionCount: Int,
    unreadInboxCount: Int,
    hasAccounts: Boolean,
    lastSyncAt: Long?,
    isSyncing: Boolean,
    onSyncClick: () -> Unit,
    onInboxClick: () -> Unit
) {
    val gradientColors = if (OneHubTheme.colors.isDark) {
        listOf(Color(0xFF1A2544), Color(0xFF141C2E))
    } else {
        listOf(Color(0xFF334DB5), Color(0xFF4F69D6))
    }
    val onCardText = if (OneHubTheme.colors.isDark) OneHubTheme.colors.textMain else Color.White
    val onCardSecondary = if (OneHubTheme.colors.isDark) OneHubTheme.colors.textSecondary else Color.White.copy(alpha = 0.8f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = OneHubCorners.featureCard,
        color = Color.Transparent,
        border = BorderStroke(
            1.dp,
            if (OneHubTheme.colors.isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
            else Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradientColors))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "Connected hub",
                            style = MaterialTheme.typography.labelMedium,
                            color = onCardSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (hasAccounts) "$totalAccounts ${if (totalAccounts == 1) "account" else "accounts"}" else "Ready to connect",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = onCardText
                        )
                    }
                    Surface(
                        onClick = onSyncClick,
                        shape = OneHubCorners.pill,
                        color = Color.White.copy(alpha = if (OneHubTheme.colors.isDark) 0.08f else 0.18f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Run local check",
                                tint = onCardText,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isSyncing) "Checking..." else "Check",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = onCardText
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OverviewMetric(
                        label = "Active",
                        value = if (hasAccounts) connectedCount.toString() else "—",
                        textColor = onCardText,
                        secondaryColor = onCardSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    OverviewMetric(
                        label = "Attention",
                        value = if (hasAccounts) attentionCount.toString() else "—",
                        textColor = onCardText,
                        secondaryColor = onCardSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = onInboxClick,
                        color = Color.Transparent,
                        modifier = Modifier.weight(1f)
                    ) {
                        OverviewMetric(
                            label = "Unread mail",
                            value = if (hasAccounts) unreadInboxCount.toString() else "—",
                            textColor = onCardText,
                            secondaryColor = onCardSecondary
                        )
                    }
                }

                Text(
                    text = if (lastSyncAt != null) "Last checked ${DateFormatter.relativeTime(lastSyncAt)}" else "Local-first storage • Live OAuth pending setup",
                    style = MaterialTheme.typography.labelSmall,
                    color = onCardSecondary
                )
            }
        }
    }
}

@Composable
private fun OverviewMetric(
    label: String,
    value: String,
    textColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(OneHubCorners.smallControl)
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = textColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = secondaryColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = OneHubCorners.standardCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(1.dp, OneHubTheme.colors.divider)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(OneHubCorners.smallControl)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = OneHubTheme.colors.textMain,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FavoriteAccountTile(
    account: ConnectedAccount,
    hideSensitive: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.width(176.dp),
        shape = OneHubCorners.standardCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(1.dp, OneHubTheme.colors.divider)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AccountAvatar(
                    displayName = account.displayName,
                    colorHex = account.colorHex,
                    size = 40.dp,
                    providerBadgeId = account.providerId
                )
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Favorite",
                    tint = OneHubTheme.colors.warning,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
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
            ConnectionStatusBadge(status = account.connectionStatus, compact = true)
        }
    }
}

@Composable
private fun HealthRow(
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = OneHubTheme.colors.textMain
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = OneHubTheme.colors.textMain
        )
    }
}
