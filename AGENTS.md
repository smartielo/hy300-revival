# Regras para agentes

## Objetivo

Preservar um launcher e conjunto de diagnósticos simples, reversível e utilizável em projetores Android de pouca memória.

## Regras obrigatórias

- Não presuma que todo HY300 usa Allwinner H713, Android 11 ou os mesmos nomes de pacote.
- Não adicione root, assinatura de sistema, serviço permanente, telemetria ou acesso à internet sem uma decisão arquitetural documentada e aprovação explícita.
- Nunca desative, desinstale ou altere pacotes automaticamente. Scripts de mutação devem exigir ação explícita, mostrar o comando e ter restauração documentada.
- Não leia nem exporte serial, Android ID, MAC, contas, localização ou nomes de arquivos do usuário.
- Preserve navegação por DPAD, orientação horizontal, foco visível e operação sem touchscreen.
- Prefira APIs da plataforma e dependências pequenas. Justifique toda nova biblioteca em `docs/ARCHITECTURE.md`.
- Integrações de fabricante precisam de fallback e tratamento de `ActivityNotFoundException`/`SecurityException`.
- Não prometa contornar Widevine, Play Protect, certificação, bootloader bloqueado ou hardware ausente.

## Qualidade

- Antes de entregar: `./gradlew test lint assembleDebug` (ou tarefas equivalentes no Windows).
- Adicione teste para toda regra de compatibilidade ou serialização nova.
- Mudanças de desempenho devem registrar cenário, PSS/RSS, tempo de abertura e dispositivo em `docs/PERFORMANCE.md`.
- Documente tudo que ainda depender de validação em aparelho real.
