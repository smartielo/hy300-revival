# Arquitetura mínima — v0.1

Este documento foi definido antes da primeira implementação. A arquitetura deliberadamente evita camadas e processos que não resolvem um problema atual.

## Decisões

- `launcher/` é o único APK. Usa Kotlin e Views nativas (`Activity`, `GridView` e `SharedPreferences`), sem Compose, banco, DI, carregador de imagens ou serviço em segundo plano.
- `diagnostics/` é uma biblioteca Android sem UI. Coleta um retrato apenas quando solicitado, classifica limitações e serializa um relatório local sanitizado.
- A consulta de apps ocorre fora da thread principal e é refeita ao retornar ao launcher. Se a lista não mudou, a grade existente é preservada; se mudou, a seleção é restaurada pelo pacote ou pela posição válida mais próxima. Não há receptor ou serviço permanente.
- Ícones de terceiros são rasterizados uma vez no tamanho exibido e guardados em um cache LRU limitado a 1 MiB. Isso evita manter na memória bitmaps originais desproporcionalmente grandes fornecidos por alguns APKs.
- Favoritos são somente nomes de pacote em `SharedPreferences`; nenhum identificador do aparelho ou dado pessoal é gravado.
- Configurações e HDMI são integrações por `Intent`. Componentes conhecidos do HY300 analisado são tentados primeiro, seguidos por intents Android genéricas. Falha é informada ao usuário e nunca dispara comandos privilegiados.
- Diagnóstico não lê número de série, Android ID, MAC, contas, localização ou conteúdo do usuário.
- Exportação usa o diretório externo privado do app; não requer permissão ampla de armazenamento.

## Fluxo

1. `LauncherActivity` pede a `AppRepository` os apps iniciáveis.
2. A lista é normalizada e ordenada; o próprio launcher é removido.
3. `FavoriteStore` separa os favoritos e a interface entrega foco inicial previsível ao controle remoto.
4. Ao retornar de outro app, a lista é comparada com o estado atual sem bloquear a interface nem recriar a grade desnecessariamente.
5. `DiagnosticsActivity` chama `DeviceDiagnostics` sob demanda e permite salvar/compartilhar o texto sanitizado.
6. `CompatibilityAnalyzer` produz indícios, não promessas de correção.

## Limites de módulo

- O launcher pode depender de diagnostics.
- Diagnostics não conhece activities nem recursos do launcher.
- Scripts ADB não são chamados pelo app.
- Nenhum módulo modifica pacotes, propriedades, serviços, firmware ou partições.

## Escolhas para pouca memória

- Uma única activity principal, sem fragmentos e sem processo adicional.
- Recursos vetoriais e formas simples; sem wallpaper bitmap ou animação contínua.
- A interface usa somente gradientes, formas e tipografia do sistema. Em 1280×720, três linhas completas da grade permanecem visíveis.
- `stateNotNeeded` no launcher e liberação natural da lista quando o processo for encerrado.
- Coleta e exportação são tarefas finitas. Não há polling de RAM.
- Build release usa R8 e remoção de recursos.

## Pontos de extensão

- Novas variantes entram como candidatos declarativos em `IntegrationLauncher`, nunca como pressupostos globais.
- Novas regras de compatibilidade entram em `CompatibilityAnalyzer` com evidência e nível de confiança.
- Uma futura coleta de falhas deverá importar logcat escolhido pelo usuário/ADB; não será um serviço permanente.
