# Investigação de compatibilidade

Uma falha de app deve ser classificada por evidência antes de qualquer tentativa de correção.

| Categoria | Evidência útil | O que o projeto pode fazer |
| --- | --- | --- |
| Android incompatível | API do aparelho, `minSdk`, crash de API ausente | explicar limite e testar versão oficialmente compatível |
| Dependência desatualizada | versões de WebView/Play Services e stack trace | inventariar; atualização continua sendo decisão explícita do usuário |
| Recurso de hardware | ABI, RAM, espaço, codec/GPU exigidos | apontar ausência; não emular capacidade inexistente silenciosamente |
| Certificação/DRM | Play Protect, Widevine, HDCP e erro do serviço | registrar nível detectável e deixar claro que chaves/certificação não são recriadas |
| Rede/autenticação | DNS/TLS/data-hora/HTTP e erro de login sanitizado | orientar coleta; não capturar senha ou token |
| Falha específica | versão do app, passos, horário e logcat filtrado | separar regressão do app de limitação da plataforma |

## Procedimento

1. Reproduza uma única falha e anote horário e ação.
2. Salve o diagnóstico do app.
3. Via ADB, colete somente o pacote afetado: `adb logcat -d --pid=$(adb shell pidof pacote)` em shells compatíveis, ou filtre o arquivo localmente.
4. Remova tokens, e-mails, URLs privadas e conteúdo pessoal antes de compartilhar.
5. Compare requisitos publicados pelo fornecedor do aplicativo.
6. Classifique como confirmado, provável ou não testado.

Ausência de certificação, Widevine L1, HDCP, codec proprietário, ABI ou driver não é corrigida por trocar o launcher.

## Matriz da unidade física

A rodada sanitizada de aplicativos essenciais, incluindo versões, resultados de reprodução e o bloqueio de assinatura do Netflix, está em [`APP_COMPATIBILITY_VALIDATION.md`](APP_COMPATIBILITY_VALIDATION.md).

Um pacote iniciar ou aceitar login não basta para declarar compatibilidade completa. Registre separadamente autenticação, reprodução, duração, resolução e comportamento após reiniciar.
