# Hardware e variantes

## O que foi observado na referência

O repositório estudado documenta uma unidade com Android 11, userspace 32 bits, modo `low_ram`, resolução 1280×720 e SoC Allwinner H713. Nessa unidade:

- HDMI abriu por `com.softwinner.awlivetv/.MainActivity`;
- projeção abriu por `com.htc.htcsettings/com.htc.activity.ProjectionActivity`;
- telas internas de keystone não eram exportadas para apps comuns;
- o launcher original não controlava diretamente foco, keystone ou imagem.

Esses dados são evidência de uma variante, não definição da família HY300.

## Como este projeto identifica a unidade

O diagnóstico registra fabricante/modelo declarados, `BOARD`, `HARDWARE`, `SOC_MODEL` quando disponível, Android/API, kernel, ABIs, RAM, armazenamento, resolução e densidade. Não registra serial, Android ID, rede ou contas.

Execute `scripts/collect-diagnostics.ps1` e anexe o relatório ao investigar uma nova variante. Antes de adicionar uma integração de fabricante, confirme por `cmd package resolve-activity` ou `dumpsys package` que o componente é exportado e iniciável sem privilégio.

## Matriz de hardware

| Variante | Android/API | SoC/ABI | RAM | Resolução | Configurações | HDMI | Status |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Unidade da referência | 11/30 | H713/armeabi-v7a | low_ram | 1280×720 | `com.htc.htcsettings` | `com.softwinner.awlivetv` | referência externa |
| Unidade física 2026-12-08 | 11/30 | `sun50iw12p1`/armeabi-v7a | 954316 kB, `low_ram` | 1280×720 @ 250 dpi | componente HTC resolvido | componente Softwinner resolvido | validação inicial |
| Dispositivo de teste B | pendente | pendente | pendente | pendente | pendente | pendente | não testado |

Na unidade física, o fabricante/modelo declarados são `askey`/`HY300`, a placa é `exdroid` e o kernel é `5.4.99`. O firmware não preenche `ro.soc.model`; portanto, o projeto registra `sun50iw12p1` como identificador de hardware e não deduz um modelo comercial de SoC. O armazenamento de dados anunciou 3,8 GiB, com cerca de 551 MiB livres no momento da coleta.

“Componente resolvido” significa que o Package Manager encontrou uma activity exportada. Configurações, Projeção e HDMI ainda precisam de teste visual pelo usuário antes de serem considerados funcionais, pois abrir HDMI pode trocar a fonte ativa.

### Controle remoto da unidade física

- OK curto e OK longo funcionam para abrir apps e alternar favoritos.
- HOME exibe o seletor entre o launcher original e o HY300 Revival.
- A tecla de menu (três linhas) continua sendo interceptada pelo firmware e abre as configurações antigas do projetor; o Revival não substitui esse comportamento nativo.
- A entrada HDMI foi adiada a pedido do usuário e permanece não testada.
