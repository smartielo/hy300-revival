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

## Matriz a preencher em hardware real

| Variante | Android/API | SoC/ABI | RAM | Resolução | Configurações | HDMI | Status |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Unidade da referência | 11/30 | H713/armeabi-v7a | low_ram | 1280×720 | `com.htc.htcsettings` | `com.softwinner.awlivetv` | referência externa |
| Dispositivo de teste A | pendente | pendente | pendente | pendente | pendente | pendente | não testado |
| Dispositivo de teste B | pendente | pendente | pendente | pendente | pendente | pendente | não testado |
