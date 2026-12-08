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

Concluído em uma unidade física: instalação, abertura explícita, clique curto, adicionar/remover favorito por long-press com o controle físico, seletor de HOME, preservação da tecla de menu do firmware, relatório ADB sanitizado, inventário somente leitura e baseline de cold start/memória. A grade corrigida percorreu por ADB os 24 apps iniciáveis, rolou até a quarta linha e preservou a seleção após abrir e retornar de outro app.

Ainda obrigatório:

1. Escolha como launcher padrão, HOME/Voltar e recuperação do launcher original.
2. Confirmar com o controle remoto físico a nova rolagem da grade, todos os cartões e o foco após retornar de outro app.
3. Teste visual dos componentes de Configurações, Projeção e HDMI.
4. Revisão manual do relatório exportado pelo próprio APK.
5. Jank, memória release ociosa por 60 s e estabilidade térmica.
6. Resoluções 1280×720 e outras anunciadas por variantes.
7. Android 7–14, principalmente diferenças de visibilidade de pacote.

## Próxima decisão

Coletar relatórios de duas variantes físicas antes de ampliar integrações específicas. O dado mais valioso agora é uma matriz real de firmware, não mais código de abstração.
