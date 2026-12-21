package com.example.features.notifications

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.common.DateFormatter
import com.example.core.common.OneHubUiState
import com.example.core.designsystem.components.DemoModeBanner
import com.example.core.designsystem.components.EmptyState
import com.example.core.designsystem.components.OneHubTopBar
import com.example.core.designsystem.components.ProviderIcon
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme

@Composable
fun NotificationsScreen(
    uiState: OneHubUiState,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenAccount: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OneHubTheme.colors.background)
    ) {
        OneHubTopBar(
            title = "Notifications",
            subtitle = if (uiState.unreadNotificationCount > 0) {
                "${uiState.unreadNotificationCount} unread"
            } else {
                "All caught up"
            },
            onBackClick = onBack,
            actions = {
                if (uiState.unreadNotificationCount > 0) {
                    IconButton(onClick = onMarkAllRead) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = "Mark all read",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (uiState.notifications.any { it.isDemoData }) {
                item {
                    DemoModeBanner(message = "Showing sample local notifications in Demo Mode.")
                }
            }

            if (uiState.notifications.isEmpty()) {
                item {
                    EmptyState(
                        title = "No notifications",
                        description = "Account health alerts, permission notices, and sync updates will appear here labeled by source account.",
                        icon = Icons.Rounded.NotificationsNone
                    )
                }
            } else {
                items(uiState.notifications, key = { it.id }) { notif ->
                    val account = uiState.accountFor(notif.accountId)
                    Surface(
                        onClick = {
                            onMarkRead(notif.id)
                            if (notif.accountId != null && account != null) {
                                onOpenAccount(notif.accountId)
                            }
                        },
                        shape = OneHubCorners.standardCard,
                        color = OneHubTheme.colors.surface,
                        border = BorderStroke(
                            1.dp,
                            if (!notif.isRead) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            else OneHubTheme.colors.divider
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            ProviderIcon(
                                providerId = notif.providerId ?: "google",
                                size = 38.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (!notif.isRead) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                    Text(
                                        text = notif.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (!notif.isRead) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = OneHubTheme.colors.textMain,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = DateFormatter.relativeTime(notif.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OneHubTheme.colors.textSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = notif.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OneHubTheme.colors.textSecondary
                                )
                                if (account != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Source: ${account.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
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
