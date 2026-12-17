package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.model.AppCategory
import com.example.model.LauncherApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppsRepository(private val context: Context) {

    suspend fun loadLaunchableApps(): List<LauncherApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val selfPackage = context.packageName
        resolveInfos
            .asSequence()
            .filter { it.activityInfo.packageName != selfPackage }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val label = runCatching { info.loadLabel(pm).toString() }.getOrElse { pkg }
                val icon = runCatching { info.loadIcon(pm) }.getOrNull()
                val category = classifyApp(info.activityInfo.applicationInfo, pkg, label)
                LauncherApp(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    icon = icon,
                    category = category
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun launchApp(packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: return false
        return runCatching {
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    fun launchCamera(): Boolean {
        val cameraIntent = Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(cameraIntent)
            true
        }.getOrDefault(false)
    }

    fun pickDefaultDockPackages(apps: List<LauncherApp>): List<String> {
        val preferredKeywords = listOf(
            listOf("dialer", "phone", "contacts"),
            listOf("messaging", "sms", "messages", "chrome", "browser"),
            listOf("camera"),
            listOf("photos", "gallery", "settings")
        )
        val chosen = mutableListOf<String>()
        for (keywords in preferredKeywords) {
            val match = apps.firstOrNull { app ->
                app.packageName !in chosen && keywords.any { kw ->
                    app.packageName.contains(kw, ignoreCase = true) ||
                        app.label.contains(kw, ignoreCase = true)
                }
            }
            if (match != null) chosen.add(match.packageName)
        }
        for (app in apps) {
            if (chosen.size >= 4) break
            if (app.packageName !in chosen) chosen.add(app.packageName)
        }
        return chosen.take(4)
    }

    private fun classifyApp(appInfo: ApplicationInfo, pkg: String, label: String): AppCategory {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_SOCIAL, ApplicationInfo.CATEGORY_NEWS -> return AppCategory.COMMUNICATION
                ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE, ApplicationInfo.CATEGORY_GAME -> return AppCategory.MEDIA
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
            }
        }
        val combined = "$pkg $label".lowercase()
        return when {
            listOf("dialer", "phone", "message", "mail", "chat", "contact", "browser", "chrome")
                .any { it in combined } -> AppCategory.COMMUNICATION
            listOf("camera", "photo", "gallery", "music", "video", "youtube", "media")
                .any { it in combined } -> AppCategory.MEDIA
            listOf("calendar", "clock", "note", "drive", "docs", "calc")
                .any { it in combined } -> AppCategory.PRODUCTIVITY
            else -> AppCategory.UTILITIES
        }
    }
}
