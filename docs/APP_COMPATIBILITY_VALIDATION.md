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
| Netflix | `com.netflix.ninja` | versão de fábrica 2.7 | atualização oficial mais nova recusada pelo Package Manager por assinatura incompatível | investigar a assinatura modificada pelo fornecedor sem remover o app de fábrica |

Spotify e Pluto TV ficaram deliberadamente fora desta rodada.

## Apple TV

A versão 14.3.1 abria, mas o login permanecia carregando e terminava em erro. Antes de atribuir a falha a DRM ou certificação, foram verificados data/hora, conectividade validada e ausência de crash fatal. O pacote Android TV 17.0.5 exigia Android 8+, oferecia split `armeabi-v7a` e tinha o mesmo certificado SHA-256 do aplicativo instalado.

A atualização foi aplicada com `adb install-multiple -r`, usando somente `base.apk` e `split_config.armeabi_v7a.apk`. O parâmetro `-r` preservou os dados. Depois da instalação, o Package Manager informou versão 17.0.5, ABI primária `armeabi-v7a`; a `MainActivity` iniciou a frio sem exceção fatal. O usuário confirmou que o login passou a funcionar.

## Netflix

Uma APK Android TV compatível com API/ABI foi examinada, mas a atualização sobre o aplicativo de fábrica foi rejeitada por certificado diferente. Isso indica que o firmware distribui uma variante assinada por outra chave, não que a APK nova seja incompatível com Android ou ARMv7.

Não foi feita desinstalação, substituição forçada, limpeza de dados nem tentativa de contornar DRM/certificação. Remover a versão de fábrica poderia dificultar restauração e não garantiria reprodução, pois Netflix também pode depender de certificação do dispositivo, ESN e DRM. A próxima investigação deve primeiro preservar o pacote de fábrica e coletar evidências sanitizadas.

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
- Netflix permanece pendente e não há promessa de correção quando certificação, DRM ou assinatura do fornecedor forem requisitos.
