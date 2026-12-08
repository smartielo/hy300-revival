# Desempenho

## Baseline planejado

| Cenário | Métrica | Launcher original | HY300 Revival | Dispositivo/data |
| --- | --- | --- | --- | --- |
| Cold start após force-stop | `TotalTime` | pendente | pendente | pendente |
| HOME ocioso por 60 s | Total PSS/RSS | pendente | pendente | pendente |
| Abrir lista com N apps | tempo/foco responsivo | pendente | pendente | pendente |
| Alternar cinco apps | LMK/reloads | pendente | pendente | pendente |

Use `scripts/measure-performance.ps1`. Faça pelo menos três rodadas, descarte a primeira somente se documentar aquecimento e não compare dispositivos diferentes como se fossem a mesma amostra.

## Orçamento inicial

- Sem processo de serviço do projeto após sair do launcher.
- APK release sem recursos bitmap grandes.
- Nenhum polling periódico.
- Listagem de apps fora da thread principal.
- Meta provisória: cold start abaixo de 1,5 s e PSS ocioso abaixo de 60 MiB no hardware de referência. São metas a medir, não resultados.
