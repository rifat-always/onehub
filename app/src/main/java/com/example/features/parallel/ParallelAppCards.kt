package com.example.features.parallel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.database.ClonedAppEntity
import com.example.core.database.ParallelSpaceEntity
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme

@Composable
fun AppAvatar(
    app: ClonedAppEntity,
    size: Dp = 56.dp,
    cornerRadius: Dp = 17.dp
) {
    val brandColor = Color(app.brandColorHex)
    val customBitmap = remember(app.customIconPath) {
        CustomIconHelper.loadBitmap(app.customIconPath)
    }

    when {
        customBitmap != null -> {
            Image(
                bitmap = customBitmap.asImageBitmap(),
                contentDescription = app.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(cornerRadius),
                        ambientColor = brandColor.copy(alpha = 0.35f),
                        spotColor = brandColor.copy(alpha = 0.35f)
                    )
                    .clip(RoundedCornerShape(cornerRadius))
            )
        }
        app.isInstalledApp -> {
            InstalledAppIcon(
                packageName = app.packageName.orEmpty(),
                userSerial = app.userSerial,
                fallbackCode = app.shortCode,
                fallbackColor = brandColor,
                modifier = Modifier.size(size)
            )
        }
        else -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(cornerRadius),
                        ambientColor = brandColor.copy(alpha = 0.4f),
                        spotColor = brandColor.copy(alpha = 0.4f)
                    )
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(
                        Brush.linearGradient(
                            listOf(brandColor, brandColor.copy(alpha = 0.82f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.shortCode,
                    color = Color.White,
                    fontSize = if (app.shortCode.length > 2) 15.sp else 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun RecentAppsStrip(
    recentApps: List<ClonedAppEntity>,
    onOpenApp: (ClonedAppEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "RECENT",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            ),
            color = OneHubTheme.colors.textSecondary,
            modifier = Modifier.padding(horizontal = OneHubSpacing.screenHorizontal)
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = OneHubSpacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(recentApps, key = { "recent_${it.id}" }) { app ->
                Surface(
                    onClick = { onOpenApp(app) },
                    shape = OneHubCorners.pill,
                    color = OneHubTheme.colors.surface,
                    border = BorderStroke(1.dp, OneHubTheme.colors.divider)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppAvatar(app = app, size = 28.dp, cornerRadius = 9.dp)
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BentoAppCard(
    app: ClonedAppEntity,
    space: ParallelSpaceEntity?,
    showSpaceTag: Boolean,
    reorderMode: Boolean,
    canMoveLeft: Boolean,
    canMoveRight: Boolean,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val brandColor = Color(app.brandColorHex)
    val spaceColor = space?.let { Color(it.colorHex) } ?: MaterialTheme.colorScheme.secondary

    Surface(
        shape = OneHubCorners.standardCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(
            width = if (reorderMode) 1.5.dp else 1.dp,
            brush = Brush.verticalGradient(
                listOf(
                    if (reorderMode) MaterialTheme.colorScheme.primary
                    else brandColor.copy(alpha = if (OneHubTheme.colors.isDark) 0.28f else 0.18f),
                    OneHubTheme.colors.divider
                )
            )
        ),
        modifier = Modifier
            .clip(OneHubCorners.standardCard)
            .combinedClickable(
                onClick = { if (!reorderMode) onClick() },
                onLongClick = onLongClick
            )
            .testTag("cloned_app_${app.templateId}_${app.instanceNumber}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            brandColor.copy(alpha = if (OneHubTheme.colors.isDark) 0.16f else 0.08f),
                            Color.Transparent
                        ),
                        radius = 190f
                    )
                )
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                    AppAvatar(app = app, size = 56.dp, cornerRadius = 17.dp)

                    when {
                        app.isLocked -> {
                            CornerBadge(bg = MaterialTheme.colorScheme.primary) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                        app.isInstalledApp && app.userSerial != null -> {
                            CornerBadge(bg = OneHubTheme.colors.success) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkOutline,
                                    contentDescription = "Work profile app",
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                        app.isInstalledApp -> {
                            CornerBadge(
                                bg = OneHubTheme.colors.elevatedSurface,
                                borderColor = OneHubTheme.colors.divider
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Android,
                                    contentDescription = "Installed Android app",
                                    tint = OneHubTheme.colors.success,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                        app.requiresSystemBrowser -> {
                            CornerBadge(
                                bg = OneHubTheme.colors.elevatedSurface,
                                borderColor = OneHubTheme.colors.divider
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = "Opens in system browser",
                                    tint = OneHubTheme.colors.textMain,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                        app.instanceNumber > 1 -> {
                            CornerBadge(bg = spaceColor) {
                                Text(
                                    text = app.instanceNumber.toString(),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                    color = OneHubTheme.colors.textMain,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(3.dp))

                if (reorderMode) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onMoveLeft,
                            enabled = canMoveLeft,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Move earlier",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onMoveRight,
                            enabled = canMoveRight,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Move later",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else if (!app.customBadge.isNullOrBlank()) {
                    Surface(
                        shape = OneHubCorners.pill,
                        color = brandColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = app.customBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = brandColor,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                        )
                    }
                } else if (showSpaceTag && space != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(spaceColor)
                        )
                        Text(
                            text = space.name,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = OneHubTheme.colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = when {
                            app.isInstalledApp && app.userSerial != null -> "Work Sandbox"
                            app.isInstalledApp -> "Shortcut"
                            app.requiresSystemBrowser -> "External"
                            app.isEphemeralSandbox -> "Fresh Exit"
                            else -> "Sandbox"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (!app.isInstalledApp && !app.requiresSystemBrowser) {
                            OneHubTheme.colors.success.copy(alpha = 0.85f)
                        } else {
                            OneHubTheme.colors.textSecondary
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CompactAppRow(
    app: ClonedAppEntity,
    space: ParallelSpaceEntity?,
    reorderMode: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val spaceColor = space?.let { Color(it.colorHex) } ?: MaterialTheme.colorScheme.secondary
    Surface(
        shape = OneHubCorners.standardCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(1.dp, OneHubTheme.colors.divider),
        modifier = Modifier
            .fillMaxWidth()
            .clip(OneHubCorners.standardCard)
            .combinedClickable(
                onClick = { if (!reorderMode) onClick() },
                onLongClick = onLongClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppAvatar(app = app, size = 44.dp, cornerRadius = 13.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = app.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = OneHubTheme.colors.textMain,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (app.isLocked) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    if (!app.customBadge.isNullOrBlank()) {
                        Surface(
                            shape = OneHubCorners.pill,
                            color = Color(app.brandColorHex).copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = app.customBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color(app.brandColorHex),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${space?.name ?: "Space"} • " + when {
                        app.isInstalledApp && app.userSerial != null -> "Work profile"
                        app.isInstalledApp -> "Phone app"
                        app.requiresSystemBrowser -> "System browser"
                        else -> "Isolated web session"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary,
                    maxLines = 1
                )
            }
            if (reorderMode) {
                IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Move up")
                }
                IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Move down")
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(spaceColor)
                )
            }
        }
    }
}

@Composable
private fun BoxScope.CornerBadge(
    bg: Color,
    borderColor: Color = OneHubTheme.colors.surface,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .offset(x = 2.dp, y = 2.dp)
            .size(21.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.5.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun AddBentoTile(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = OneHubCorners.standardCard,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (OneHubTheme.colors.isDark) 0.35f else 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = Modifier.testTag("grid_add_app_tile")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(62.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, OneHubTheme.colors.accent)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add app",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Add App",
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Web / Phone",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = OneHubTheme.colors.textSecondary,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloneOptionsSheet(
    app: ClonedAppEntity,
    spaceName: String,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onCloneAgain: () -> Unit,
    onCustomize: () -> Unit,
    onPinShortcut: () -> Unit,
    onConvertToSandbox: () -> Unit,
    onToggleEphemeral: () -> Unit,
    onClearSession: () -> Unit,
    onRemove: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val canConvertToSandbox = app.isInstalledApp &&
        app.userSerial == null &&
        ParallelCatalog.findByPackageName(app.packageName) != null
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
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                AppAvatar(app = app, size = 48.dp, cornerRadius = 14.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(app.name, style = MaterialTheme.typography.titleLarge, color = OneHubTheme.colors.textMain)
                    Text(
                        text = when {
                            app.isInstalledApp && app.userSerial != null -> "$spaceName • Work profile app"
                            app.isInstalledApp -> "$spaceName • Installed app shortcut"
                            app.requiresSystemBrowser -> "$spaceName • System browser"
                            else -> "$spaceName • Isolated session"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = OneHubTheme.colors.textSecondary
                    )
                }
            }
            OptionRow(Icons.AutoMirrored.Rounded.OpenInNew, "Open", onClick = onOpen)
            if (canConvertToSandbox) {
                OptionRow(
                    icon = Icons.Rounded.ContentCopy,
                    label = "Switch to Fresh Web Sandbox",
                    tint = OneHubTheme.colors.success,
                    onClick = onConvertToSandbox
                )
            }
            OptionRow(Icons.Rounded.Palette, "Customize icon, color, badge & lock", onClick = onCustomize)
            OptionRow(Icons.Rounded.PushPin, "Pin to phone home screen", onClick = onPinShortcut)
            if (app.isInstalledApp) {
                OptionRow(
                    icon = Icons.Rounded.Info,
                    label = "App info",
                    onClick = {
                        onDismiss()
                        InstalledAppsHelper.openAppInfo(context, app.packageName.orEmpty())
                    }
                )
            } else {
                OptionRow(Icons.Rounded.ContentCopy, "Clone again (add duplicate)", onClick = onCloneAgain)
            }
            if (!app.requiresSystemBrowser && !app.isInstalledApp) {
                OptionRow(
                    icon = Icons.Rounded.LockReset,
                    label = if (app.isEphemeralSandbox) "Keep login saved (turn off Fresh Exit)" else "Fresh sandbox on every exit",
                    onClick = onToggleEphemeral
                )
                OptionRow(Icons.Rounded.LockReset, "Clear login session", onClick = onClearSession)
            }
            OptionRow(
                icon = Icons.Rounded.DeleteOutline,
                label = "Remove",
                tint = OneHubTheme.colors.error,
                onClick = onRemove
            )
        }
    }
}

@Composable
private fun OptionRow(
    icon: ImageVector,
    label: String,
    tint: Color = OneHubTheme.colors.textMain,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(OneHubCorners.smallControl)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = tint)
    }
}
