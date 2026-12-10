# Problemas conhecidos

- Nomes de pacote e activities do fabricante variam. Os fallbacks atuais cobrem a unidade documentada na referência e intents Android genéricas.
- Alguns firmwares impedem que apps comuns abram configurações de projeção ou entrada externa.
- Android 11+ limita visibilidade de pacotes. O APK usa `QUERY_ALL_PACKAGES` para diagnóstico local; uma publicação em loja exige revisão da política vigente.
- `getInstalledPackages` pode omitir pacotes em firmwares modificados apesar da permissão.
- A presença do Widevine e o valor do nível de segurança não provam certificação de um serviço.
- Ícones fornecidos por apps podem ter baixa qualidade ou proporções inadequadas para TV.
- Não há coleta automática de crash/logcat, por privacidade e custo de memória.
- Alguns firmwares sintetizam o clique de OK antes de entregar o evento de long-press. O launcher consome as teclas de ativação e diferencia clique curto/longo explicitamente; isso foi validado via ADB em uma unidade, mas controles físicos de outras variantes ainda precisam de teste.
- A tecla de menu de alguns HY300 é tratada diretamente pelo firmware e pode abrir a interface antiga de configurações. O launcher a deixa intacta para preservar as funções nativas do projetor.
- A Play Store da unidade física validada entrou em um ciclo de confirmação da conta. Isso não foi tratado pelo launcher; instalações solicitadas pelo proprietário foram feitas manualmente por ADB após validação de pacote, API, ABI e certificado.
- O Netflix de fábrica 2.7 inicia, mas apresenta `UI-113` e informa `SDK 2.0`, abaixo do mínimo 4.1.6 indicado pela Netflix. Relógio e conectividade básica estavam normais. A atualização Android TV 13.2.3 usa o mesmo pacote, mas outro certificado, e é bloqueada pelo Android. O projeto não remove, reseta, reassina nem substitui automaticamente o pacote e não promete contornar certificação ou DRM.
- O cliente móvel Netflix 9.95.0 para ARMv7 pôde ser instalado em paralelo com assinatura oficial, mas a reprodução falhou com erro `5.0`. A causa não foi atribuída sem evidência adicional; certificação, DRM, codecs e integração do firmware continuam possíveis limitações.
- Apple TV 14.3.1 falhou no login nessa unidade; a atualização preservando dados para 17.0.5 resolveu a autenticação. Reprodução prolongada ainda deve ser registrada separadamente.
