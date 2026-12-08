package dev.hy300.revival.diagnostics

data class DeviceSnapshot(
    val manufacturer: String,
    val model: String,
    val board: String,
    val hardware: String,
    val socModel: String?,
    val androidRelease: String,
    val apiLevel: Int,
    val kernel: String,
    val supportedAbis: List<String>,
    val totalRamBytes: Long,
    val availableRamBytes: Long,
    val lowRamDevice: Boolean,
    val memoryClassMb: Int,
    val totalStorageBytes: Long,
    val availableStorageBytes: Long,
    val resolution: String,
    val densityDpi: Int,
    val webView: PackageSnapshot?,
    val playServices: PackageSnapshot?,
    val widevineSecurityLevel: String?,
)

data class PackageSnapshot(
    val packageName: String,
    val label: String,
    val versionName: String?,
    val versionCode: Long,
    val minSdk: Int?,
    val targetSdk: Int,
    val systemApp: Boolean,
)

data class DiagnosticReport(
    val schemaVersion: Int = 1,
    val generatedAtUtc: String,
    val device: DeviceSnapshot,
    val installedApps: List<PackageSnapshot>,
    val findings: List<CompatibilityFinding>,
)

enum class CompatibilityCategory {
    ANDROID_VERSION,
    OUTDATED_DEPENDENCY,
    HARDWARE_RESOURCE,
    CERTIFICATION_DRM,
    NETWORK_AUTH,
    APP_SPECIFIC,
}

enum class FindingStatus { OK, LIMITATION, NEEDS_VALIDATION, NOT_TESTED }

data class CompatibilityFinding(
    val category: CompatibilityCategory,
    val status: FindingStatus,
    val title: String,
    val evidence: String,
    val nextStep: String,
)
