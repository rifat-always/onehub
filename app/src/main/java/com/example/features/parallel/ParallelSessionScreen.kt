package com.example.features.parallel

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.webkit.RenderProcessGoneDetail
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.example.core.database.ClonedAppEntity
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme
import com.example.core.security.SafeExternalLauncher
import kotlinx.coroutines.delay
import java.io.ByteArrayInputStream
import java.util.Locale

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ParallelSessionScreen(
    app: ClonedAppEntity,
    spaceName: String,
    allApps: List<ClonedAppEntity>,
    adBlockerEnabled: Boolean,
    linkGuardEnabled: Boolean,
    onToggleAdBlocker: (Boolean) -> Unit,
    onToggleEphemeral: (Boolean) -> Unit,
    onUpdateWebPrefs: (desktopMode: Boolean, forceDark: Boolean, textZoom: Int) -> Unit,
    onSwitchApp: (ClonedAppEntity) -> Unit,
    onExit: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var loadProgress by remember(app.id) { mutableIntStateOf(0) }
    var loadErrorMessage by remember(app.id) { mutableStateOf<String?>(null) }
    var reloadTrigger by remember(app.id) { mutableIntStateOf(0) }
    var isIsolated by remember(app.id) { mutableStateOf(ParallelEngine.isMultiProfileSupported()) }
    var showControlsSheet by remember { mutableStateOf(false) }
    var showSwitcherSheet by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var pendingExternalUrl by remember { mutableStateOf<String?>(null) }
    var blockedCount by remember(app.id) { mutableIntStateOf(0) }

    var desktopMode by remember(app.id) { mutableStateOf(app.desktopMode) }
    var forceDark by remember(app.id) { mutableStateOf(app.forceDark) }
    var textZoom by remember(app.id) { mutableIntStateOf(app.textZoom) }
    var ephemeralSandbox by remember(app.id) { mutableStateOf(app.isEphemeralSandbox) }
    var defaultUserAgent by remember(app.id) { mutableStateOf("") }

    // Session focus timer (in remaining seconds)
    var timerRemainingSec by remember(app.id) { mutableIntStateOf(0) }
    var timerExpiredBanner by remember(app.id) { mutableStateOf(false) }

    var webViewRef by remember(app.id) { mutableStateOf<WebView?>(null) }
    val customIconBitmap = remember(app.customIconPath) { CustomIconHelper.loadBitmap(app.customIconPath) }

    LaunchedEffect(timerRemainingSec) {
        if (timerRemainingSec > 0) {
            delay(1000L)
            val next = timerRemainingSec - 1
            timerRemainingSec = next
            if (next == 0) {
                timerExpiredBanner = true
            }
        }
    }

    fun applyLiveWebSettings(wv: WebView) {
        if (defaultUserAgent.isEmpty()) {
            defaultUserAgent = wv.settings.userAgentString.orEmpty()
        }
        wv.settings.userAgentString = if (desktopMode) {
            ParallelSafety.DESKTOP_USER_AGENT
        } else {
            defaultUserAgent.ifBlank { null }
        }
        wv.settings.textZoom = textZoom
        runCatching {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(wv.settings, forceDark)
            }
        }
    }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            ParallelEngine.flushProfileCookies(app.profileName)
            onExit()
        }
    }

    DisposableEffect(app.id) {
        onDispose {
            if (ephemeralSandbox) {
                ParallelEngine.clearProfileSession(app.profileName, webViewRef)
            } else {
                ParallelEngine.flushProfileCookies(app.profileName)
            }
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OneHubTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Surface(
            color = OneHubTheme.colors.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            ParallelEngine.flushProfileCookies(app.profileName)
                            onExit()
                        },
                        modifier = Modifier.testTag("session_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to spaces",
                            tint = OneHubTheme.colors.textMain
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(app.brandColorHex)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (customIconBitmap != null) {
                            Image(
                                bitmap = customIconBitmap.asImageBitmap(),
                                contentDescription = app.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = app.shortCode,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = OneHubTheme.colors.textMain,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (isIsolated) OneHubTheme.colors.success else OneHubTheme.colors.textSecondary)
                            )
                            Text(
                                text = buildString {
                                    append(spaceName)
                                    if (ephemeralSandbox) append(" • Fresh Sandbox")
                                    else if (isIsolated) append(" • Sandbox")
                                    if (desktopMode) append(" • PC")
                                    if (blockedCount > 0 && adBlockerEnabled) append(" • ${blockedCount}×")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isIsolated) OneHubTheme.colors.success else OneHubTheme.colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (timerRemainingSec > 0) {
                        Surface(
                            shape = OneHubCorners.pill,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(end = 2.dp)
                        ) {
                            Text(
                                text = formatTimer(timerRemainingSec),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (allApps.size > 1) {
                        IconButton(
                            onClick = { showSwitcherSheet = true },
                            modifier = Modifier.testTag("session_switch_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "Switch parallel app",
                                tint = OneHubTheme.colors.textMain
                            )
                        }
                    }

                    IconButton(onClick = { webViewRef?.reload() }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reload",
                            tint = OneHubTheme.colors.textMain
                        )
                    }

                    IconButton(
                        onClick = { showControlsSheet = true },
                        modifier = Modifier.testTag("session_controls_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Session controls",
                            tint = OneHubTheme.colors.textMain
                        )
                    }
                }

                if (loadProgress in 1..99) {
                    LinearProgressIndicator(
                        progress = { loadProgress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                        color = Color(app.brandColorHex),
                        trackColor = Color.Transparent
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = OneHubTheme.colors.divider)
            }
        }

        if (timerExpiredBanner) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Session timer finished — time for a quick break!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { timerExpiredBanner = false }) {
                        Text("OK")
                    }
                }
            }
        }

        if (loadErrorMessage != null) {
            Surface(
                color = OneHubTheme.colors.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = loadErrorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = OneHubTheme.colors.textMain,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            loadErrorMessage = null
                            val wv = webViewRef
                            if (wv != null) wv.reload() else reloadTrigger++
                        }
                    ) {
                        Text("Retry", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        key(app.id, reloadTrigger) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                factory = { ctx ->
                    WebView(ctx).apply {
                        isIsolated = ParallelEngine.bindIsolatedProfile(this, app.profileName)
                        defaultUserAgent = settings.userAgentString.orEmpty()

                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        settings.setSupportZoom(true)
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        applyLiveWebSettings(this)

                        setDownloadListener { url, userAgent, contentDisposition, mimetype, _ ->
                            if (!ParallelEngine.isAllowedWebScheme(url)) return@setDownloadListener
                            runCatching {
                                val fileName = URLUtil.guessFileName(url, contentDisposition, mimetype)
                                val req = DownloadManager.Request(Uri.parse(url)).apply {
                                    setMimeType(mimetype)
                                    addRequestHeader("User-Agent", userAgent)
                                    setTitle(fileName)
                                    setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                    setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                                }
                                val dm = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                dm.enqueue(req)
                                onNotify("Downloading $fileName")
                            }.onFailure {
                                SafeExternalLauncher.openOfficialSite(ctx, url)
                                onNotify("Opened download in browser")
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadProgress = newProgress
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                if (adBlockerEnabled && request?.isForMainFrame == false) {
                                    val reqUrl = request.url?.toString()
                                    if (ParallelSafety.shouldBlockTrackerUrl(reqUrl)) {
                                        view?.post { blockedCount++ }
                                        return WebResourceResponse(
                                            "text/plain",
                                            "utf-8",
                                            ByteArrayInputStream(ByteArray(0))
                                        )
                                    }
                                }
                                return super.shouldInterceptRequest(view, request)
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val targetUrl = request?.url?.toString() ?: return true
                                if (!ParallelEngine.isAllowedWebScheme(targetUrl)) return true
                                if (ParallelEngine.isGoogleAuthUrl(targetUrl)) {
                                    SafeExternalLauncher.openOfficialSite(ctx, targetUrl)
                                    onNotify("Google sign-in opens in your system browser.")
                                    return true
                                }
                                if (linkGuardEnabled &&
                                    request.isForMainFrame &&
                                    request.hasGesture() &&
                                    ParallelSafety.isExternalDomainNavigation(app.url, targetUrl)
                                ) {
                                    pendingExternalUrl = targetUrl
                                    return true
                                }
                                return false
                            }

                            override fun onPageStarted(
                                view: WebView?,
                                url: String?,
                                favicon: android.graphics.Bitmap?
                            ) {
                                loadErrorMessage = null
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    loadErrorMessage = error?.description?.toString()
                                        ?.takeIf { it.isNotBlank() }
                                        ?: "Could not load page. Check your connection."
                                }
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: RenderProcessGoneDetail?
                            ): Boolean {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    loadErrorMessage = "Web session restarted. Tap Retry to reload."
                                }
                                webViewRef?.destroy()
                                webViewRef = null
                                return true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                ParallelEngine.flushProfileCookies(app.profileName)
                            }
                        }

                        webViewRef = this
                        if (ParallelEngine.isAllowedWebScheme(app.url)) {
                            loadUrl(app.url)
                        }
                    }
                }
            )
        }
    }

    if (showControlsSheet) {
        SessionControlsSheet(
            desktopMode = desktopMode,
            forceDark = forceDark,
            textZoom = textZoom,
            adBlockerEnabled = adBlockerEnabled,
            ephemeralSandbox = ephemeralSandbox,
            blockedCount = blockedCount,
            timerRemainingSec = timerRemainingSec,
            onToggleDesktop = { enabled ->
                desktopMode = enabled
                onUpdateWebPrefs(enabled, forceDark, textZoom)
                webViewRef?.let { wv ->
                    applyLiveWebSettings(wv)
                    wv.reload()
                }
            },
            onToggleForceDark = { enabled ->
                forceDark = enabled
                onUpdateWebPrefs(desktopMode, enabled, textZoom)
                webViewRef?.let { wv ->
                    applyLiveWebSettings(wv)
                    wv.reload()
                }
            },
            onZoomChange = { zoom ->
                textZoom = zoom
                onUpdateWebPrefs(desktopMode, forceDark, zoom)
                webViewRef?.settings?.textZoom = zoom
            },
            onToggleAdBlocker = { onToggleAdBlocker(it) },
            onToggleEphemeral = { enabled ->
                ephemeralSandbox = enabled
                onToggleEphemeral(enabled)
            },
            onSelectTimerMinutes = { minutes ->
                timerExpiredBanner = false
                timerRemainingSec = minutes * 60
                if (minutes > 0) onNotify("Timer set for $minutes min")
            },
            onOpenExternal = {
                showControlsSheet = false
                SafeExternalLauncher.openOfficialSite(context, webViewRef?.url ?: app.url)
            },
            onClearSession = {
                showControlsSheet = false
                showClearDialog = true
            },
            onDismiss = { showControlsSheet = false }
        )
    }

    if (showSwitcherSheet) {
        QuickSwitchSheet(
            currentAppId = app.id,
            allApps = allApps,
            onSelect = { target ->
                showSwitcherSheet = false
                if (target.id != app.id) {
                    ParallelEngine.flushProfileCookies(app.profileName)
                    onSwitchApp(target)
                }
            },
            onDismiss = { showSwitcherSheet = false }
        )
    }

    pendingExternalUrl?.let { targetUrl ->
        val host = ParallelSafety.extractHost(targetUrl) ?: targetUrl
        AlertDialog(
            onDismissRequest = { pendingExternalUrl = null },
            shape = OneHubCorners.sheetDialog,
            containerColor = OneHubTheme.colors.elevatedSurface,
            title = { Text("Link Guard") },
            text = {
                Text(
                    "This link leaves ${app.name} and opens $host. Where should it open?",
                    color = OneHubTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingExternalUrl = null
                        webViewRef?.loadUrl(targetUrl)
                    }
                ) { Text("Open here") }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            pendingExternalUrl = null
                            SafeExternalLauncher.openOfficialSite(context, targetUrl)
                        }
                    ) { Text("Browser") }
                    TextButton(onClick = { pendingExternalUrl = null }) { Text("Stay") }
                }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            shape = OneHubCorners.sheetDialog,
            containerColor = OneHubTheme.colors.elevatedSurface,
            title = { Text("Clear ${app.name} session?") },
            text = {
                Text(
                    "Logs out and clears cookies for ${app.name} only. Your other cloned apps stay logged in.",
                    color = OneHubTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        ParallelEngine.clearProfileSession(app.profileName, webViewRef)
                        showClearDialog = false
                        webViewRef?.loadUrl(app.url)
                        onNotify("Session cleared for ${app.name}")
                    }
                ) {
                    Text("Clear", color = OneHubTheme.colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }
}

