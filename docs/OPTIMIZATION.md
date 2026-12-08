# Otimização segura e reversível

## Política

O HY300 Revival apenas inventaria. Ele nunca desinstala, desativa, força parada, limpa dados, altera propriedades ou executa comandos root automaticamente.

`inventory-optimization.ps1` lista apps de terceiros, processos e memória para análise humana. Presença na lista não significa que um pacote seja desnecessário.

## Antes de qualquer alteração manual

1. Salve `collect-diagnostics` e `inventory-optimization` com data.
2. Registre pacote, versão, caminho do APK e motivo.
3. Confirme dependências com `dumpsys package <pacote>` e reinicie/teste HOME, HDMI, Wi-Fi, Bluetooth, projeção e atualização.
4. Prefira desativação pelo usuário a remoção. Faça uma alteração por vez.
5. Não toque em SystemUI, Settings, Package Installer, WebView, launcher original, input/HDMI, projeção, atualização, Bluetooth/Wi-Fi ou serviços cujo papel seja desconhecido.

## Comandos manuais e restauração

Estes exemplos **não são executados pelos scripts**. Substitua `<pacote>` somente após validação.

Desativação reversível para o usuário atual:

```text
adb shell pm disable-user --user 0 <pacote>
adb shell pm enable <pacote>
```

Remoção apenas para o usuário atual e restauração, quando o APK ainda está na partição do sistema:

```text
adb shell pm uninstall --user 0 <pacote>
adb shell cmd package install-existing --user 0 <pacote>
```

`install-existing` não restaura dados apagados e não funciona para APK instalado originalmente pelo usuário. Para esse caso, preserve o APK legítimo e reinstale a mesma versão. Nunca use `pm clear` como otimização: ele apaga dados.

## Critério de comparação

Meça cold start (`am start -W`), Total PSS (`dumpsys meminfo`), estabilidade após abrir/fechar cinco apps e funções nativas. Uma economia sem regressão precisa ser repetível em pelo menos três execuções.
