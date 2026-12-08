package dev.hy300.revival.diagnostics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportFormatterTest {
    @Test fun formatsBinaryUnits() {
        assertEquals("1.0 KiB", ReportFormatter.formatBytes(1024))
        assertEquals("1.5 MiB", ReportFormatter.formatBytes(1_572_864))
    }

    @Test fun reportDoesNotInventSensitiveIdentifiers() {
        val text = ReportFormatter.asText(report(device()))
        assertFalse(text.contains("android_id", ignoreCase = true))
        assertFalse(text.contains("serial:", ignoreCase = true))
        assertTrue(text.contains("com.example.player"))
    }

    @Test fun lowRamAnd32BitAreClassifiedAsHardwareLimitations() {
        val finding = CompatibilityAnalyzer.analyze(device())
            .first { it.category == CompatibilityCategory.HARDWARE_RESOURCE }
        assertEquals(FindingStatus.LIMITATION, finding.status)
        assertTrue(finding.evidence.contains("pouca RAM"))
        assertTrue(finding.evidence.contains("32 bits"))
    }

    @Test fun allInvestigationCategoriesAreRepresented() {
        assertEquals(
            CompatibilityCategory.entries.toSet(),
            CompatibilityAnalyzer.analyze(device()).map { it.category }.toSet(),
        )
    }

    private fun report(device: DeviceSnapshot) = DiagnosticReport(
        generatedAtUtc = "2026-01-01T00:00:00Z",
        device = device,
        installedApps = listOf(PackageSnapshot("com.example.player", "Player", "1.0", 1, 24, 28, false)),
        findings = CompatibilityAnalyzer.analyze(device),
    )

    private fun device() = DeviceSnapshot(
        manufacturer = "Generic", model = "Projector", board = "board", hardware = "hw", socModel = null,
        androidRelease = "11", apiLevel = 30, kernel = "5.4", supportedAbis = listOf("armeabi-v7a"),
        totalRamBytes = 1024L * 1024 * 1024, availableRamBytes = 256L * 1024 * 1024,
        lowRamDevice = true, memoryClassMb = 192, totalStorageBytes = 8L * 1024 * 1024 * 1024,
        availableStorageBytes = 2L * 1024 * 1024 * 1024, resolution = "1280x720", densityDpi = 240,
        webView = null, playServices = null, widevineSecurityLevel = null,
    )
}
