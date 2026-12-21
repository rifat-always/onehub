package com.example.features.parallel

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.UserManager
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class InstalledAppItem(
    val packageName: String,
    val label: String,
    val isWorkProfile: Boolean = false,
    val userSerial: Long? = null
)

object InstalledAppsHelper {

    suspend fun loadLaunchableApps(context: Context): List<InstalledAppItem> = withContext(Dispatchers.IO) {
        val ownPackage = context.packageName
        val results = mutableListOf<InstalledAppItem>()
        val seenKeys = HashSet<String>()

        val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
        val myHandle = Process.myUserHandle()

        if (userManager != null && launcherApps != null) {
            runCatching {
                val profiles = launcherApps.profiles
                profiles.forEach { profile ->
                    val isWork = profile != myHandle
                    val serial = if (isWork) userManager.getSerialNumberForUser(profile) else null
                    val activities = launcherApps.getActivityList(null, profile)
                    activities.forEach { info ->
                        val pkg = info.applicationInfo.packageName
                        if (pkg == ownPackage) return@forEach
                        val key = "$pkg:${serial ?: 0L}"
                        if (seenKeys.add(key)) {
                            results.add(
                                InstalledAppItem(
                                    packageName = pkg,
                                    label = info.label?.toString()?.takeIf { it.isNotBlank() } ?: pkg,
                                    isWorkProfile = isWork,
                                    userSerial = serial
                                )
                            )
                        }
                    }
                }
            }
        }

        // Fallback via PackageManager queryIntentActivities for standard launcher discovery
        if (results.isEmpty()) {
            val pm = context.packageManager
            val queryIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(queryIntent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(queryIntent, 0)
            }
            resolved.forEach { info ->
                val pkg = info.activityInfo?.packageName ?: return@forEach
                if (pkg == ownPackage) return@forEach
                val key = "$pkg:0"
                if (seenKeys.add(key)) {
                    val label = info.loadLabel(pm).toString().takeIf { it.isNotBlank() } ?: pkg
                    results.add(
                        InstalledAppItem(
                            packageName = pkg,
                            label = label,
                            isWorkProfile = false,
                            userSerial = null
                        )
                    )
                }
            }
        }

        results.sortedWith(compareBy<InstalledAppItem> { it.label.lowercase() }.thenBy { it.isWorkProfile })
    }

    suspend fun loadAppIconBitmap(
        context: Context,
        packageName: String,
        userSerial: Long? = null
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val drawable: Drawable? = if (userSerial != null) {
                val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
                val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
                val handle = userManager?.getUserForSerialNumber(userSerial)
                if (launcherApps != null && handle != null) {
                    launcherApps.getActivityList(packageName, handle).firstOrNull()?.getBadgedIcon(0)
                } else {
                    context.packageManager.getApplicationIcon(packageName)
                }
            } else {
                context.packageManager.getApplicationIcon(packageName)
            }
            drawable?.toImageBitmap(128)
        }.getOrNull()
    }

    fun launchInstalledApp(
        context: Context,
        packageName: String,
        userSerial: Long? = null
    ): Boolean {
        return runCatching {
            if (userSerial != null) {
                val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
                val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
                val handle = userManager?.getUserForSerialNumber(userSerial)
                if (launcherApps != null && handle != null) {
                    val activity = launcherApps.getActivityList(packageName, handle).firstOrNull()
                    if (activity != null) {
                        launcherApps.startMainActivity(activity.componentName, handle, null, null)
                        return true
                    }
                }
            }
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
                ?: return false
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(context: Context, packageName: String): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun hasWorkProfile(context: Context): Boolean {
        return runCatching {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
            val myHandle = Process.myUserHandle()
            launcherApps?.profiles?.any { it != myHandle } == true
        }.getOrDefault(false)
    }

    fun openPlayStore(context: Context): Boolean {
        return runCatching {
            val intent = context.packageManager.getLaunchIntentForPackage("com.android.vending")
                ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openSystemDualOrWorkSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent("android.settings.MANAGED_PROFILE_SETTINGS"),
            Intent(Settings.ACTION_ADD_ACCOUNT),
            Intent(Settings.ACTION_SYNC_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val resolved = runCatching {
                intent.resolveActivity(context.packageManager) != null
            }.getOrDefault(false)
            if (resolved) {
                return runCatching {
                    context.startActivity(intent)
                    true
                }.getOrDefault(false)
            }
        }
        return false
    }

    private fun Drawable.toImageBitmap(sizePx: Int): ImageBitmap {
        if (this is BitmapDrawable && bitmap != null && !bitmap.isRecycled) {
            return Bitmap.createScaledBitmap(bitmap, sizePx, sizePx, true).asImageBitmap()
        }
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, sizePx, sizePx)
        draw(canvas)
        return bmp.asImageBitmap()
    }
}
