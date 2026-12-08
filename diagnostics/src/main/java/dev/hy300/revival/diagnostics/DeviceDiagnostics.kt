package dev.hy300.revival.diagnostics

import android.app.ActivityManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.media.MediaDrm
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.util.DisplayMetrics
import android.view.WindowManager
import android.webkit.WebView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class DeviceDiagnostics(private val context: Context) {

    fun collect(): DiagnosticReport {
        val packages = installedPackages()
        val device = deviceSnapshot(packages)
        return DiagnosticReport(
            generatedAtUtc = utcTimestamp(),
            device = device,
            installedApps = packages,
            findings = CompatibilityAnalyzer.analyze(device),
        )
    }

    private fun deviceSnapshot(packages: List<PackageSnapshot>): DeviceSnapshot {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo().also(activityManager::getMemoryInfo)
        val storage = StatFs(Environment.getDataDirectory().absolutePath)
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager)
            .defaultDisplay.getRealMetrics(metrics)

        return DeviceSnapshot(
            manufacturer = Build.MANUFACTURER.orUnknown(),
            model = Build.MODEL.orUnknown(),
            board = Build.BOARD.orUnknown(),
            hardware = Build.HARDWARE.orUnknown(),
            socModel = if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL?.takeIf(String::isNotBlank) else null,
            androidRelease = Build.VERSION.RELEASE.orUnknown(),
            apiLevel = Build.VERSION.SDK_INT,
            kernel = System.getProperty("os.version").orUnknown(),
            supportedAbis = Build.SUPPORTED_ABIS?.toList().orEmpty(),
            totalRamBytes = memory.totalMem,
            availableRamBytes = memory.availMem,
            lowRamDevice = activityManager.isLowRamDevice,
            memoryClassMb = activityManager.memoryClass,
            totalStorageBytes = storage.totalBytes,
            availableStorageBytes = storage.availableBytes,
            resolution = "${metrics.widthPixels}x${metrics.heightPixels}",
            densityDpi = metrics.densityDpi,
            webView = currentWebView(packages),
            playServices = packages.firstOrNull { it.packageName == GOOGLE_PLAY_SERVICES },
            widevineSecurityLevel = readWidevineLevel(),
        )
    }

    private fun installedPackages(): List<PackageSnapshot> {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        return pm.getInstalledPackages(0)
            .asSequence()
            .mapNotNull { packageInfo -> packageInfo.toSnapshot(pm) }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
            .toList()
    }

    private fun PackageInfo.toSnapshot(pm: PackageManager): PackageSnapshot? {
        val app = applicationInfo ?: return null
        val label = runCatching { app.loadLabel(pm).toString() }
            .getOrDefault(packageName)
            .take(120)
        return PackageSnapshot(
            packageName = packageName,
            label = label,
            versionName = versionName?.take(80),
            versionCode = if (Build.VERSION.SDK_INT >= 28) longVersionCode else @Suppress("DEPRECATION") versionCode.toLong(),
            minSdk = app.minSdkVersion,
            targetSdk = app.targetSdkVersion,
            systemApp = app.flags and ApplicationInfo.FLAG_SYSTEM != 0,
        )
    }

    private fun currentWebView(packages: List<PackageSnapshot>): PackageSnapshot? {
        val currentPackage = if (Build.VERSION.SDK_INT >= 26) {
            runCatching { WebView.getCurrentWebViewPackage()?.packageName }.getOrNull()
        } else null
        return packages.firstOrNull { it.packageName == currentPackage }
            ?: WEBVIEW_PACKAGES.firstNotNullOfOrNull { candidate ->
                packages.firstOrNull { it.packageName == candidate }
            }
    }

    private fun readWidevineLevel(): String? = runCatching {
        val drm = MediaDrm(WIDEVINE_UUID)
        try {
            drm.getPropertyString("securityLevel")
        } finally {
            if (Build.VERSION.SDK_INT >= 28) drm.close() else @Suppress("DEPRECATION") drm.release()
        }
    }.getOrNull()?.take(32)

    private fun utcTimestamp(): String = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date())

    private fun String?.orUnknown(): String = this?.takeIf(String::isNotBlank)?.take(160) ?: "desconhecido"

    private companion object {
        const val GOOGLE_PLAY_SERVICES = "com.google.android.gms"
        val WEBVIEW_PACKAGES = listOf(
            "com.google.android.webview",
            "com.android.webview",
            "com.android.chrome",
        )
        val WIDEVINE_UUID: UUID = UUID.fromString("edef8ba9-79d6-4ace-a3c8-27dcd51d21ed")
    }
}
