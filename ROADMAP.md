# Roadmap

## P0 — tornar a v0.1 verificável

- Compilar, executar testes e instalar em pelo menos duas variantes HY300.
- Confirmar DPAD, HOME, retorno de apps e legibilidade em 1280×720.
- Inventariar componentes reais de Configurações, HDMI e projeção por variante.
- Medir cold start, PSS/RSS após 1 e 10 minutos e tempo da listagem de apps.
- Validar que o relatório não contém identificadores sensíveis.

## P1 — compatibilidade e estabilidade

- Importação voluntária de logcat filtrado por pacote via ADB.
- Ampliar a matriz iniciada em `docs/APP_COMPATIBILITY_VALIDATION.md` por Android/ABI/WebView/Play Services/DRM.
- Retomar Netflix somente se houver nova evidência útil: o cliente de fábrica não tem suporte (`SDK 2.0`) e o cliente móvel oficial 9.95.0 falhou na reprodução com erro `5.0`; investigação pausada sem contornar DRM/certificação.
- Tela de detalhes por aplicativo com versão, min/target SDK e ABI conhecida.
- Testes instrumentados de foco e navegação em emulador TV.
- Catálogo comunitário, versionado, de integrações por variante de firmware.

## P2 — experiência e recuperação

- Backup/exportação da configuração de favoritos.
- Assistente de restauração de pacotes alterados manualmente por ADB.
- Comparação automatizada de desempenho com o launcher original, sem removê-lo.
- Modo de acessibilidade visual de alto contraste.

## Pesquisa futura — não implementar sem recuperação comprovada

- AOSP enxuto, atualização do Android existente, ROM personalizada e Linux embarcado.
- Exigir identificação exata da placa/SoC, dumps completos, drivers, boot chain, método de flash e procedimento de unbrick antes de qualquer protótipo em firmware.
