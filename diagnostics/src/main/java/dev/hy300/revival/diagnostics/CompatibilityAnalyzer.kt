package dev.hy300.revival.diagnostics

object CompatibilityAnalyzer {

    fun analyze(device: DeviceSnapshot): List<CompatibilityFinding> = buildList {
        add(androidFinding(device))
        add(dependencyFinding(device))
        add(hardwareFinding(device))
        add(drmFinding(device))
        add(
            CompatibilityFinding(
                CompatibilityCategory.NETWORK_AUTH,
                FindingStatus.NOT_TESTED,
                "Rede e autenticação não testadas",
                "O relatório não faz conexões nem captura credenciais.",
                "Reproduzir a falha no app e coletar logcat filtrado via ADB.",
            ),
        )
        add(
            CompatibilityFinding(
                CompatibilityCategory.APP_SPECIFIC,
                FindingStatus.NEEDS_VALIDATION,
                "Falhas específicas exigem reprodução",
                "Versões instaladas foram inventariadas, mas nenhum app foi executado.",
                "Registrar app, ação, horário e trecho de logcat sem dados pessoais.",
            ),
        )
    }

    private fun androidFinding(device: DeviceSnapshot): CompatibilityFinding {
        val legacy = device.apiLevel <= 30
        return CompatibilityFinding(
            CompatibilityCategory.ANDROID_VERSION,
            if (legacy) FindingStatus.LIMITATION else FindingStatus.OK,
            if (legacy) "Android antigo pode limitar apps atuais" else "Versão Android sem alerta básico",
            "Android ${device.androidRelease} (API ${device.apiLevel}).",
            if (legacy) "Comparar o minSdk exigido pelo app e testar uma versão compatível legítima."
            else "Validar os requisitos declarados por cada aplicativo.",
        )
    }

    private fun dependencyFinding(device: DeviceSnapshot): CompatibilityFinding {
        val missing = buildList {
            if (device.webView == null) add("WebView")
            if (device.playServices == null) add("Google Play Services")
        }
        return CompatibilityFinding(
            CompatibilityCategory.OUTDATED_DEPENDENCY,
            if (missing.isEmpty()) FindingStatus.NEEDS_VALIDATION else FindingStatus.LIMITATION,
            if (missing.isEmpty()) "Dependências presentes; atualidade não confirmada" else "Dependências ausentes",
            if (missing.isEmpty()) {
                "WebView ${device.webView?.versionName}; Play Services ${device.playServices?.versionName}."
            } else missing.joinToString(", ") + " não detectado(s).",
            "Comparar versões com os requisitos oficiais do app; o diagnóstico offline não declara uma versão como atual.",
        )
    }

    private fun hardwareFinding(device: DeviceSnapshot): CompatibilityFinding {
        val lowMemory = device.lowRamDevice || device.totalRamBytes <= 1_200_000_000L
        val only32Bit = device.supportedAbis.isNotEmpty() && device.supportedAbis.none { it.contains("64") }
        val limits = buildList {
            if (lowMemory) add("pouca RAM")
            if (only32Bit) add("somente ABI 32 bits")
            if (device.availableStorageBytes < 500L * 1024 * 1024) add("menos de 500 MiB livres")
        }
        return CompatibilityFinding(
            CompatibilityCategory.HARDWARE_RESOURCE,
            if (limits.isEmpty()) FindingStatus.OK else FindingStatus.LIMITATION,
            if (limits.isEmpty()) "Sem limitação básica detectada" else "Limitações de hardware detectadas",
            if (limits.isEmpty()) "RAM, ABI e armazenamento passaram pelos limites básicos locais."
            else limits.joinToString(", "),
            "Confirmar requisitos de RAM, ABI, GPU/codec e espaço do aplicativo afetado.",
        )
    }

    private fun drmFinding(device: DeviceSnapshot): CompatibilityFinding = CompatibilityFinding(
        CompatibilityCategory.CERTIFICATION_DRM,
        FindingStatus.NEEDS_VALIDATION,
        "Certificação e DRM não podem ser garantidos",
        "Widevine: ${device.widevineSecurityLevel ?: "não detectado"}. Certificação Play Protect não é inferida.",
        "Verificar certificação nas configurações da Play Store e o nível exigido pelo serviço. Hardware ou chaves ausentes não podem ser recriados pelo launcher.",
    )
}