private fun formatTimer(totalSec: Int): String {
    val m = totalSec / 60
    val s = totalSec % 60
    return String.format(Locale.ROOT, "%02d:%02d", m, s)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionControlsSheet(
    desktopMode: Boolean,
    forceDark: Boolean,
    textZoom: Int,
    adBlockerEnabled: Boolean,
    ephemeralSandbox: Boolean,
    blockedCount: Int,
    timerRemainingSec: Int,
    onToggleDesktop: (Boolean) -> Unit,
    onToggleForceDark: (Boolean) -> Unit,
    onZoomChange: (Int) -> Unit,
    onToggleAdBlocker: (Boolean) -> Unit,
    onToggleEphemeral: (Boolean) -> Unit,
    onSelectTimerMinutes: (Int) -> Unit,
    onOpenExternal: () -> Unit,
    onClearSession: () -> Unit,
    onDismiss: () -> Unit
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
                .padding(horizontal = OneHubSpacing.screenHorizontal)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Session controls",
                style = MaterialTheme.typography.titleLarge,
                color = OneHubTheme.colors.textMain
            )

            ControlSwitchRow(
                icon = Icons.Rounded.DesktopWindows,
                title = "Desktop mode",
                subtitle = "Request desktop site layout",
                checked = desktopMode,
                onCheckedChange = onToggleDesktop
            )
            ControlSwitchRow(
                icon = Icons.Rounded.DarkMode,
                title = "Force dark web",
                subtitle = "Apply algorithmic dark styling",
                checked = forceDark,
                onCheckedChange = onToggleForceDark
            )
            ControlSwitchRow(
                icon = Icons.Rounded.Shield,
                title = "Ad & tracker blocker",
                subtitle = if (adBlockerEnabled) "$blockedCount blocked in this session" else "Paused",
                checked = adBlockerEnabled,
                onCheckedChange = onToggleAdBlocker
            )
            ControlSwitchRow(
                icon = Icons.Rounded.DeleteOutline,
                title = "Fresh sandbox on exit",
                subtitle = "Auto-wipe cookies & cache when closing",
                checked = ephemeralSandbox,
                onCheckedChange = onToggleEphemeral
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Text zoom",
                    style = MaterialTheme.typography.labelLarge,
                    color = OneHubTheme.colors.textSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(85, 100, 115, 130)) { z ->
                        FilterChip(
                            selected = textZoom == z,
                            onClick = { onZoomChange(z) },
                            label = { Text("$z%") }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = OneHubTheme.colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (timerRemainingSec > 0) "Focus timer (${formatTimer(timerRemainingSec)} left)" else "Quick session timer",
                        style = MaterialTheme.typography.labelLarge,
                        color = OneHubTheme.colors.textSecondary
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(0 to "Off", 15 to "15m", 30 to "30m", 60 to "60m")) { (mins, label) ->
                        FilterChip(
                            selected = (mins == 0 && timerRemainingSec == 0),
                            onClick = { onSelectTimerMinutes(mins) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            HorizontalDivider(color = OneHubTheme.colors.divider)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onOpenExternal) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("System browser")
                }
                TextButton(onClick = onClearSession) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = OneHubTheme.colors.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear session", color = OneHubTheme.colors.error)
                }
            }
        }
    }
}

@Composable
private fun ControlSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(OneHubCorners.standardCard)
            .background(OneHubTheme.colors.surface)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = OneHubTheme.colors.textMain)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = OneHubTheme.colors.textSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickSwitchSheet(
    currentAppId: String,
    allApps: List<ClonedAppEntity>,
    onSelect: (ClonedAppEntity) -> Unit,
    onDismiss: () -> Unit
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
                .padding(horizontal = OneHubSpacing.screenHorizontal)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Switch app",
                style = MaterialTheme.typography.titleLarge,
                color = OneHubTheme.colors.textMain,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allApps, key = { it.id }) { item ->
                    val isCurrent = item.id == currentAppId
                    Surface(
                        shape = OneHubCorners.standardCard,
                        color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else OneHubTheme.colors.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isCurrent) MaterialTheme.colorScheme.primary else OneHubTheme.colors.divider
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(item) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(item.brandColorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item.shortCode, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = OneHubTheme.colors.textMain,
                                modifier = Modifier.weight(1f)
                            )
                            if (isCurrent) {
                                Text(
                                    text = "Open",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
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
