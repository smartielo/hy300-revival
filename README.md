# HY300 Revival

Base Android nativa, em Kotlin, para recuperar a usabilidade de projetores da família HY300 sem substituir firmware nem presumir uma única placa.

Esta primeira versão entrega um launcher horizontal navegável por controle remoto, favoritos, listagem de apps, acesso tolerante a falhas às configurações originais e HDMI, diagnóstico local sanitizado e scripts ADB somente de leitura.

## Estrutura

| Pasta | Responsabilidade |
| --- | --- |
| `launcher/` | APK HOME, interface, favoritos, integração com apps do fabricante e tela de diagnóstico |
| `diagnostics/` | Coleta de hardware/software, classificação de compatibilidade e relatório |
| `scripts/` | Coleta ADB, inventário de otimização e medição manual de desempenho |
| `docs/` | Arquitetura, hardware, compatibilidade, segurança, desempenho e pesquisa futura |

A arquitetura mínima foi definida em [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) antes da implementação.

## Requisitos de build

- Android Studio com JDK 17 ou 21.
- Android SDK Platform 34 e Build Tools 34+.
- Windows, Linux ou macOS. Os scripts ADB fornecidos são PowerShell 7.

## Compilar e testar

No Windows PowerShell:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
Copy-Item local.properties.example local.properties
# Ajuste sdk.dir no local.properties.
.\gradlew.bat test lint assembleDebug
```

O APK será gerado em `launcher/build/outputs/apk/debug/launcher-debug.apk`.

Instalação de desenvolvimento:

```powershell
adb install -r launcher/build/outputs/apk/debug/launcher-debug.apk
```

Ao pressionar HOME, selecione **HY300 Revival**. O launcher original não é removido; a escolha pode ser desfeita em Configurações > Apps padrão/Home. Em firmwares sem essa tela, use `adb shell cmd package clear-package-preferred-activities dev.hy300.revival`.

## Uso

- DPAD move o foco; OK abre.
- Segure OK em um app para adicionar/remover dos favoritos.
- **Configurações** tenta primeiro o app original do firmware e depois a intent padrão Android.
- **Projeção** tenta a tela original conhecida e recua para Configurações.
- **HDMI** tenta o componente observado no protótipo de referência e depois o seletor de entradas do Android TV.
- **Diagnóstico** coleta os dados apenas quando a tela é aberta. **Salvar relatório** grava um `.txt` no diretório externo privado do app.

## ADB seguro

```powershell
pwsh scripts/collect-diagnostics.ps1
pwsh scripts/inventory-optimization.ps1
pwsh scripts/measure-performance.ps1
```

Os dois primeiros scripts são somente de leitura. Nenhum script desinstala, desativa, limpa dados, muda propriedades ou requer root. Leia [`docs/OPTIMIZATION.md`](docs/OPTIMIZATION.md) antes de qualquer alteração manual.

## Decisões para pouca memória

O projeto segue as recomendações oficiais de reduzir código/recursos, evitar serviços desnecessários, consultar memória sob demanda e responder ao ciclo de vida. Não inclui Compose, serviço residente, telemetria, rede, bitmap de fundo ou cache de ícones próprio.

Referências:

- [Protótipo Launcher HY300 estudado](https://github.com/Kelvin-RBS/Launcher-HY300-prototipo)
- [Android: gerenciar a memória do app](https://developer.android.com/topic/performance/memory/manage-app-memory)
- [Android: alocação de memória entre processos](https://developer.android.com/topic/performance/memory-management)
- [ActivityManager](https://developer.android.com/reference/android/app/ActivityManager)

Para testar no aparelho, siga [`docs/HARDWARE_VALIDATION.md`](docs/HARDWARE_VALIDATION.md). A rodada real de aplicativos está em [`docs/APP_COMPATIBILITY_VALIDATION.md`](docs/APP_COMPATIBILITY_VALIDATION.md). Para publicação e notas privadas, siga [`docs/PUBLICATION.md`](docs/PUBLICATION.md).

## Estado e limites

Em uma unidade física com Android 11 e ARMv7, foram validados o controle remoto, os favoritos, a rolagem da grade, o seletor HOME e o diagnóstico local. Os testes automatizados cobrem formatação de relatórios, classificação de compatibilidade e ordenação de aplicativos.

- **Disney+, Prime Video, Max e YouTube:** reprodução confirmada nessa unidade.
- **Apple TV:** autenticação confirmada na versão 17.0.5. Ainda falta validar a reprodução prolongada.
- **Netflix:** a versão de fábrica 2.7 retornou `UI-113` e indicou `SDK 2.0`, abaixo do mínimo suportado. O Android recusou a atualização para TV por conflito de assinatura. O cliente móvel 9.95.0 foi instalado em paralelo e abriu, mas a reprodução retornou o erro `5.0`. A causa desse erro segue indeterminada.

Ainda faltam testes de HDMI, Widevine, GPU, persistência como HOME padrão e validação em outras variantes do HY300. Consulte o [relatório de testes em aparelho](docs/APP_COMPATIBILITY_VALIDATION.md) e o [roadmap](ROADMAP.md).

## Licença

MIT. Projeto comunitário, sem afiliação com fabricantes, Google ou serviços de streaming.
