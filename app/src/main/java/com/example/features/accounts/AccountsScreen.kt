package com.example.features.accounts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PeopleOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.common.DateFormatter
import com.example.core.common.IdentifierMasker
import com.example.core.common.OneHubUiState
import com.example.core.designsystem.components.AccountAvatar
import com.example.core.designsystem.components.AccountCard
import com.example.core.designsystem.components.ConfirmDisconnectDialog
import com.example.core.designsystem.components.ConnectionStatusBadge
import com.example.core.designsystem.components.DemoModeBanner
import com.example.core.designsystem.components.EmptyState
import com.example.core.designsystem.components.OneHubFilterChip
import com.example.core.designsystem.components.OneHubTopBar
import com.example.core.designsystem.components.PermissionExplanationCard
import com.example.core.designsystem.components.PrimaryButton
import com.example.core.designsystem.components.ProviderIcon
import com.example.core.designsystem.components.SearchField
import com.example.core.designsystem.components.SecondaryButton
import com.example.core.designsystem.theme.AccountColorSwatches
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme
import com.example.core.security.SafeExternalLauncher
import com.example.domain.model.AccountCategory
import com.example.domain.model.ConnectedAccount
import com.example.domain.model.ConnectionStatus
import com.example.domain.model.ProviderInfo

@Composable
fun AccountsScreen(
    uiState: OneHubUiState,
    selectedAccountDetailId: String?,
    showAddDialog: Boolean,
    onShowAddDialogChange: (Boolean) -> Unit,
    onSelectAccountDetail: (String?) -> Unit,
    onAddAccount: (providerId: String, displayName: String, identifier: String, categoryId: String?, colorHex: Long, isDemo: Boolean) -> Unit,
    onToggleFavorite: (ConnectedAccount) -> Unit,
    onSetDefault: (String) -> Unit,
    onUpdateMetadata: (accountId: String, displayName: String, categoryId: String?, colorHex: Long) -> Unit,
    onUpdateStatus: (String, ConnectionStatus) -> Unit,
    onDisconnect: (String) -> Unit,
    onEnableDemoMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var selectedProviderFilter by remember { mutableStateOf<String?>(null) }
    var pendingDisconnect by remember { mutableStateOf<ConnectedAccount?>(null) }

    val filteredAccounts = remember(uiState.accounts, searchQuery, selectedCategoryId, selectedProviderFilter) {
        uiState.accounts.filter { account ->
            val matchesCategory = selectedCategoryId == null || account.categoryId == selectedCategoryId
            val matchesProvider = selectedProviderFilter == null || account.providerId == selectedProviderFilter
            val matchesQuery = searchQuery.isBlank() ||
                account.displayName.contains(searchQuery, ignoreCase = true) ||
                (account.email?.contains(searchQuery, ignoreCase = true) == true) ||
                account.providerId.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesProvider && matchesQuery
        }
    }

    val activeProviders = remember(uiState.accounts) {
        uiState.accounts.map { it.providerId }.distinct()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = OneHubTheme.colors.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onShowAddDialogChange(true) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = OneHubCorners.standardCard,
                modifier = Modifier.testTag("accounts_add_fab")
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = "Add account")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            OneHubTopBar(
                title = "Accounts",
                subtitle = "${uiState.accounts.size} total • ${uiState.connectedCount} active"
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = OneHubSpacing.screenHorizontal,
                    end = OneHubSpacing.screenHorizontal,
                    top = 8.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.preferences.demoModeEnabled || uiState.accounts.any { it.isDemoData }) {
                    item {
                        DemoModeBanner()
                    }
                }

                item {
                    SearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Filter accounts by name or provider"
                    )
                }

                // Category filters
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            OneHubFilterChip(
                                label = "All",
                                selected = selectedCategoryId == null && selectedProviderFilter == null,
                                count = uiState.accounts.size,
                                onClick = {
                                    selectedCategoryId = null
                                    selectedProviderFilter = null
                                }
                            )
                        }
                        items(uiState.categories, key = { it.id }) { category ->
                            OneHubFilterChip(
                                label = category.name,
                                selected = selectedCategoryId == category.id,
                                count = uiState.accounts.count { it.categoryId == category.id },
                                onClick = {
                                    selectedCategoryId = if (selectedCategoryId == category.id) null else category.id
                                }
                            )
                        }
                    }
                }

                // Provider filter row when accounts span multiple providers
                if (activeProviders.size > 1) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(activeProviders, key = { it }) { providerId ->
                                val provider = uiState.providerFor(providerId)
                                OneHubFilterChip(
                                    label = provider?.displayName ?: providerId,
                                    selected = selectedProviderFilter == providerId,
                                    onClick = {
                                        selectedProviderFilter = if (selectedProviderFilter == providerId) null else providerId
                                    }
                                )
                            }
                        }
                    }
                }

                if (filteredAccounts.isEmpty()) {
                    item {
                        EmptyState(
                            title = if (uiState.accounts.isEmpty()) "No accounts yet" else "No matching accounts",
                            description = if (uiState.accounts.isEmpty()) {
                                "Add an account slot locally, or turn on Demo Mode to preview isolated multi-account organization."
                            } else {
                                "Try clearing your search or category filter."
                            },
                            icon = Icons.Rounded.PeopleOutline,
                            actionLabel = if (uiState.accounts.isEmpty()) "Add account" else "Clear filters",
                            onActionClick = {
                                if (uiState.accounts.isEmpty()) {
                                    onShowAddDialogChange(true)
                                } else {
                                    searchQuery = ""
                                    selectedCategoryId = null
                                    selectedProviderFilter = null
                                }
                            },
                            secondaryActionLabel = if (uiState.accounts.isEmpty()) "Load Demo Samples" else null,
                            onSecondaryActionClick = if (uiState.accounts.isEmpty()) onEnableDemoMode else null
                        )
                    }
                } else {
                    items(filteredAccounts, key = { it.id }) { account ->
                        AccountCard(
                            account = account,
                            provider = uiState.providerFor(account.providerId),
                            category = uiState.categoryFor(account.categoryId),
                            hideSensitive = uiState.preferences.hideSensitiveIdentifiers,
                            onClick = { onSelectAccountDetail(account.id) },
                            onToggleFavorite = { onToggleFavorite(account) },
                            onSetDefaultClick = { onSetDefault(account.id) },
                            onDisconnectClick = { pendingDisconnect = account }
                        )
                    }
                }
            }
        }
    }

    val detailAccount = uiState.accountFor(selectedAccountDetailId)
    if (detailAccount != null) {
        AccountDetailSheet(
            account = detailAccount,
            provider = uiState.providerFor(detailAccount.providerId),
            categories = uiState.categories,
            hideSensitive = uiState.preferences.hideSensitiveIdentifiers,
            onDismiss = { onSelectAccountDetail(null) },
            onSaveMetadata = { name, catId, color ->
                onUpdateMetadata(detailAccount.id, name, catId, color)
            },
            onSetDefault = { onSetDefault(detailAccount.id) },
            onReconnectNote = {
                onUpdateStatus(
                    detailAccount.id,
                    if (detailAccount.isDemoData) ConnectionStatus.CONNECTED else ConnectionStatus.NEEDS_PERMISSION
                )
            },
            onRequestDisconnect = {
                onSelectAccountDetail(null)
                pendingDisconnect = detailAccount
            }
        )
    }

    if (showAddDialog) {
        AddAccountDialog(
            providers = uiState.providers,
            categories = uiState.categories,
            onDismiss = { onShowAddDialogChange(false) },
            onAdd = { providerId, name, identifier, catId, color, isDemo ->
                onAddAccount(providerId, name, identifier, catId, color, isDemo)
                onShowAddDialogChange(false)
            }
        )
    }

    pendingDisconnect?.let { account ->
        ConfirmDisconnectDialog(
            accountName = account.displayName,
            providerName = uiState.providerFor(account.providerId)?.displayName ?: account.providerId,
            onConfirm = {
                onDisconnect(account.id)
                pendingDisconnect = null
            },
            onDismiss = { pendingDisconnect = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountDetailSheet(
    account: ConnectedAccount,
    provider: ProviderInfo?,
    categories: List<AccountCategory>,
    hideSensitive: Boolean,
    onDismiss: () -> Unit,
    onSaveMetadata: (displayName: String, categoryId: String?, colorHex: Long) -> Unit,
    onSetDefault: () -> Unit,
    onReconnectNote: () -> Unit,
    onRequestDisconnect: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isEditing by remember { mutableStateOf(false) }
    var editedName by remember(account) { mutableStateOf(account.displayName) }
    var editedCategory by remember(account) { mutableStateOf(account.categoryId) }
    var editedColor by remember(account) { mutableLongStateOf(account.colorHex) }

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AccountAvatar(
                    displayName = account.displayName,
                    colorHex = account.colorHex,
                    size = 54.dp,
                    providerBadgeId = account.providerId
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = account.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = OneHubTheme.colors.textMain
                    )
                    Text(
                        text = IdentifierMasker.format(account.email, hideSensitive),
                        style = MaterialTheme.typography.bodySmall,
                        color = OneHubTheme.colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ConnectionStatusBadge(status = account.connectionStatus, compact = true)
                }
            }

            if (isEditing) {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    label = { Text("Local account label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = OneHubTheme.colors.textSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories, key = { it.id }) { cat ->
                        OneHubFilterChip(
                            label = cat.name,
                            selected = editedCategory == cat.id,
                            onClick = { editedCategory = if (editedCategory == cat.id) null else cat.id }
                        )
                    }
                }
                Text(
                    text = "Accent color",
                    style = MaterialTheme.typography.labelMedium,
                    color = OneHubTheme.colors.textSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AccountColorSwatches.forEach { swatch ->
                        val hex = swatch.toArgb().toLong() and 0xFFFFFFFFL
                        val selected = editedColor == hex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) OneHubTheme.colors.textMain else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { editedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected color",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton(
                        text = "Cancel",
                        onClick = { isEditing = false },
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryButton(
                        text = "Save changes",
                        onClick = {
                            if (editedName.isNotBlank()) {
                                onSaveMetadata(editedName, editedCategory, editedColor)
                                isEditing = false
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Surface(
                    shape = OneHubCorners.standardCard,
                    color = OneHubTheme.colors.surface,
                    border = BorderStroke(1.dp, OneHubTheme.colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DetailInfoRow("Provider", provider?.displayName ?: account.providerId)
                        DetailInfoRow("Account ID", account.id.take(12) + "…")
                        DetailInfoRow("Last sync", DateFormatter.relativeTime(account.lastSyncAt))
                        DetailInfoRow("Data source", if (account.isDemoData) "Local Demo Mode" else "Local slot (awaiting OAuth)")
                    }
                }

                PermissionExplanationCard(
                    title = if (account.grantedScopes.isEmpty()) "No live scopes granted yet" else "Scopes associated with this slot",
                    description = provider?.setupNotes ?: "Official OAuth configuration required for live API access.",
                    scopes = account.grantedScopes.ifEmpty { provider?.requiredScopes.orEmpty() }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton(
                        text = "Edit label",
                        onClick = { isEditing = true },
                        leadingIcon = Icons.Rounded.Edit,
                        modifier = Modifier.weight(1f)
                    )
                    if (!account.isDefault) {
                        SecondaryButton(
                            text = "Set default",
                            onClick = onSetDefault,
                            leadingIcon = Icons.Rounded.VerifiedUser,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (account.connectionStatus != ConnectionStatus.CONNECTED) {
                    PrimaryButton(
                        text = if (account.isDemoData) "Restore Demo Status" else "Review OAuth Setup",
                        onClick = {
                            if (account.isDemoData) {
                                onReconnectNote()
                            } else if (provider != null) {
                                SafeExternalLauncher.openOfficialSite(context, provider.officialUrl)
                            }
                        },
                        leadingIcon = Icons.Rounded.Refresh,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (provider != null) {
                    SecondaryButton(
                        text = "Open official ${provider.displayName}",
                        onClick = { SafeExternalLauncher.openOfficialSite(context, provider.officialUrl) },
                        leadingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                TextButton(
                    onClick = onRequestDisconnect,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = OneHubTheme.colors.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Disconnect and remove local data",
                        color = OneHubTheme.colors.error,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = OneHubTheme.colors.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = OneHubTheme.colors.textMain
        )
    }
}

@Composable
fun AddAccountDialog(
    providers: List<ProviderInfo>,
    categories: List<AccountCategory>,
    onDismiss: () -> Unit,
    onAdd: (providerId: String, displayName: String, identifier: String, categoryId: String?, colorHex: Long, isDemo: Boolean) -> Unit
) {
    var selectedProviderId by remember { mutableStateOf(providers.firstOrNull()?.providerId ?: "gmail") }
    var label by remember { mutableStateOf("") }
    var identifier by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf(categories.firstOrNull()?.id) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val selectedProvider = providers.firstOrNull { it.providerId == selectedProviderId }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = OneHubCorners.sheetDialog,
        containerColor = OneHubTheme.colors.elevatedSurface,
        title = {
            Text(
                text = "Add account slot",
                style = MaterialTheme.typography.titleLarge,
                color = OneHubTheme.colors.textMain
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Live OAuth isn't configured in Phase 1. Create a local account slot (or Demo entry) without entering any password.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(providers, key = { it.providerId }) { provider ->
                        OneHubFilterChip(
                            label = provider.displayName,
                            selected = selectedProviderId == provider.providerId,
                            onClick = { selectedProviderId = provider.providerId }
                        )
                    }
                }
                if (selectedProvider != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProviderIcon(providerId = selectedProvider.providerId, size = 30.dp)
                        Text(
                            text = selectedProvider.availability.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = OneHubTheme.colors.warning
                        )
                    }
                }
                OutlinedTextField(
                    value = label,
                    onValueChange = {
                        label = it
                        errorText = null
                    },
                    label = { Text("Display label (e.g., Work Mail)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_account_label_input")
                )
                OutlinedTextField(
                    value = identifier,
                    onValueChange = { identifier = it },
                    label = { Text("Identifier (optional, e.g., name@example.com)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_account_identifier_input")
                )
                if (categories.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories, key = { it.id }) { cat ->
                            OneHubFilterChip(
                                label = cat.name,
                                selected = selectedCategoryId == cat.id,
                                onClick = { selectedCategoryId = cat.id }
                            )
                        }
                    }
                }
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = OneHubTheme.colors.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (label.isBlank()) {
                        errorText = "Please enter a display label."
                    } else {
                        val colorHex = selectedProvider?.brandColorHex ?: 0xFF405BC5
                        onAdd(selectedProviderId, label, identifier, selectedCategoryId, colorHex, false)
                    }
                },
                modifier = Modifier.testTag("add_account_confirm_button")
            ) {
                Text("Save slot", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = OneHubTheme.colors.textSecondary)
            }
        }
    )
}
