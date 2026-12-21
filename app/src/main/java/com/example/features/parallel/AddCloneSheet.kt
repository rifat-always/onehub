package com.example.features.parallel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.database.ParallelSpaceEntity
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme

@Composable
fun InstalledAppIcon(
    packageName: String,
    userSerial: Long? = null,
    fallbackCode: String,
    fallbackColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, packageName, userSerial) {
        value = InstalledAppsHelper.loadAppIconBitmap(context, packageName, userSerial)
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!,
            contentDescription = null,
            modifier = modifier.clip(RoundedCornerShape(16.dp))
        )
    } else {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .background(fallbackColor.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = fallbackCode,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCloneSheet(
    spaces: List<ParallelSpaceEntity>,
    defaultSpaceId: String?,
    onDismiss: () -> Unit,
    onSelectTemplate: (AppTemplate, String?) -> Unit,
    onSelectInstalledApp: (InstalledAppItem, String?) -> Unit,
    onAddCustom: (name: String, url: String, colorHex: Long, targetSpaceId: String?) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Sandbox Apps, 1 = Phone Apps, 2 = Custom URL
    var search by remember { mutableStateOf("") }
    var targetSpaceId by remember { mutableStateOf(defaultSpaceId ?: spaces.firstOrNull()?.id) }
    var customName by remember { mutableStateOf("") }
    var customUrl by remember { mutableStateOf("") }
    var customColor by remember { mutableLongStateOf(ParallelCatalog.spaceColors.first()) }
    var pendingSandboxChoice by remember { mutableStateOf<Pair<InstalledAppItem, AppTemplate>?>(null) }

    val installedApps by produceState<List<InstalledAppItem>?>(initialValue = null, selectedTab) {
        if (selectedTab == 1 && value == null) {
            value = InstalledAppsHelper.loadLaunchableApps(context)
        }
    }

    val filteredTemplates = remember(search) {
        if (search.isBlank()) ParallelCatalog.allTemplates
        else ParallelCatalog.allTemplates.filter {
            it.name.contains(search, ignoreCase = true) ||
                it.category.contains(search, ignoreCase = true)
        }
    }

    val filteredInstalled = remember(installedApps, search) {
        val list = installedApps ?: return@remember null
        if (search.isBlank()) list
        else list.filter {
            it.label.contains(search, ignoreCase = true) ||
                it.packageName.contains(search, ignoreCase = true)
        }
    }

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
                text = "Add fresh sandbox app",
                style = MaterialTheme.typography.titleLarge,
                color = OneHubTheme.colors.textMain
            )

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0; search = "" },
                    text = { Text("Sandbox Apps", maxLines = 1) },
                    modifier = Modifier.testTag("add_tab_web")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1; search = "" },
                    text = { Text("Phone Apps", maxLines = 1) },
                    modifier = Modifier.testTag("add_tab_installed")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2; search = "" },
                    text = { Text("Custom URL", maxLines = 1) },
                    modifier = Modifier.testTag("add_tab_custom")
                )
            }

            if (spaces.size > 1) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(spaces, key = { it.id }) { space ->
                        FilterChip(
                            selected = targetSpaceId == space.id,
                            onClick = { targetSpaceId = space.id },
                            label = { Text(space.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search Facebook, WhatsApp, Snapchat...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.height(290.dp)
                    ) {
                        items(filteredTemplates, key = { it.id }) { template ->
                            Column(
                                modifier = Modifier
                                    .clip(OneHubCorners.smallControl)
                                    .clickable { onSelectTemplate(template, targetSpaceId) }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(template.brandColorHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = template.shortCode,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = template.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OneHubTheme.colors.textMain,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (template.requiresSystemBrowser) {
                                    Text(
                                        text = "Browser",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = OneHubTheme.colors.textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    Surface(
                        shape = OneHubCorners.smallControl,
                        color = OneHubTheme.colors.successContainer,
                        border = BorderStroke(1.dp, OneHubTheme.colors.success.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = OneHubTheme.colors.success,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Apps marked Sandbox open completely fresh inside ONEHUB. Native-only apps need Android Work Profile for a 2nd OS copy.",
                                style = MaterialTheme.typography.labelSmall,
                                color = OneHubTheme.colors.textMain,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { InstalledAppsHelper.openSystemDualOrWorkSettings(context) }) {
                                Text("OS Setup", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search installed apps...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (filteredInstalled == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else if (filteredInstalled.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.Android,
                                    contentDescription = null,
                                    tint = OneHubTheme.colors.textSecondary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "No matching apps found",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OneHubTheme.colors.textSecondary
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.height(260.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(
                                items = filteredInstalled,
                                key = { "${it.packageName}_${it.userSerial ?: 0L}" }
                            ) { appItem ->
                                val sandboxMatch = remember(appItem.packageName, appItem.isWorkProfile) {
                                    if (appItem.isWorkProfile) null
                                    else ParallelCatalog.findByPackageName(appItem.packageName)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(OneHubCorners.smallControl)
                                        .background(OneHubTheme.colors.surface)
                                        .clickable {
                                            if (sandboxMatch != null) {
                                                pendingSandboxChoice = appItem to sandboxMatch
                                            } else {
                                                onSelectInstalledApp(appItem, targetSpaceId)
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    InstalledAppIcon(
                                        packageName = appItem.packageName,
                                        userSerial = appItem.userSerial,
                                        fallbackCode = ParallelEngine.formatShortCode(appItem.label),
                                        fallbackColor = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = appItem.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = OneHubTheme.colors.textMain,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            when {
                                                appItem.isWorkProfile -> {
                                                    StatusMiniPill(
                                                        label = "Work",
                                                        bg = OneHubTheme.colors.successContainer,
                                                        fg = OneHubTheme.colors.success,
                                                        icon = Icons.Rounded.WorkOutline
                                                    )
                                                }
                                                sandboxMatch != null -> {
                                                    StatusMiniPill(
                                                        label = "Sandbox",
                                                        bg = OneHubTheme.colors.successContainer,
                                                        fg = OneHubTheme.colors.success,
                                                        icon = Icons.Rounded.VerifiedUser
                                                    )
                                                }
                                                else -> {
                                                    StatusMiniPill(
                                                        label = "Shortcut",
                                                        bg = OneHubTheme.colors.background,
                                                        fg = OneHubTheme.colors.textSecondary,
                                                        icon = Icons.AutoMirrored.Rounded.OpenInNew
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = appItem.packageName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OneHubTheme.colors.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add ${appItem.label}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("App / Site name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customUrl,
                        onValueChange = { customUrl = it },
                        label = { Text("Website URL (e.g., example.com)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ParallelCatalog.spaceColors.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (customColor == hex) 3.dp else 0.dp,
                                        color = OneHubTheme.colors.textMain,
                                        shape = CircleShape
                                    )
                                    .clickable { customColor = hex }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        onClick = { onAddCustom(customName, customUrl, customColor, targetSpaceId) },
                        shape = OneHubCorners.standardCard,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Add fresh sandbox",
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 14.dp)
                        )
                    }
                }
            }
        }
    }

    pendingSandboxChoice?.let { (installed, template) ->
        AlertDialog(
            onDismissRequest = { pendingSandboxChoice = null },
            shape = OneHubCorners.sheetDialog,
            containerColor = OneHubTheme.colors.elevatedSurface,
            title = { Text("How should ${installed.label} open?") },
            text = {
                Text(
                    "Recommended: Add as a Fresh Sandbox Clone so it opens completely separate inside ONEHUB with fresh cookies & login (doesn't touch your main app).",
                    color = OneHubTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingSandboxChoice = null
                        onSelectTemplate(template, targetSpaceId)
                    }
                ) {
                    Text("Fresh Sandbox", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingSandboxChoice = null
                        onSelectInstalledApp(installed, targetSpaceId)
                    }
                ) {
                    Text("Main App Shortcut")
                }
            }
        )
    }
}

@Composable
private fun StatusMiniPill(
    label: String,
    bg: Color,
    fg: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(shape = OneHubCorners.pill, color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(11.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = fg)
        }
    }
}
