# Como contribuir

Obrigado por ajudar o HY300 Revival. O foco do projeto é recuperar usabilidade com segurança, baixo consumo de recursos e preservação das funções nativas.

## Antes de abrir código

- Descreva a variante: Android/API, ABI, placa/SoC declarado e resolução, sem serial ou identificadores.
- Para integrações de fabricante, informe como o componente foi descoberto e se foi testado sem privilégio.
- Não anexe APK proprietário, firmware, ROM, dump de partição, bugreport ou logcat bruto.
- Não proponha desativação/remoção automática de pacote ou serviço.

## Desenvolvimento

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat test lint assembleDebug
```

Consulte `AGENTS.md` para as restrições técnicas e `docs/PUBLICATION.md` para a fronteira de privacidade.

## Pull requests

- Mantenha mudanças pequenas e com objetivo claro.
- Adicione teste para regras de diagnóstico/compatibilidade.
- Informe quais comandos de validação foram executados.
- Marque explicitamente tudo que ainda depende de hardware real.
- Para mudanças visuais, valide DPAD, foco visível, 1280×720 e operação sem toque.

## Relatórios de compatibilidade

Prefira um resumo sanitizado seguindo `docs/HARDWARE_VALIDATION.md`. Mensagens de erro podem ser reescritas; remova e-mails, tokens, SSIDs, URLs privadas e dados de conta.
