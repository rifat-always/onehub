package com.example.features.inbox

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import com.example.core.common.DateFormatter
import com.example.core.common.IdentifierMasker
import com.example.core.common.OneHubUiState
import com.example.core.designsystem.components.AccountAvatar
import com.example.core.designsystem.components.AccountSwitcherSheet
import com.example.core.designsystem.components.DemoModeBanner
import com.example.core.designsystem.components.EmptyState
import com.example.core.designsystem.components.OneHubFilterChip
import com.example.core.designsystem.components.OneHubTopBar
import com.example.core.designsystem.components.PrimaryButton
import com.example.core.designsystem.components.SearchField
import com.example.core.designsystem.components.SecondaryButton
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme
import com.example.domain.model.CachedEmail
import com.example.domain.model.ConnectedAccount

private enum class InboxFilter(val label: String) {
    ALL("Inbox"),
    UNREAD("Unread"),
    STARRED("Starred"),
    SENT("Sent"),
    DRAFT("Drafts"),
    ARCHIVE("Archive")
}

@Composable
fun InboxScreen(
    uiState: OneHubUiState,
    onToggleUnread: (CachedEmail) -> Unit,
    onMarkRead: (String) -> Unit,
    onToggleStarred: (CachedEmail) -> Unit,
    onArchive: (String) -> Unit,
    onSaveMessage: (accountId: String, recipient: String, subject: String, body: String, asDraft: Boolean) -> Unit,
    onEnableDemoMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(InboxFilter.ALL) }
    var selectedAccountId by remember { mutableStateOf<String?>(null) }
    var showAccountSwitcher by remember { mutableStateOf(false) }
    var openedEmail by remember { mutableStateOf<CachedEmail?>(null) }
    var showComposeDialog by remember { mutableStateOf(false) }
    var replySeed by remember { mutableStateOf<CachedEmail?>(null) }

    val selectedAccount = uiState.accountFor(selectedAccountId)
    val mailAccounts = remember(uiState.accounts) {
        uiState.accounts.filter { it.providerId == "gmail" || it.providerId == "microsoft" || it.providerId == "yahoo" }
            .ifEmpty { uiState.accounts }
    }

    val filteredEmails = remember(uiState.emails, searchQuery, selectedFilter, selectedAccountId) {
        uiState.emails.filter { mail ->
            val matchesAccount = selectedAccountId == null || mail.accountId == selectedAccountId
            val matchesFilter = when (selectedFilter) {
                InboxFilter.ALL -> mail.folder == "INBOX"
                InboxFilter.UNREAD -> mail.folder == "INBOX" && mail.isUnread
                InboxFilter.STARRED -> mail.isStarred && mail.folder != "ARCHIVE"
                InboxFilter.SENT -> mail.folder == "SENT"
                InboxFilter.DRAFT -> mail.folder == "DRAFT"
                InboxFilter.ARCHIVE -> mail.folder == "ARCHIVE"
            }
            val matchesQuery = searchQuery.isBlank() ||
                mail.subject.contains(searchQuery, ignoreCase = true) ||
                mail.senderName.contains(searchQuery, ignoreCase = true) ||
                mail.snippet.contains(searchQuery, ignoreCase = true)
            matchesAccount && matchesFilter && matchesQuery
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = OneHubTheme.colors.background,
        floatingActionButton = {
            if (mailAccounts.isNotEmpty()) {
                FloatingActionButton(
                    onClick = {
                        replySeed = null
                        showComposeDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = OneHubCorners.standardCard,
                    modifier = Modifier.testTag("inbox_compose_fab")
                ) {
                    Icon(imageVector = Icons.Rounded.Edit, contentDescription = "Compose draft")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            OneHubTopBar(
                title = "Inbox",
                subtitle = selectedAccount?.displayName ?: "Unified view • Every message labeled by account",
                actions = {
                    if (uiState.accounts.isNotEmpty()) {
                        IconButton(
                            onClick = { showAccountSwitcher = true },
                            modifier = Modifier.testTag("inbox_account_switcher_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = "Switch inbox account",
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
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (uiState.preferences.demoModeEnabled || uiState.emails.any { it.isDemoData }) {
                    item {
                        DemoModeBanner(
                            message = "Demo Inbox — Sample local threads only. Live Gmail API requires OAuth setup."
                        )
                    }
                } else {
                    item {
                        Surface(
                            shape = OneHubCorners.smallControl,
                            color = OneHubTheme.colors.infoContainer,
                            border = BorderStroke(1.dp, OneHubTheme.colors.info.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Gmail live sync is not configured in Phase 1. No fabricated emails are shown unless you enable Demo Mode.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OneHubTheme.colors.textMain,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                item {
                    SearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search subject, sender, or snippet"
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(InboxFilter.entries) { filter ->
                            val count = when (filter) {
                                InboxFilter.ALL -> uiState.emails.count {
                                    it.folder == "INBOX" && (selectedAccountId == null || it.accountId == selectedAccountId)
                                }
                                InboxFilter.UNREAD -> uiState.emails.count {
                                    it.folder == "INBOX" && it.isUnread && (selectedAccountId == null || it.accountId == selectedAccountId)
                                }
                                else -> null
                            }
                            OneHubFilterChip(
                                label = filter.label,
                                selected = selectedFilter == filter,
                                count = count,
                                onClick = { selectedFilter = filter }
                            )
                        }
                    }
                }

                if (filteredEmails.isEmpty()) {
                    item {
                        EmptyState(
                            title = if (uiState.emails.isEmpty()) "Inbox is empty" else "No messages here",
                            description = if (uiState.emails.isEmpty()) {
                                "Connect Gmail once OAuth credentials are configured in Phase 3, or load clearly labeled Demo Mode sample messages to preview the unified inbox."
                            } else {
                                "Try switching folders, clearing search, or viewing all accounts."
                            },
                            icon = Icons.Rounded.Inbox,
                            actionLabel = if (uiState.emails.isEmpty()) "Load Demo Mode Samples" else "Reset filters",
                            onActionClick = {
                                if (uiState.emails.isEmpty()) {
                                    onEnableDemoMode()
                                } else {
                                    searchQuery = ""
                                    selectedFilter = InboxFilter.ALL
                                    selectedAccountId = null
                                }
                            }
                        )
                    }
                } else {
                    items(filteredEmails, key = { it.id }) { email ->
                        val sourceAccount = uiState.accountFor(email.accountId)
                        EmailListCard(
                            email = email,
                            sourceAccount = sourceAccount,
                            onClick = {
                                openedEmail = email
                                if (email.isUnread) onMarkRead(email.id)
                            },
                            onToggleStar = { onToggleStarred(email) }
                        )
                    }
                }
            }
        }
    }

    if (showAccountSwitcher) {
        AccountSwitcherSheet(
            accounts = uiState.accounts,
            selectedAccountId = selectedAccountId,
            hideSensitive = uiState.preferences.hideSensitiveIdentifiers,
            onSelectAccount = { selectedAccountId = it },
            onDismiss = { showAccountSwitcher = false }
        )
    }

    openedEmail?.let { current ->
        val latest = uiState.emails.firstOrNull { it.id == current.id } ?: current
        EmailDetailSheet(
            email = latest,
            sourceAccount = uiState.accountFor(latest.accountId),
            hideSensitive = uiState.preferences.hideSensitiveIdentifiers,
            onDismiss = { openedEmail = null },
            onToggleUnread = { onToggleUnread(latest) },
            onToggleStar = { onToggleStarred(latest) },
            onArchive = {
                onArchive(latest.id)
                openedEmail = null
            },
            onReply = {
                replySeed = latest
                openedEmail = null
                showComposeDialog = true
            }
        )
    }

    if (showComposeDialog && mailAccounts.isNotEmpty()) {
        ComposeDialog(
            accounts = mailAccounts,
            initialAccountId = replySeed?.accountId ?: selectedAccountId ?: mailAccounts.first().id,
            initialRecipient = replySeed?.senderEmail ?: "",
            initialSubject = replySeed?.let { "Re: ${it.subject}" } ?: "",
            onDismiss = { showComposeDialog = false },
            onSave = { accountId, recipient, subject, body, asDraft ->
                onSaveMessage(accountId, recipient, subject, body, asDraft)
                showComposeDialog = false
            }
        )
    }
}

@Composable
private fun EmailListCard(
    email: CachedEmail,
    sourceAccount: ConnectedAccount?,
    onClick: () -> Unit,
    onToggleStar: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("email_card_${email.id}"),
        shape = OneHubCorners.standardCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (email.isUnread) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            else OneHubTheme.colors.divider
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Visible source-account badge row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (email.isUnread) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                    Surface(
                        shape = OneHubCorners.pill,
                        color = Color(sourceAccount?.colorHex ?: 0xFF405BC5).copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = sourceAccount?.displayName ?: "Account",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (email.isDemoData) {
                        Text(
                            text = "Demo",
                            style = MaterialTheme.typography.labelSmall,
                            color = OneHubTheme.colors.warning
                        )
                    }
                }
                Text(
                    text = DateFormatter.shortTimeOrDate(email.receivedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = OneHubTheme.colors.textSecondary
                )
            }

            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = email.senderName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (email.isUnread) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = OneHubTheme.colors.textMain,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = email.subject,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (email.isUnread) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = OneHubTheme.colors.textMain,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = email.snippet,
                        style = MaterialTheme.typography.bodySmall,
                        color = OneHubTheme.colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onToggleStar) {
                    Icon(
                        imageVector = if (email.isStarred) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (email.isStarred) "Unstar message" else "Star message",
                        tint = if (email.isStarred) OneHubTheme.colors.warning else OneHubTheme.colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (email.hasAttachment && !email.attachmentName.isNullOrBlank()) {
                Surface(
                    shape = OneHubCorners.smallControl,
                    color = OneHubTheme.colors.background,
                    border = BorderStroke(1.dp, OneHubTheme.colors.divider)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AttachFile,
                            contentDescription = "Attachment",
                            tint = OneHubTheme.colors.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = email.attachmentName,
                            style = MaterialTheme.typography.labelSmall,
                            color = OneHubTheme.colors.textMain,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmailDetailSheet(
    email: CachedEmail,
    sourceAccount: ConnectedAccount?,
    hideSensitive: Boolean,
    onDismiss: () -> Unit,
    onToggleUnread: () -> Unit,
    onToggleStar: () -> Unit,
    onArchive: () -> Unit,
    onReply: () -> Unit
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = OneHubSpacing.screenHorizontal)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = email.subject,
                style = MaterialTheme.typography.titleLarge,
                color = OneHubTheme.colors.textMain
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AccountAvatar(
                    displayName = email.senderName,
                    colorHex = sourceAccount?.colorHex ?: 0xFF405BC5,
                    size = 40.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = email.senderName,
                        style = MaterialTheme.typography.titleSmall,
                        color = OneHubTheme.colors.textMain
                    )
                    Text(
                        text = "To: ${sourceAccount?.displayName ?: "Account"} (${IdentifierMasker.format(email.recipientEmail, hideSensitive)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = OneHubTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onToggleStar) {
                    Icon(
                        imageVector = if (email.isStarred) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Star",
                        tint = if (email.isStarred) OneHubTheme.colors.warning else OneHubTheme.colors.textSecondary
                    )
                }
                IconButton(onClick = onToggleUnread) {
                    Icon(
                        imageVector = if (email.isUnread) Icons.Outlined.MarkEmailRead else Icons.Outlined.MarkEmailUnread,
                        contentDescription = "Toggle read status",
                        tint = OneHubTheme.colors.textMain
                    )
                }
                IconButton(onClick = onArchive) {
                    Icon(
                        imageVector = Icons.Outlined.Archive,
                        contentDescription = "Archive",
                        tint = OneHubTheme.colors.textMain
                    )
                }
            }

            Surface(
                shape = OneHubCorners.standardCard,
                color = OneHubTheme.colors.surface,
                border = BorderStroke(1.dp, OneHubTheme.colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = email.bodyPreview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OneHubTheme.colors.textMain,
                    modifier = Modifier.padding(16.dp)
                )
            }

            PrimaryButton(
                text = "Reply (saves locally in Demo)",
                onClick = onReply,
                leadingIcon = Icons.Rounded.Reply,
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryButton(
                text = "Close",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ComposeDialog(
    accounts: List<ConnectedAccount>,
    initialAccountId: String,
    initialRecipient: String,
    initialSubject: String,
    onDismiss: () -> Unit,
    onSave: (accountId: String, recipient: String, subject: String, body: String, asDraft: Boolean) -> Unit
) {
    var fromId by remember { mutableStateOf(initialAccountId) }
    var recipient by remember { mutableStateOf(initialRecipient) }
    var subject by remember { mutableStateOf(initialSubject) }
    var body by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = OneHubCorners.sheetDialog,
        containerColor = OneHubTheme.colors.elevatedSurface,
        title = { Text("Compose message (Local)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Live email sending requires verified Gmail OAuth. Messages saved here remain strictly local on your device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(accounts, key = { it.id }) { account ->
                        OneHubFilterChip(
                            label = account.displayName,
                            selected = fromId == account.id,
                            onClick = { fromId = account.id }
                        )
                    }
                }
                OutlinedTextField(
                    value = recipient,
                    onValueChange = {
                        recipient = it
                        error = null
                    },
                    label = { Text("To") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Message") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = OneHubTheme.colors.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (recipient.isBlank()) {
                        error = "Enter a recipient."
                    } else {
                        onSave(fromId, recipient, subject, body, false)
                    }
                }
            ) {
                Text("Save Demo Sent")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onSave(fromId, recipient.ifBlank { "draft@example.com" }, subject, body, true)
                }
            ) {
                Text("Save Draft")
            }
        }
    )
}
