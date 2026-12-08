# Publicação e fronteira de privacidade

## Pode ser público

- código-fonte criado para o HY300 Revival;
- documentação técnica genérica e resultados sanitizados;
- testes, workflows, roadmap comunitário e issues sem dados pessoais;
- nomes de componentes/pacotes do firmware quando obtidos legitimamente;
- métricas agregadas identificadas apenas por variante técnica.

## Nunca deve ser commitado

- relatório ADB bruto, bugreport, logcat, heap dump ou captura privada;
- serial, Android ID, MAC, SSID, IP privado, e-mail, conta, token ou credencial;
- APK proprietário extraído, firmware, ROM/dump de partição ou chave de fabricante;
- keystore de assinatura e senhas;
- notas pessoais e planejamento que ainda não foi sanitizado;
- fotos ou vídeos com ambiente, pessoas ou telas de conta identificáveis.

## Onde trabalhar localmente

Use uma destas opções, já ignoradas:

```text
.private/
.notes/
private-notes/
device-reports/
device-dumps/
scripts/output/
qualquer-arquivo.local.md
qualquer-arquivo.private.md
```

O `ROADMAP.md` público deve conter compromissos comunitários. Ideias, hipóteses e decisões ainda privadas devem ficar, por exemplo, em `.private/ROADMAP.local.md`.

## Checklist antes de cada push

1. Execute `git status --short` e revise cada caminho.
2. Procure segredos e identificadores no conteúdo staged.
3. Confirme que não há APK, firmware, dump, relatório real ou captura.
4. Revise especialmente novos arquivos em `docs/` e issues copiadas de conversas.
5. Só então faça commit e push.

Arquivos ignorados não são uma proteção suficiente se já tiverem sido adicionados ao Git. Se isso acontecer, remova-os do índice e trate qualquer segredo publicado como comprometido.
