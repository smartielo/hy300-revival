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

## Validação obrigatória em hardware real

1. Escolha como launcher padrão, HOME/Voltar e recuperação do launcher original.
2. DPAD em todos os cartões, long-press OK e foco após retornar de outro app.
3. Componentes de Configurações, Projeção e HDMI em cada variante.
4. Relatório completo e ausência de identificadores sensíveis.
5. RAM/PSS, cold start, jank e estabilidade térmica.
6. Resoluções 1280×720 e outras anunciadas por variantes.
7. Android 7–14, principalmente diferenças de visibilidade de pacote.

## Próxima decisão

Coletar relatórios de duas variantes físicas antes de ampliar integrações específicas. O dado mais valioso agora é uma matriz real de firmware, não mais código de abstração.
