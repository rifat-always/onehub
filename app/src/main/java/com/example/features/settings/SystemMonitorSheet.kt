package com.example.features.settings

import android.app.ActivityManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.database.ClonedAppEntity
import com.example.core.database.ParallelSpaceEntity
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

data class SystemMonitorSnapshot(
    val deviceRamTotalBytes: Long,
    val deviceRamUsedBytes: Long,
    val appHeapUsedBytes: Long,
    val appHeapMaxBytes: Long,
    val cacheBytes: Long,
    val webViewDataBytes: Long,
    val customIconsBytes: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemMonitorSheet(
    spaces: List<ParallelSpaceEntity>,
    apps: List<ClonedAppEntity>,
    onClearSpaceSessions: (String) -> Unit,
    onCacheCleaned: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var refreshTick by remember { mutableIntStateOf(0) }
    var snapshot by remember { mutableStateOf<SystemMonitorSnapshot?>(null) }

    LaunchedEffect(refreshTick) {
        snapshot = withContext(Dispatchers.IO) { readSystemSnapshot(context) }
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Storage & RAM Monitor",
                style = MaterialTheme.typography.titleLarge,
                color = OneHubTheme.colors.textMain
            )

            val data = snapshot
            if (data != null) {
                val ramRatio = if (data.deviceRamTotalBytes > 0) {
                    (data.deviceRamUsedBytes.toFloat() / data.deviceRamTotalBytes.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val heapRatio = if (data.appHeapMaxBytes > 0) {
                    (data.appHeapUsedBytes.toFloat() / data.appHeapMaxBytes.toFloat()).coerceIn(0f, 1f)
                } else 0f

                // RAM Card
                Surface(
                    shape = OneHubCorners.standardCard,
                    color = OneHubTheme.colors.surface,
                    border = BorderStroke(1.dp, OneHubTheme.colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Memory,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Memory (live)",
                                style = MaterialTheme.typography.titleSmall,
                                color = OneHubTheme.colors.textMain
                            )
                        }
                        MonitorBarRow(
                            label = "Device RAM",
                            value = "${formatBytes(data.deviceRamUsedBytes)} / ${formatBytes(data.deviceRamTotalBytes)}",
                            progress = ramRatio,
                            color = MaterialTheme.colorScheme.primary
                        )
                        MonitorBarRow(
                            label = "ONEHUB Heap",
                            value = "${formatBytes(data.appHeapUsedBytes)} / ${formatBytes(data.appHeapMaxBytes)}",
                            progress = heapRatio,
                            color = OneHubTheme.colors.accent
                        )
                    }
                }

                // Storage Card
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = null,
                                tint = OneHubTheme.colors.success,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Local Storage Breakdown",
                                style = MaterialTheme.typography.titleSmall,
                                color = OneHubTheme.colors.textMain
                            )
                        }
                        StatLine("App cache", formatBytes(data.cacheBytes))
                        StatLine("WebView profiles & data", formatBytes(data.webViewDataBytes))
                        StatLine("Custom app icons", formatBytes(data.customIconsBytes))
                    }
                }

                Button(
                    onClick = {
                        val freed = cleanAppCache(context)
                        refreshTick++
                        onCacheCleaned("Cleaned ${formatBytes(freed)} cache")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CleaningServices,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clean app cache (${formatBytes(data.cacheBytes)})")
                }
            }

            if (spaces.isNotEmpty()) {
                Text(
                    text = "SPACE SESSIONS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = OneHubTheme.colors.textSecondary
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(spaces, key = { it.id }) { space ->
                        val webCount = apps.count { it.spaceId == space.id && !it.isInstalledApp }
                        Surface(
                            shape = OneHubCorners.standardCard,
                            color = OneHubTheme.colors.surface,
                            border = BorderStroke(1.dp, OneHubTheme.colors.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(space.colorHex))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = space.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = OneHubTheme.colors.textMain
                                    )
                                    Text(
                                        text = "$webCount web profile(s)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OneHubTheme.colors.textSecondary
                                    )
                                }
                                TextButton(
                                    enabled = webCount > 0,
                                    onClick = {
                                        onClearSpaceSessions(space.id)
                                        refreshTick++
                                    }
                                ) {
                                    Text("Clear", color = OneHubTheme.colors.error)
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
private fun MonitorBarRow(label: String, value: String, progress: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = OneHubTheme.colors.textSecondary)
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = OneHubTheme.colors.textMain
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = color,
            trackColor = OneHubTheme.colors.divider
        )
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = OneHubTheme.colors.textSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = OneHubTheme.colors.textMain
        )
    }
}

private fun readSystemSnapshot(context: Context): SystemMonitorSnapshot {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    am.getMemoryInfo(memInfo)
    val rt = Runtime.getRuntime()
    val heapUsed = (rt.totalMemory() - rt.freeMemory()).coerceAtLeast(0L)
    val heapMax = rt.maxMemory().coerceAtLeast(1L)

    val cacheBytes = dirSize(context.cacheDir) + dirSize(context.codeCacheDir)
    val webViewDir = File(context.applicationInfo.dataDir, "app_webview")
    val customIconsDir = File(context.filesDir, "custom_icons")

    return SystemMonitorSnapshot(
        deviceRamTotalBytes = memInfo.totalMem.coerceAtLeast(1L),
        deviceRamUsedBytes = (memInfo.totalMem - memInfo.availMem).coerceAtLeast(0L),
        appHeapUsedBytes = heapUsed,
        appHeapMaxBytes = heapMax,
        cacheBytes = cacheBytes,
        webViewDataBytes = dirSize(webViewDir),
        customIconsBytes = dirSize(customIconsDir)
    )
}

private fun dirSize(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    if (dir.isFile) return dir.length()
    return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
}

private fun cleanAppCache(context: Context): Long {
    val before = dirSize(context.cacheDir) + dirSize(context.codeCacheDir)
    runCatching { context.cacheDir.listFiles()?.forEach { it.deleteRecursively() } }
    runCatching { context.codeCacheDir.listFiles()?.forEach { it.deleteRecursively() } }
    val after = dirSize(context.cacheDir) + dirSize(context.codeCacheDir)
    return (before - after).coerceAtLeast(0L)
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.ROOT, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.ROOT, "%.1f MB", mb)
    return String.format(Locale.ROOT, "%.2f GB", mb / 1024.0)
}
