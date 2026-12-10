# Validação de aplicativos essenciais

Registro sanitizado da rodada realizada em uma unidade física HY300 em 2026-12-08. Não contém conta, endereço de rede, token, identificador do dispositivo ou log bruto.

## Ambiente validado

- Android 11 (API 30), userspace `armeabi-v7a`.
- Launcher HY300 Revival instalado sem remover o launcher original.
- Instalações feitas somente após solicitação explícita do proprietário.
- Nenhum pacote foi desativado, nenhum dado de app foi limpo e nenhum comando privilegiado foi usado.

## Resultado

| Aplicativo | Pacote | Versão validada | Resultado observado | Pendência |
| --- | --- | --- | --- | --- |
| Disney+ | `com.disney.disneyplus` | 26.1.2 | login e reprodução confirmados | repetir após atualização futura |
| Prime Video | `com.amazon.amazonvideo.livingroom` | 6.23.23 | login e reprodução confirmados | repetir após atualização futura |
| Max | `com.wbd.stream` | 7.14.0.69 | login e reprodução confirmados | repetir após atualização futura |
| Apple TV | `com.apple.atve.androidtv.appletv` | 17.0.5 (170500) | abertura e login confirmados após atualização | confirmar reprodução prolongada |
| YouTube | pacote do YouTube para TV presente na unidade | 4.40.303 | reprodução confirmada | registrar o pacote em uma próxima coleta sanitizada |
| Netflix (fábrica) | `com.netflix.ninja` | 2.7 / SDK 2.0 | `UI-113`; software sem suporte pelos critérios atuais da Netflix; atualização 13.2.3 recusada por assinatura incompatível | manter preservado |
| Netflix (móvel) | `com.netflix.mediaclient` | 9.95.0 build 3 (74836) | abriu e chegou à tentativa de reprodução, mas o vídeo falhou com erro `5.0` | investigação pausada; não atribuir a causa sem nova evidência |

Spotify e Pluto TV ficaram deliberadamente fora desta rodada.

## Apple TV

A versão 14.3.1 abria, mas o login permanecia carregando e terminava em erro. Antes de atribuir a falha a DRM ou certificação, foram verificados data/hora, conectividade validada e ausência de crash fatal. O pacote Android TV 17.0.5 exigia Android 8+, oferecia split `armeabi-v7a` e tinha o mesmo certificado SHA-256 do aplicativo instalado.

A atualização foi aplicada com `adb install-multiple -r`, usando somente `base.apk` e `split_config.armeabi_v7a.apk`. O parâmetro `-r` preservou os dados. Depois da instalação, o Package Manager informou versão 17.0.5, ABI primária `armeabi-v7a`; a `MainActivity` iniciou a frio sem exceção fatal. O usuário confirmou que o login passou a funcionar.

## Netflix

O APK de fábrica foi preservado em armazenamento privado ignorado pelo Git e comparado localmente com a atualização Android TV 13.2.3 (27285). Ambos usam o pacote `com.netflix.ninja` e a activity `com.netflix.ninja.MainActivity`. A atualização declara API mínima 24 e código nativo `armeabi-v7a`, portanto esses requisitos básicos são atendidos pelo Android 11/API 30 e userspace ARMv7 desta unidade.

Os certificados, entretanto, são diferentes: a versão de fábrica apresentou SHA-256 `465983f7791f2abeb43ea2cbdc7f21a8260b72bc08a55c839fc1a43bc741a81e`, enquanto a atualização apresentou `363863596ea99241eb71b1a985553aa604de3ea3c5f0c546742390e682164e6b`. Isso confirma a causa do erro do Package Manager: o Android não permite que um APK assinado por uma chave substitua o mesmo pacote assinado por outra. A assinatura antiga do APK de fábrica também usa algoritmo legado e não deve ser reproduzida pelo projeto.

