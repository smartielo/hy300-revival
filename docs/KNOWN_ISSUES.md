# Problemas conhecidos

- Nomes de pacote e activities do fabricante variam. Os fallbacks atuais cobrem a unidade documentada na referência e intents Android genéricas.
- Alguns firmwares impedem que apps comuns abram configurações de projeção ou entrada externa.
- Android 11+ limita visibilidade de pacotes. O APK usa `QUERY_ALL_PACKAGES` para diagnóstico local; uma publicação em loja exige revisão da política vigente.
- `getInstalledPackages` pode omitir pacotes em firmwares modificados apesar da permissão.
- A presença do Widevine e o valor do nível de segurança não provam certificação de um serviço.
- O launcher ainda não recebe eventos de instalação durante a mesma sessão; voltar ao HOME recarrega favoritos, mas uma reinicialização da activity pode ser necessária para atualizar a grade.
- Ícones fornecidos por apps podem ter baixa qualidade ou proporções inadequadas para TV.
- Não há coleta automática de crash/logcat, por privacidade e custo de memória.
- Alguns firmwares sintetizam o clique de OK antes de entregar o evento de long-press. O launcher consome as teclas de ativação e diferencia clique curto/longo explicitamente; isso foi validado via ADB em uma unidade, mas controles físicos de outras variantes ainda precisam de teste.
- A tecla de menu de alguns HY300 é tratada diretamente pelo firmware e pode abrir a interface antiga de configurações. O launcher a deixa intacta para preservar as funções nativas do projetor.
