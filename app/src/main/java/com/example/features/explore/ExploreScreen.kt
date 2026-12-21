package com.example.features.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.common.OneHubUiState
import com.example.core.designsystem.components.OneHubFilterChip
import com.example.core.designsystem.components.OneHubTopBar
import com.example.core.designsystem.components.PermissionExplanationCard
import com.example.core.designsystem.components.PrimaryButton
import com.example.core.designsystem.components.ProviderIcon
import com.example.core.designsystem.components.SearchField
import com.example.core.designsystem.components.SecondaryButton
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme
import com.example.core.security.SafeExternalLauncher
import com.example.domain.model.ProviderAvailability
import com.example.domain.model.ProviderGroup
import com.example.domain.model.ProviderInfo

@Composable
fun ExploreScreen(
    uiState: OneHubUiState,
    onCreateSlotForProvider: (ProviderInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<ProviderGroup?>(null) }
    var selectedProvider by remember { mutableStateOf<ProviderInfo?>(null) }

    val filtered = remember(uiState.providers, searchQuery, selectedGroup) {
        uiState.providers.filter { provider ->
            val matchesGroup = selectedGroup == null || provider.group == selectedGroup
            val matchesQuery = searchQuery.isBlank() ||
                provider.displayName.contains(searchQuery, ignoreCase = true) ||
                provider.summary.contains(searchQuery, ignoreCase = true) ||
                provider.supportedCapabilities.any { it.label.contains(searchQuery, ignoreCase = true) }
            matchesGroup && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OneHubTheme.colors.background)
    ) {
        OneHubTopBar(
            title = "Explore",
            subtitle = "Official provider catalog & capability boundaries"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = OneHubSpacing.screenHorizontal,
                end = OneHubSpacing.screenHorizontal,
                top = 8.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search services or capabilities"
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        OneHubFilterChip(
                            label = "All",
                            selected = selectedGroup == null,
                            count = uiState.providers.size,
                            onClick = { selectedGroup = null }
                        )
                    }
                    items(ProviderGroup.entries) { group ->
                        OneHubFilterChip(
                            label = group.label,
                            selected = selectedGroup == group,
                            count = uiState.providers.count { it.group == group },
                            onClick = { selectedGroup = if (selectedGroup == group) null else group }
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = OneHubCorners.standardCard,
                    color = OneHubTheme.colors.infoContainer,
                    border = BorderStroke(1.dp, OneHubTheme.colors.info.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = OneHubTheme.colors.info,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Every provider lists its exact supported capabilities and setup requirements. ONEHUB never claims live access before OAuth credentials and app reviews are approved.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OneHubTheme.colors.textMain
                        )
                    }
                }
            }

            items(filtered, key = { it.providerId }) { provider ->
                val linkedCount = uiState.accounts.count { it.providerId == provider.providerId }
                ProviderCatalogCard(
                    provider = provider,
                    linkedCount = linkedCount,
                    onClick = { selectedProvider = provider }
                )
            }
        }
    }

    selectedProvider?.let { provider ->
        ProviderDetailSheet(
            provider = provider,
            linkedCount = uiState.accounts.count { it.providerId == provider.providerId },
            onDismiss = { selectedProvider = null },
            onAddSlot = {
                onCreateSlotForProvider(provider)
                selectedProvider = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProviderCatalogCard(
    provider: ProviderInfo,
    linkedCount: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("provider_card_${provider.providerId}"),
        shape = OneHubCorners.standardCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(1.dp, OneHubTheme.colors.divider)
    ) {
        Column(
            modifier = Modifier.padding(OneHubSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderIcon(providerId = provider.providerId, size = 44.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = provider.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = OneHubTheme.colors.textMain
                        )
                        if (linkedCount > 0) {
                            Surface(
                                shape = OneHubCorners.pill,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "$linkedCount added",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = provider.group.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = OneHubTheme.colors.textSecondary
                    )
                }
                AvailabilityChip(provider.availability)
            }

            Text(
                text = provider.summary,
                style = MaterialTheme.typography.bodySmall,
                color = OneHubTheme.colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                provider.supportedCapabilities.take(3).forEach { cap ->
                    Surface(
                        shape = OneHubCorners.smallControl,
                        color = OneHubTheme.colors.background,
                        border = BorderStroke(1.dp, OneHubTheme.colors.divider)
                    ) {
                        Text(
                            text = cap.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = OneHubTheme.colors.textMain,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AvailabilityChip(availability: ProviderAvailability) {
    val bg = when (availability) {
        ProviderAvailability.CONFIG_REQUIRED -> OneHubTheme.colors.warningContainer
        ProviderAvailability.REVIEW_REQUIRED -> OneHubTheme.colors.errorContainer
        ProviderAvailability.LIMITED_API -> OneHubTheme.colors.infoContainer
    }
    val fg = when (availability) {
        ProviderAvailability.CONFIG_REQUIRED -> OneHubTheme.colors.warning
        ProviderAvailability.REVIEW_REQUIRED -> OneHubTheme.colors.error
        ProviderAvailability.LIMITED_API -> OneHubTheme.colors.info
    }
    Surface(shape = OneHubCorners.pill, color = bg) {
        Text(
            text = availability.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProviderDetailSheet(
    provider: ProviderInfo,
    linkedCount: Int,
    onDismiss: () -> Unit,
    onAddSlot: () -> Unit
) {
    val context = LocalContext.current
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderIcon(providerId = provider.providerId, size = 52.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = provider.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = OneHubTheme.colors.textMain
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    AvailabilityChip(provider.availability)
                }
            }

            Text(
                text = provider.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = OneHubTheme.colors.textSecondary
            )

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
                    Text(
                        text = "Planned official capabilities",
                        style = MaterialTheme.typography.titleSmall,
                        color = OneHubTheme.colors.textMain
                    )
                    provider.supportedCapabilities.forEach { cap ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircleOutline,
                                contentDescription = null,
                                tint = OneHubTheme.colors.success,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Column {
                                Text(
                                    text = cap.label,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = OneHubTheme.colors.textMain
                                )
                                Text(
                                    text = cap.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OneHubTheme.colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            PermissionExplanationCard(
                title = "Required OAuth scopes & setup",
                description = provider.setupNotes,
                scopes = provider.requiredScopes,
                icon = Icons.Rounded.Lock
            )

            Surface(
                shape = OneHubCorners.smallControl,
                color = OneHubTheme.colors.warningContainer,
                border = BorderStroke(1.dp, OneHubTheme.colors.warning.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Boundary note: ${provider.limitations}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textMain,
                    modifier = Modifier.padding(12.dp)
                )
            }

            PrimaryButton(
                text = if (linkedCount > 0) "Add another local slot" else "Add local account slot",
                onClick = onAddSlot,
                leadingIcon = Icons.Rounded.Add,
                modifier = Modifier.fillMaxWidth()
            )

            SecondaryButton(
                text = "Open official ${provider.displayName} site",
                onClick = { SafeExternalLauncher.openOfficialSite(context, provider.officialUrl) },
                leadingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
