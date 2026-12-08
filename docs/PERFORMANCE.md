# Desempenho

## Baseline

| Cenário | Métrica | Launcher original | HY300 Revival | Dispositivo/data |
| --- | --- | --- | --- | --- |
| Cold start após force-stop | `TotalTime` | pendente | 716–1220 ms | unidade física, 2026-12-08, debug, 6 execuções estáveis em duas rodadas |
| Memória 2 s após cold start | Total PSS/RSS | pendente | 59732–65304 kB / 161692–165560 kB | unidade física, 2026-12-08, debug, 9 execuções estáveis em três rodadas |
| Abrir lista com N apps | tempo/foco responsivo | pendente | pendente | pendente |
| Alternar cinco apps | LMK/reloads | pendente | pendente | pendente |

Use `scripts/measure-performance.ps1`. Faça pelo menos três rodadas, descarte a primeira somente se documentar aquecimento e não compare dispositivos diferentes como se fossem a mesma amostra.

## Orçamento inicial

- Sem processo de serviço do projeto após sair do launcher.
- APK release sem recursos bitmap grandes.
- Nenhum polling periódico.
- Listagem de apps fora da thread principal.
- Meta provisória: cold start abaixo de 1,5 s e PSS ocioso abaixo de 60 MiB no hardware de referência. São metas a medir, não resultados.

O cold start debug estável medido atende à meta provisória. A primeira execução imediatamente após reinstalar o APK levou 1669 ms e 66278 kB de PSS; ela foi registrada como aquecimento pós-instalação e excluída da faixa estável acima. O PSS estável variou aproximadamente entre 58,3 e 63,8 MiB, portanto ainda pode ultrapassar a meta de 60 MiB; release assinado e ociosidade de 60 segundos ainda precisam ser medidos. RSS inclui páginas compartilhadas e não deve ser interpretado como memória exclusivamente privada do app.

Durante o redesenho da tela inicial, um protótipo que exibia três linhas carregando os drawables originais chegou a cerca de 83,6 MiB de PSS e foi rejeitado. A rasterização dos ícones no tamanho real de exibição trouxe a versão final de volta para 64,8–65,3 MB decimais (aproximadamente 63,3–63,8 MiB), sem reduzir a quantidade de apps visíveis.