Não foi feita desinstalação, substituição forçada, limpeza de dados, reempacotamento nem tentativa de contornar DRM/certificação. Trocar o nome do pacote ou reassinar o aplicativo não constitui atualização confiável e pode quebrar verificações internas. Remover a versão de fábrica poderia dificultar restauração e não garantiria reprodução, pois Netflix também pode depender de certificação do dispositivo, ESN e DRM.

Em 2026-12-10, a versão de fábrica abriu e logo apresentou o código `UI-113`, antes da reprodução. O relógio UTC do aparelho estava correto e o domínio da Netflix respondeu ao teste básico de DNS/rede; Disney+, Prime Video, Max, Apple TV e YouTube também já funcionavam na mesma unidade. Isso reduz a probabilidade de uma indisponibilidade geral da rede, mas não exclui dados locais ou um requisito específico da Netflix.

A [orientação oficial para o UI-113](https://help.netflix.com/en/node/14423) informa que o erro pode decorrer de dados locais, conexão ou dispositivo sem suporte. Ela orienta conferir, em **Mais detalhes → Dispositivo**, somente o campo `SDK`: versão 4.1.5 ou inferior indica software sem os requisitos técnicos atuais. O usuário verificou presencialmente `SDK 2.0`, confirmando que esse cliente de fábrica não atende mais aos requisitos atuais. Nenhum ESN ou outro identificador da tela foi registrado ou exportado.

Sair da conta ou resetar dados não corrige a falta de suporte indicada pelo SDK. Com autorização explícita do proprietário, foi então instalado em paralelo o cliente móvel `com.netflix.mediaclient` 9.95.0 build 3. O pacote foi obtido diretamente do Google Play com perfil anônimo, e os cinco APKs entregues foram validados antes da instalação: API mínima 28, split `armeabi-v7a`, assinatura Netflix aplicável à API 30 e carimbo de origem Google. O pacote de fábrica permaneceu instalado e inalterado.

O cliente móvel abriu e alcançou uma tentativa de reprodução, mas o vídeo falhou com erro `5.0`. Esse resultado não basta para distinguir DRM/certificação, decodificação, integração de hardware ou uma falha específica do aplicativo; não houve tentativa de contorno. O teste foi encerrado nesse estado por decisão do usuário.

O cliente móvel permanece instalado para possível retomada. A reversão, se solicitada, é remover somente o pacote adicional com `adb uninstall com.netflix.mediaclient`; esse comando não será executado automaticamente.

## Play Store e método de instalação

A Play Store da unidade entrou em um ciclo de confirmação da conta mesmo após o login. Para esta rodada, os pacotes foram obtidos individualmente, inspecionados antes da instalação e aplicados por ADB. Em cada caso relevante foram conferidos pacote, API mínima, ABI e certificado; bundles foram reduzidos aos splits necessários para ARMv7.

Esse procedimento foi manual e específico para a unidade. O projeto não baixa nem atualiza aplicativos automaticamente. Arquivos baixados, APKs extraídos, cópias dos pacotes instalados e logs permanecem em diretórios privados ignorados pelo Git.

## Estado do launcher durante a rodada

- Inclusão e remoção de favoritos funcionaram com o controle físico.
- A grade alcançou todos os aplicativos; a correção de rolagem percorreu 24 apps iniciáveis em teste ADB.
- HOME apresentou o seletor de launchers, preservando o launcher original.
- A tecla de menu de três linhas continuou abrindo as configurações antigas do firmware.
- HDMI permanece não testado por decisão do usuário.

## Limites da evidência

- O resultado vale para uma unidade e para as versões acima; não define toda a família HY300.
- Login ou abertura não provam estabilidade prolongada, resolução máxima, HDCP ou nível de DRM.
- Apple TV ainda precisa de reprodução prolongada explicitamente registrada.
- Netflix permanece sem reprodução funcional: o cliente de fábrica não tem suporte e o cliente móvel falha com erro `5.0`. Não há promessa de correção quando certificação, DRM ou hardware forem requisitos.
