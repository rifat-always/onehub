package com.example.features.parallel

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.database.ClonedAppEntity
import com.example.core.database.ParallelSpaceEntity
import com.example.core.designsystem.components.OneHubBrandMark
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme
import com.example.domain.model.HomeLayoutMode
import java.util.Calendar

@Composable
fun ParallelHomeScreen(
    uiState: ParallelUiState,
    onSelectSpace: (String) -> Unit,
    onToggleVault: () -> Unit,
    onCreateSpace: (name: String, colorHex: Long, isHidden: Boolean, isLocked: Boolean) -> Unit,
    onApplyTemplate: (SpaceTemplatePack) -> Unit,
    onUpdateSpace: (
        spaceId: String,
        name: String,
        colorHex: Long,
        isHidden: Boolean,
        isLocked: Boolean,
        focusMuted: Boolean,
        focusStartHour: Int,
        focusEndHour: Int
    ) -> Unit,
    onToggleSpaceFocusMute: (ParallelSpaceEntity) -> Unit,
    onClearSpaceSessions: (String) -> Unit,
    onDeleteSpace: (spaceId: String) -> Unit,
    onOpenApp: (ClonedAppEntity) -> Unit,
    onAddTemplateClone: (AppTemplate, String?) -> Unit,
    onAddInstalledApp: (InstalledAppItem, String?) -> Unit,
    onAddCustomClone: (name: String, url: String, colorHex: Long, targetSpaceId: String?) -> Unit,
    onCloneExisting: (ClonedAppEntity) -> Unit,
    onCustomizeApp: (
        app: ClonedAppEntity,
        name: String,
        colorHex: Long,
        badge: String?,
        customIconPath: String?,
        isLocked: Boolean
    ) -> Unit,
    onPinShortcut: (ClonedAppEntity) -> Unit,
    onConvertToSandbox: (ClonedAppEntity) -> Unit,
    onToggleEphemeral: (ClonedAppEntity) -> Unit,
    onClearAllSessions: () -> Unit,
    onMoveApp: (appId: String, delta: Int) -> Unit,
    onToggleLayoutMode: () -> Unit,
    onClearAppSession: (ClonedAppEntity) -> Unit,
    onRemoveApp: (ClonedAppEntity) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddAppSheet by remember { mutableStateOf(false) }
    var showAddSpaceSheet by remember { mutableStateOf(false) }
    var showSandboxSheet by remember { mutableStateOf(false) }
    var activeOptionsApp by remember { mutableStateOf<ClonedAppEntity?>(null) }
    var editTargetApp by remember { mutableStateOf<ClonedAppEntity?>(null) }
    var manageTargetSpace by remember { mutableStateOf<ParallelSpaceEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var reorderMode by remember { mutableStateOf(false) }

    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val selectedSpace = remember(uiState.selectedSpaceId, uiState.spaces) {
        if (uiState.selectedSpaceId == "all") null else uiState.spaceFor(uiState.selectedSpaceId)
    }
    val heroAccent by animateColorAsState(
        targetValue = selectedSpace?.let { Color(it.colorHex) } ?: MaterialTheme.colorScheme.primary,
        animationSpec = tween(280),
        label = "hero_accent"
    )
    val isFocusMutedNow = selectedSpace?.let {
        ParallelSafety.isSpaceInFocusMute(it, currentHour)
    } ?: false

    val displayedApps = remember(uiState.visibleApps, searchQuery) {
        if (searchQuery.isBlank()) uiState.visibleApps
        else uiState.visibleApps.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                (it.customBadge?.contains(searchQuery, ignoreCase = true) == true) ||
                (it.packageName?.contains(searchQuery, ignoreCase = true) == true)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OneHubTheme.colors.background)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(10.dp))

            // 1. Atmospheric Hero Card with Vault button & Focus badge
            SpaceHeroCard(
                title = selectedSpace?.name ?: "All Spaces",
                appCount = uiState.visibleApps.size,
                spaceCount = uiState.displayedSpaces.size,
                isIsolated = uiState.multiProfileSupported != false,
                isFocusMuted = isFocusMutedNow,
                hiddenSpacesCount = uiState.hiddenSpacesCount,
                vaultUnlocked = uiState.vaultUnlocked,
                accentColor = heroAccent,
                onVaultClick = onToggleVault,
                onFocusToggle = { selectedSpace?.let(onToggleSpaceFocusMute) },
                onSandboxInfoClick = { showSandboxSheet = true },
                onAddSpaceClick = { showAddSpaceSheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = OneHubSpacing.screenHorizontal)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Frosted Search Capsule
            FrostedSearchCapsule(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = OneHubSpacing.screenHorizontal)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Space Switcher Capsule Strip
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = OneHubSpacing.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    SpaceCapsule(
                        label = "All",
                        count = uiState.availableApps.size,
                        selected = uiState.selectedSpaceId == "all",
                        dotColor = null,
                        isHiddenVault = false,
                        isLocked = false,
                        isMuted = false,
                        accentColor = MaterialTheme.colorScheme.primary,
                        onClick = { onSelectSpace("all") }
                    )
                }
                items(uiState.displayedSpaces, key = { it.id }) { space ->
                    SpaceCapsule(
                        label = space.name,
                        count = uiState.clonedApps.count { it.spaceId == space.id },
                        selected = uiState.selectedSpaceId == space.id,
                        dotColor = Color(space.colorHex),
                        isHiddenVault = space.isHidden,
                        isLocked = space.isLocked,
                        isMuted = ParallelSafety.isSpaceInFocusMute(space, currentHour),
                        accentColor = Color(space.colorHex),
                        onClick = { onSelectSpace(space.id) },
                        onLongClick = { manageTargetSpace = space }
                    )
                }
            }

            // 4. Recent Apps Quick Strip
            if (searchQuery.isBlank() && !reorderMode && uiState.recentApps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                RecentAppsStrip(
                    recentApps = uiState.recentApps,
                    onOpenApp = onOpenApp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Section header with Reorder & Grid/List View controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = OneHubSpacing.screenHorizontal),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedSpace != null) "${selectedSpace.name.uppercase()} APPS" else "ALL APPS & CLONES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    ),
                    color = OneHubTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { reorderMode = !reorderMode },
                        modifier = Modifier.testTag("toggle_reorder_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Reorder apps",
                            tint = if (reorderMode) MaterialTheme.colorScheme.primary else OneHubTheme.colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleLayoutMode,
                        modifier = Modifier.testTag("toggle_layout_mode_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.preferences.homeLayoutMode == HomeLayoutMode.GRID) {
                                Icons.AutoMirrored.Rounded.ViewList
                            } else {
                                Icons.Rounded.GridView
                            },
                            contentDescription = "Switch grid or list view",
                            tint = OneHubTheme.colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 5. Grid or Compact List View
            if (uiState.preferences.homeLayoutMode == HomeLayoutMode.GRID) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 104.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        start = OneHubSpacing.screenHorizontal,
                        end = OneHubSpacing.screenHorizontal,
                        top = 2.dp,
                        bottom = 112.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(displayedApps, key = { _, it -> it.id }) { index, app ->
                        val space = uiState.spaceFor(app.spaceId)
                        BentoAppCard(
                            app = app,
                            space = space,
                            showSpaceTag = uiState.selectedSpaceId == "all" && uiState.displayedSpaces.size > 1,
                            reorderMode = reorderMode,
                            canMoveLeft = index > 0 && searchQuery.isBlank(),
                            canMoveRight = index < displayedApps.lastIndex && searchQuery.isBlank(),
                            onMoveLeft = { onMoveApp(app.id, -1) },
                            onMoveRight = { onMoveApp(app.id, 1) },
                            onClick = { onOpenApp(app) },
                            onLongClick = { activeOptionsApp = app }
                        )
                    }

                    if (searchQuery.isBlank() && !reorderMode) {
                        item(key = "add_bento_tile") {
                            AddBentoTile(onClick = { showAddAppSheet = true })
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        start = OneHubSpacing.screenHorizontal,
                        end = OneHubSpacing.screenHorizontal,
                        top = 2.dp,
                        bottom = 112.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(displayedApps, key = { _, it -> it.id }) { index, app ->
                        CompactAppRow(
                            app = app,
                            space = uiState.spaceFor(app.spaceId),
                            reorderMode = reorderMode,
                            canMoveUp = index > 0 && searchQuery.isBlank(),
                            canMoveDown = index < displayedApps.lastIndex && searchQuery.isBlank(),
                            onMoveUp = { onMoveApp(app.id, -1) },
                            onMoveDown = { onMoveApp(app.id, 1) },
                            onClick = { onOpenApp(app) },
                            onLongClick = { activeOptionsApp = app }
                        )
                    }
                }
            }
        }

        // 6. Floating Glass Bottom Action Dock
        FloatingBottomDock(
            onSpacesClick = {
                searchQuery = ""
                reorderMode = false
                onSelectSpace("all")
            },
            onAddClick = { showAddAppSheet = true },
            onSettingsClick = onOpenSettings,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 14.dp)
        )
    }

    if (showAddAppSheet) {
        AddCloneSheet(
            spaces = uiState.displayedSpaces.ifEmpty { uiState.spaces },
            defaultSpaceId = uiState.selectedSpaceId.takeIf { it != "all" } ?: uiState.displayedSpaces.firstOrNull()?.id,
            onDismiss = { showAddAppSheet = false },
            onSelectTemplate = { template, spaceId ->
                onAddTemplateClone(template, spaceId)
                showAddAppSheet = false
            },
            onSelectInstalledApp = { item, spaceId ->
                onAddInstalledApp(item, spaceId)
                showAddAppSheet = false
            },
            onAddCustom = { name, url, color, spaceId ->
                onAddCustomClone(name, url, color, spaceId)
                showAddAppSheet = false
            }
        )
    }

    if (showAddSpaceSheet) {
        CreateSpaceSheet(
            suggestedName = "Space ${uiState.spaces.size + 1}",
            onDismiss = { showAddSpaceSheet = false },
            onCreate = { name, color, hidden, locked ->
                onCreateSpace(name, color, hidden, locked)
                showAddSpaceSheet = false
            },
            onApplyTemplate = { pack ->
                onApplyTemplate(pack)
                showAddSpaceSheet = false
            }
        )
    }

    activeOptionsApp?.let { app ->
        CloneOptionsSheet(
            app = app,
            spaceName = uiState.spaceFor(app.spaceId)?.name ?: "Space",
            onDismiss = { activeOptionsApp = null },
            onOpen = {
                activeOptionsApp = null
                onOpenApp(app)
            },
            onCloneAgain = {
                activeOptionsApp = null
                onCloneExisting(app)
            },
            onCustomize = {
                activeOptionsApp = null
                editTargetApp = app
            },
            onPinShortcut = {
                activeOptionsApp = null
                onPinShortcut(app)
            },
            onConvertToSandbox = {
                activeOptionsApp = null
                onConvertToSandbox(app)
            },
            onToggleEphemeral = {
                activeOptionsApp = null
                onToggleEphemeral(app)
            },
            onClearSession = {
                activeOptionsApp = null
                onClearAppSession(app)
            },
            onRemove = {
                activeOptionsApp = null
                onRemoveApp(app)
            }
        )
    }

    editTargetApp?.let { app ->
        EditCloneSheet(
            app = app,
            onDismiss = { editTargetApp = null },
            onSave = { name, color, badge, iconPath, locked ->
                onCustomizeApp(app, name, color, badge, iconPath, locked)
                editTargetApp = null
            },
            onPinShortcut = {
                onPinShortcut(it)
            }
        )
    }

    manageTargetSpace?.let { space ->
        SpaceSettingsSheet(
            space = space,
            canDelete = uiState.spaces.size > 1,
            onDismiss = { manageTargetSpace = null },
            onSave = { name, color, hidden, locked, muted, start, end ->
                onUpdateSpace(space.id, name, color, hidden, locked, muted, start, end)
                manageTargetSpace = null
            },
            onClearSessions = {
                onClearSpaceSessions(space.id)
                manageTargetSpace = null
            },
            onDelete = {
                onDeleteSpace(space.id)
                manageTargetSpace = null
            }
        )
    }
    if (showSandboxSheet) {
        SandboxInspectorSheet(
            uiState = uiState,
            onResetAllSandboxes = onClearAllSessions,
            onDismiss = { showSandboxSheet = false }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SpaceHeroCard(
    title: String,
    appCount: Int,
    spaceCount: Int,
    isIsolated: Boolean,
    isFocusMuted: Boolean,
    hiddenSpacesCount: Int,
    vaultUnlocked: Boolean,
    accentColor: Color,
    onVaultClick: () -> Unit,
    onFocusToggle: () -> Unit,
    onSandboxInfoClick: () -> Unit,
    onAddSpaceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.shadow(
            elevation = 14.dp,
            shape = OneHubCorners.featureCard,
            ambientColor = accentColor.copy(alpha = 0.25f),
            spotColor = accentColor.copy(alpha = 0.28f)
        ),
        shape = OneHubCorners.featureCard,
        color = Color(0xFF0A1020),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.22f),
                    accentColor.copy(alpha = 0.35f),
                    Color.White.copy(alpha = 0.06f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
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
                            colors = listOf(
                                Color(0xFF070A14).copy(alpha = 0.88f),
                                Color(0xFF070A14).copy(alpha = 0.52f),
                                accentColor.copy(alpha = 0.14f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(OneHubCorners.pill)
                            .combinedClickable(
                                onClick = {},
                                onLongClick = onVaultClick
                            )
                    ) {
                        OneHubBrandMark(
                            size = 24.dp,
                            ringColor = Color.White,
                            coreColor = Color(0xFF6D9BFF),
                            accentColor = Color(0xFF38BDF8),
                            secondaryColor = Color(0xFFA78BFA)
                        )
                        Text(
                            text = "ONEHUB",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.6.sp
                            ),
                            color = Color.White
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (hiddenSpacesCount > 0 || vaultUnlocked) {
                            Surface(
                                onClick = onVaultClick,
                                shape = OneHubCorners.pill,
                                color = if (vaultUnlocked) Color(0xFFA78BFA).copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.42f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                modifier = Modifier.testTag("vault_toggle_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (vaultUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.VisibilityOff,
                                        contentDescription = "Toggle vault spaces",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (vaultUnlocked) "OPEN" else "VAULT",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        if (isFocusMuted) {
                            Surface(
                                onClick = onFocusToggle,
                                shape = OneHubCorners.pill,
                                color = Color(0xFFF59E0B).copy(alpha = 0.28f),
                                border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsOff,
                                        contentDescription = "Focus mute active",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "MUTE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        } else {
                            Surface(
                                onClick = onSandboxInfoClick,
                                shape = OneHubCorners.pill,
                                color = Color.Black.copy(alpha = 0.42f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                                modifier = Modifier.testTag("hero_sandbox_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(if (isIsolated) Color(0xFF34D399) else Color(0xFFFBBF24))
                                    )
                                    Text(
                                        text = if (isIsolated) "SANDBOX" else "DUAL",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$appCount ${if (appCount == 1) "app" else "apps"}  •  $spaceCount ${if (spaceCount == 1) "space" else "spaces"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }

                    Surface(
                        onClick = onAddSpaceClick,
                        shape = OneHubCorners.pill,
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                        modifier = Modifier.testTag("add_space_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "New space",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Space",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FrostedSearchCapsule(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(48.dp),
        shape = OneHubCorners.pill,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(1.dp, OneHubTheme.colors.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = OneHubTheme.colors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search cloned, badge, or phone apps...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OneHubTheme.colors.textSecondary
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = OneHubTheme.colors.textMain
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
            }
            AnimatedVisibility(visible = query.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = OneHubTheme.colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SpaceCapsule(
    label: String,
    count: Int,
    selected: Boolean,
    dotColor: Color?,
    isHiddenVault: Boolean,
    isLocked: Boolean,
    isMuted: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor else OneHubTheme.colors.surface,
        animationSpec = tween(220),
        label = "pill_bg"
    )
    Surface(
        shape = OneHubCorners.pill,
        color = bgColor,
        border = if (selected) null else BorderStroke(1.dp, OneHubTheme.colors.divider),
        modifier = Modifier
            .clip(OneHubCorners.pill)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isHiddenVault) {
                Icon(
                    imageVector = Icons.Rounded.VisibilityOff,
                    contentDescription = "Hidden vault space",
                    tint = if (selected) Color.White else OneHubTheme.colors.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
            } else if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (selected) Color.White else dotColor)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) Color.White else OneHubTheme.colors.textMain
            )
            if (isLocked) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = if (selected) Color.White else OneHubTheme.colors.textSecondary,
                    modifier = Modifier.size(13.dp)
                )
            }
            if (isMuted) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsOff,
                    contentDescription = "Muted",
                    tint = if (selected) Color.White else Color(0xFFF59E0B),
                    modifier = Modifier.size(13.dp)
                )
            }
            Box(
                modifier = Modifier
                    .clip(OneHubCorners.pill)
                    .background(
                        if (selected) Color.White.copy(alpha = 0.22f)
                        else OneHubTheme.colors.background
                    )
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) Color.White else OneHubTheme.colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun FloatingBottomDock(
    onSpacesClick: () -> Unit,
    onAddClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.shadow(
            elevation = 18.dp,
            shape = OneHubCorners.pill,
            ambientColor = Color.Black.copy(alpha = 0.35f),
            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        ),
        shape = OneHubCorners.pill,
        color = OneHubTheme.colors.elevatedSurface.copy(alpha = if (OneHubTheme.colors.isDark) 0.94f else 0.98f),
        border = BorderStroke(
            1.dp,
            if (OneHubTheme.colors.isDark) Color.White.copy(alpha = 0.12f) else OneHubTheme.colors.divider
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onSpacesClick,
                modifier = Modifier.testTag("dock_spaces_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = "All spaces",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Surface(
                onClick = onAddClick,
                shape = OneHubCorners.pill,
                color = Color.Transparent,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("home_add_clone_button")
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, OneHubTheme.colors.accent)
                            )
                        )
                        .padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add parallel app",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Add App",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("home_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = OneHubTheme.colors.textMain,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
