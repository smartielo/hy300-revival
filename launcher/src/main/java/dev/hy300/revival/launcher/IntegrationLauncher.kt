package dev.hy300.revival.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.tv.TvInputManager
import android.provider.Settings

class IntegrationLauncher(private val context: Context) {

    fun openSettings(): Boolean =
        openPackage("com.htc.htcsettings") || start(Intent(Settings.ACTION_SETTINGS))

    fun openProjection(): Boolean =
        start(component("com.htc.htcsettings", "com.htc.activity.ProjectionActivity")) || openSettings()

    fun openHdmi(): Boolean =
        start(component("com.softwinner.awlivetv", "com.softwinner.awlivetv.MainActivity")) ||
            start(Intent(TvInputManager.ACTION_SETUP_INPUTS))

    private fun openPackage(packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        return start(intent)
    }

    private fun component(packageName: String, className: String): Intent =
        Intent().setComponent(ComponentName(packageName, className))

    private fun start(intent: Intent): Boolean = runCatching {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    }.getOrDefault(false)
}
