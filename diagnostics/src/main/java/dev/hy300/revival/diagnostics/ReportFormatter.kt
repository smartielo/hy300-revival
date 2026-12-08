package dev.hy300.revival.diagnostics

object ReportFormatter {

    fun asText(report: DiagnosticReport): String = buildString {
        appendLine("HY300 Revival — relatório de diagnóstico")
        appendLine("Schema: ${report.schemaVersion}")
        appendLine("Gerado (UTC): ${report.generatedAtUtc}")
        appendLine("Observação: não contém serial, Android ID, MAC, contas ou localização.")
        appendLine()
        appendLine("[Dispositivo]")
        with(report.device) {
            appendLine("Fabricante/modelo: $manufacturer / $model")
            appendLine("Placa/hardware/SoC: $board / $hardware / ${socModel ?: "não informado"}")
            appendLine("Android/API: $androidRelease / $apiLevel")
            appendLine("Kernel: $kernel")
            appendLine("ABIs: ${supportedAbis.joinToString()}")
            appendLine("RAM total/disponível: ${formatBytes(totalRamBytes)} / ${formatBytes(availableRamBytes)}")
            appendLine("Low RAM: $lowRamDevice; heap por app: $memoryClassMb MiB")
            appendLine("Armazenamento total/livre: ${formatBytes(totalStorageBytes)} / ${formatBytes(availableStorageBytes)}")
            appendLine("Tela: $resolution @ ${densityDpi}dpi")
            appendLine("WebView: ${webView.describe()}")
            appendLine("Google Play Services: ${playServices.describe()}")
            appendLine("Widevine: ${widevineSecurityLevel ?: "não detectado"}")
        }
        appendLine()
        appendLine("[Compatibilidade]")
        report.findings.forEach { finding ->
            appendLine("- ${finding.category}: ${finding.status} — ${finding.title}")
            appendLine("  Evidência: ${finding.evidence}")
            appendLine("  Próximo passo: ${finding.nextStep}")
        }
        appendLine()
        appendLine("[Aplicativos instalados: ${report.installedApps.size}]")
        report.installedApps.forEach { app ->
            appendLine("- ${app.label} | ${app.packageName} | ${app.versionName ?: "sem versão"} (${app.versionCode}) | min=${app.minSdk ?: "?"} target=${app.targetSdk} | system=${app.systemApp}")
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val units = arrayOf("KiB", "MiB", "GiB", "TiB")
        var value = bytes.toDouble()
        var index = -1
        do {
            value /= 1024.0
            index++
        } while (value >= 1024 && index < units.lastIndex)
        return "%.1f %s".format(java.util.Locale.US, value, units[index])
    }

    private fun PackageSnapshot?.describe(): String =
        this?.let { "${it.packageName} ${it.versionName ?: it.versionCode}" } ?: "não detectado"
}
