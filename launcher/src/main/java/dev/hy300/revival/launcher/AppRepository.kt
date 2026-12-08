package dev.hy300.revival.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

class AppRepository(private val context: Context) {
    private val packageManager: PackageManager = context.packageManager

    fun launchableApps(): List<AppEntry> {
        val apps = linkedMapOf<String, AppEntry>()
        val categories = listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)
        categories.forEach { category ->
            val query = Intent(Intent.ACTION_MAIN).addCategory(category)
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(query, 0).forEach { resolved ->
                val info = resolved.activityInfo ?: return@forEach
                val packageName = info.packageName
                if (packageName == context.packageName || apps.containsKey(packageName)) return@forEach
                val label = runCatching { resolved.loadLabel(packageManager).toString() }
                    .getOrDefault(packageName)
                    .take(80)
                apps[packageName] = AppEntry(packageName, label)
            }
        }
        return sortAppEntries(apps.values)
    }

    fun launch(packageName: String): Boolean {
        val intent = packageManager.getLeanbackLaunchIntentForPackage(packageName)
            ?: packageManager.getLaunchIntentForPackage(packageName)
            ?: return false
        return runCatching {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }
}
