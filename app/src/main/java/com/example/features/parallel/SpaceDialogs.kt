package com.example.features.parallel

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.database.ParallelSpaceEntity
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSpaceSheet(
    suggestedName: String,
    onDismiss: () -> Unit,
    onCreate: (name: String, colorHex: Long, isHidden: Boolean, isLocked: Boolean) -> Unit,
    onApplyTemplate: (SpaceTemplatePack) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(suggestedName) }
    var colorHex by remember { mutableLongStateOf(ParallelCatalog.spaceColors[2]) }
    var isHidden by remember { mutableStateOf(false) }
    var isLocked by remember { mutableStateOf(false) }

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
                text = "New Space",
                style = MaterialTheme.typography.titleLarge,
                color = OneHubTheme.colors.textMain
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Space name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_space_name_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ParallelCatalog.spaceColors.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (colorHex == hex) 2.5.dp else 0.dp,
                                color = OneHubTheme.colors.textMain,
                                shape = CircleShape
                            )
                            .clickable { colorHex = hex }
                    )
                }
            }

            ToggleOptionRow(
                icon = Icons.Rounded.VisibilityOff,
                title = "Hidden Vault Space",
                subtitle = "Hide from home screen until Vault is unlocked",
                checked = isHidden,
                onCheckedChange = {
                    isHidden = it
                    if (it) isLocked = true
                }
            )
            ToggleOptionRow(
                icon = Icons.Rounded.Lock,
                title = "Lock space",
                subtitle = "Require PIN or biometric to enter",
                checked = isLocked,
                onCheckedChange = { isLocked = it }
            )

            Button(
                onClick = { onCreate(name, colorHex, isHidden, isLocked) },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("create_space_confirm_button")
            ) {
                Text(if (isHidden) "Create hidden space" else "Create space")
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "OR START FROM A TEMPLATE PACK",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = OneHubTheme.colors.textSecondary
            )

            SpaceBackupHelper.templatePacks.forEach { pack ->
                Surface(
                    onClick = { onApplyTemplate(pack) },
                    shape = OneHubCorners.standardCard,
                    color = OneHubTheme.colors.surface,
                    border = BorderStroke(1.dp, OneHubTheme.colors.divider),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("template_pack_${pack.id}")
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
                                .background(Color(pack.colorHex).copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(pack.colorHex),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pack.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = OneHubTheme.colors.textMain
                            )
                            Text(
                                text = pack.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = OneHubTheme.colors.textSecondary
                            )
                        }
                        Text(
                            text = "+${pack.templateIds.size}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(pack.colorHex)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceSettingsSheet(
    space: ParallelSpaceEntity,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        colorHex: Long,
        isHidden: Boolean,
        isLocked: Boolean,
        focusMuted: Boolean,
        focusStartHour: Int,
        focusEndHour: Int
    ) -> Unit,
    onClearSessions: () -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(space.id) { mutableStateOf(space.name) }
    var colorHex by remember(space.id) { mutableLongStateOf(space.colorHex) }
    var isHidden by remember(space.id) { mutableStateOf(space.isHidden) }
    var isLocked by remember(space.id) { mutableStateOf(space.isLocked) }
    var focusMuted by remember(space.id) { mutableStateOf(space.focusMuted) }
    var focusStart by remember(space.id) { mutableIntStateOf(space.focusStartHour) }
    var focusEnd by remember(space.id) { mutableIntStateOf(space.focusEndHour) }
    var confirmDelete by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Space settings",
                style = MaterialTheme.typography.titleLarge,
                color = OneHubTheme.colors.textMain
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Space name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ParallelCatalog.spaceColors.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (colorHex == hex) 2.5.dp else 0.dp,
                                color = OneHubTheme.colors.textMain,
                                shape = CircleShape
                            )
                            .clickable { colorHex = hex }
                    )
                }
            }

            ToggleOptionRow(
                icon = Icons.Rounded.VisibilityOff,
                title = "Hidden Vault Space",
                subtitle = "Hide from normal launcher view",
                checked = isHidden,
                onCheckedChange = { isHidden = it }
            )

            ToggleOptionRow(
                icon = Icons.Rounded.Lock,
                title = "Lock this space",
                subtitle = "Prompt biometric / PIN on tap",
                checked = isLocked,
                onCheckedChange = { isLocked = it }
            )

            ToggleOptionRow(
                icon = Icons.Rounded.NotificationsOff,
                title = "Focus Mode (quiet indicator)",
                subtitle = "Mark space muted during quiet hours",
                checked = focusMuted,
                onCheckedChange = { focusMuted = it }
            )

            if (focusMuted) {
                val schedules = listOf(
                    Triple("Always", 0, 0),
                    Triple("6 PM – 8 AM", 18, 8),
                    Triple("9 AM – 5 PM", 9, 17),
                    Triple("10 PM – 7 AM", 22, 7)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(schedules) { (label, s, e) ->
                        FilterChip(
                            selected = focusStart == s && focusEnd == e,
                            onClick = {
                                focusStart = s
                                focusEnd = e
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }

            Button(
                onClick = { onSave(name, colorHex, isHidden, isLocked, focusMuted, focusStart, focusEnd) },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Save space")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onClearSessions) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear sessions")
                }
                if (canDelete) {
                    TextButton(onClick = { confirmDelete = true }) {
                        Text("Delete space", color = OneHubTheme.colors.error)
                    }
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            shape = OneHubCorners.sheetDialog,
            containerColor = OneHubTheme.colors.elevatedSurface,
            title = { Text("Delete ${space.name}?") },
            text = {
                Text(
                    "Removes all clones and clears their isolated login cookies in this space.",
                    color = OneHubTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    }
                ) { Text("Delete", color = OneHubTheme.colors.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ToggleOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = OneHubCorners.standardCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(1.dp, OneHubTheme.colors.divider),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = OneHubTheme.colors.textMain
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
