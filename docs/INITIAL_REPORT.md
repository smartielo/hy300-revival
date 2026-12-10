# Relatório inicial

## Entregue

- Projeto Gradle Kotlin com módulos `launcher` e `diagnostics`.
- Launcher HOME horizontal, DPAD/foco, grade de apps, favoritos, Configurações, Projeção e HDMI com fallback.
- Diagnóstico de Android, kernel, SoC declarado, ABIs, RAM, armazenamento, tela, WebView, Play Services, Widevine e apps instalados.
- Classificação explícita das seis famílias de incompatibilidade.
- Exportação local em texto sem serial, Android ID, MAC, contas ou localização.
- Scripts ADB somente de leitura para inventário e um script de medição explícita.
- Testes unitários e documentação de arquitetura, riscos, restauração e caminhos de firmware futuro.

## Limitações deliberadas

- Não altera firmware nem pacotes.
- Não contorna certificação, DRM ou hardware.
- Não acessa a rede, não envia telemetria e não coleta logs automaticamente.
- Não afirma que versões de WebView/Play Services estão atualizadas sem fonte externa e requisito do app.

## Validação em hardware real

Concluído em uma unidade física: instalação, abertura explícita, clique curto, adicionar/remover favorito por long-press com o controle físico, seletor de HOME, preservação da tecla de menu do firmware, relatório ADB sanitizado, inventário somente leitura e baseline de cold start/memória. A grade corrigida percorreu por ADB os 24 apps iniciáveis, rolou até a quarta linha e preservou a seleção após abrir e retornar de outro app. A evolução visual de 2026-12-10 foi instalada e aprovada pelo usuário no controle físico, com foco, favoritos e rolagem funcionando. Disney+, Prime Video, Max e YouTube tiveram reprodução confirmada; Apple TV voltou a autenticar após atualização de 14.3.1 para 17.0.5. A matriz completa está em [`APP_COMPATIBILITY_VALIDATION.md`](APP_COMPATIBILITY_VALIDATION.md).

Ainda obrigatório:

1. Escolha persistente como launcher padrão após reiniciar e recuperação do launcher original.
2. Confirmar com o controle remoto físico todos os cartões da grade e o foco após retornar de vários apps.
3. Teste visual de Projeção e HDMI; Configurações já abre pela tecla nativa de menu.
4. Revisão manual do relatório exportado pelo próprio APK.
5. Jank, memória release ociosa por 60 s e estabilidade térmica.
6. Reprodução prolongada no Apple TV e investigação conservadora do Netflix de fábrica.
7. Resoluções 1280×720 e outras anunciadas por variantes.
8. Android 7–14, principalmente diferenças de visibilidade de pacote.

## Próxima decisão

Coletar relatórios de duas variantes físicas antes de ampliar integrações específicas. O dado mais valioso agora é uma matriz real de firmware, não mais código de abstração.
