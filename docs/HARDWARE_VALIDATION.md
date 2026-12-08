# Validação segura no projetor

Este roteiro não exige root, não altera firmware e não remove ou desativa aplicativos. Relatórios, fotos, vídeos e logs reais devem permanecer fora do repositório público.

## Preparação

- Tenha o controle remoto original e acesso físico ao botão de energia/reset.
- Não faça reset de fábrica e não atualize o firmware durante esta rodada.
- Ative as opções do desenvolvedor e a depuração USB, se o firmware permitir.
- Conecte o projetor e o computador por ADB e confirme com `adb devices -l`.
- Feche telas que revelem Wi-Fi, e-mail, contas ou serviços antes de tirar fotos ou gravar vídeo.

## 1. Identificar a variante

No computador:

```powershell
pwsh scripts/collect-diagnostics.ps1
```

O arquivo será criado em `scripts/output/`, que é ignorado pelo Git. Antes de compartilhar, procure por serial, MAC, Android ID, e-mail, SSID, token e caminhos pessoais. O script já evita esses campos conhecidos, mas a revisão humana continua obrigatória.

Precisamos registrar privadamente:

- marca/modelo mostrado no sistema;
- Android/API, placa, hardware, SoC e ABI;
- RAM, resolução e densidade;
- versões de WebView e Google Play Services;
- nomes dos componentes resolvidos para Configurações, Projeção e HDMI.

## 2. Instalar sem substituir o launcher original

Compile ou use o APK debug e instale:

```powershell
adb install -r launcher/build/outputs/apk/debug/launcher-debug.apk
adb shell am start -n dev.hy300.revival/dev.hy300.revival.launcher.LauncherActivity
```

Nesta etapa, abra como aplicativo comum. Não escolha “Sempre” como HOME ainda.

Validar com o controle remoto:

- setas movem o foco em todas as direções;
- o foco é sempre visível;
- OK abre apps e botões;
- segurar OK adiciona/remove favoritos;
- Voltar de um app retorna ao launcher;
- nenhum item exige touchscreen ou modo mouse;
- a grade continua legível a distância.

Anote o código da tecla e o comportamento de qualquer botão que não funcione.

## 3. Preservação das funções nativas

Teste, sem alterar calibrações que você não consiga restaurar:

- Configurações abre a interface original;
- Projeção abre a tela original e permite voltar;
- HDMI abre, mostra “sem sinal” sem cabo e exibe imagem com uma fonte conectada;
- Wi-Fi, Bluetooth, áudio, volume e controle remoto continuam funcionando;
- foco/keystone existentes não mudam sozinhos;
- suspender, desligar e ligar continuam usando o fluxo original.

Para cada item, registre: `funciona`, `não funciona`, `abre tela errada` ou `não existe`, acompanhado do horário aproximado.

## 4. Diagnóstico dentro do app

- Abra **Diagnóstico**.
- Compare RAM, armazenamento, resolução e Android com as configurações do sistema.
- Salve o relatório.
- Confirme que ele não contém serial, Android ID, MAC, SSID, conta, e-mail ou localização.
- Verifique se WebView, Play Services e lista de apps parecem completos.

## 5. Teste temporário como HOME

Só avance depois das etapas anteriores.

- Pressione HOME e escolha HY300 Revival apenas uma vez primeiro.
- Depois de confirmar retorno e navegação, escolha como padrão temporário.
- Reinicie o projetor e confirme cold boot, HOME e acesso às configurações.

Recuperação via ADB caso o seletor HOME não apareça:

```powershell
adb shell cmd package clear-package-preferred-activities dev.hy300.revival
adb shell am start -a android.settings.HOME_SETTINGS
```

Se ainda houver problema, desinstalar o APK restaura a elegibilidade do launcher anterior:

```powershell
adb uninstall dev.hy300.revival
```

Isso remove somente o HY300 Revival e seus favoritos/relatórios privados; não remove o launcher do fabricante.

## 6. Desempenho

Com o launcher instalado:

```powershell
pwsh scripts/measure-performance.ps1
```

Faça três rodadas e registre privadamente:

- `TotalTime` de cada inicialização;
- `TOTAL PSS` após dois segundos e após um minuto ocioso;
- travamentos, recarregamentos ou demora ao voltar de cinco apps;
- temperatura/ventoinha percebida após 15 minutos, sem bloquear entradas de ar.

## 7. Compatibilidade dos aplicativos essenciais

Escolha inicialmente três a cinco apps realmente importantes. Para cada um:

- nome e versão;
- abre ou fecha imediatamente;
- até que etapa funciona;
- mensagem exibida, reescrita sem dados pessoais;
- depende de login, DRM, Play Services ou WebView;
- horário da reprodução para correlacionar com logcat privado.

Não publique logcat bruto. Ele pode conter URLs, tokens, nomes de rede e dados de conta.

## Resultado que precisamos receber

Um resumo sanitizado com:

```text
Variante/Android/ABI:
Resolução/RAM:
DPAD e long-press:
Configurações:
Projeção:
HDMI sem sinal/com sinal:
HOME após reiniciar:
PSS e cold start:
Apps essenciais e falha observada:
Algo nativo que piorou:
```
