# Desempenho

## Baseline

| Cenário | Métrica | Launcher original | HY300 Revival | Dispositivo/data |
| --- | --- | --- | --- | --- |
| Cold start após force-stop | `TotalTime` | pendente | 716–1220 ms | unidade física, 2026-12-08, debug, 6 execuções estáveis em duas rodadas |
| Memória 2 s após cold start | Total PSS/RSS | pendente | 59732–65241 kB / 161692–163396 kB | unidade física, 2026-12-08, debug, 6 execuções estáveis em duas rodadas |
| Abrir lista com N apps | tempo/foco responsivo | pendente | pendente | pendente |
| Alternar cinco apps | LMK/reloads | pendente | pendente | pendente |

Use `scripts/measure-performance.ps1`. Faça pelo menos três rodadas, descarte a primeira somente se documentar aquecimento e não compare dispositivos diferentes como se fossem a mesma amostra.

## Orçamento inicial

- Sem processo de serviço do projeto após sair do launcher.
- APK release sem recursos bitmap grandes.
- Nenhum polling periódico.
- Listagem de apps fora da thread principal.
- Meta provisória: cold start abaixo de 1,5 s e PSS ocioso abaixo de 60 MiB no hardware de referência. São metas a medir, não resultados.

O cold start debug estável medido atende à meta provisória. A primeira execução imediatamente após reinstalar o APK levou 1669 ms e 66278 kB de PSS; ela foi registrada como aquecimento pós-instalação e excluída da faixa estável acima. O PSS estável variou aproximadamente entre 58,3 e 63,7 MiB, portanto ainda pode ultrapassar a meta de 60 MiB; release assinado e ociosidade de 60 segundos ainda precisam ser medidos. RSS inclui páginas compartilhadas e não deve ser interpretado como memória exclusivamente privada do app.
