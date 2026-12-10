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

## Validação visual de 2026-12-10

Uma evolução visual substituiu os botões simples de favoritos por cartões horizontais, reforçou o foco da grade e reorganizou a marca no cabeçalho, sem adicionar dependências, bitmaps de fundo ou animação contínua. A interface instalada na unidade física manteve três linhas completas em 1280×720. A navegação ADB alcançou o quinto favorito com rolagem horizontal e a quarta linha da grade com rolagem vertical; o usuário também confirmou o funcionamento pelo controle físico.

Como o Revival estava registrado como HOME, o script padrão podia reabrir o processo entre `force-stop` e `am start`, produzindo `TotalTime: 0`. Para a amostra controlada, Configurações foi colocada em primeiro plano antes de cada parada e abertura explícita. Quatro cold starts ficaram entre 781 e 798 ms. O PSS após dois segundos oscilou de 37409 a 74117 kB e o RSS de 122388 a 167528 kB, indicando variação de carregamento/GC que impede usar uma leitura isolada. Em uma execução acompanhada, após 30 segundos ociosos foram medidos 39313 kB de PSS e 122376 kB de RSS. Uma leitura intermediária de 15 segundos foi descartada porque o ADB voltou temporariamente ao estado de autorização.

Esses números são de build debug e não substituem a medição release nem uma série maior de ociosidade por 60 segundos. A alteração foi aceita porque não regrediu o cold start, preservou a quantidade de apps visíveis e a amostra ociosa final ficou abaixo do orçamento provisório de 60 MiB de PSS; a grande amplitude inicial continua sendo uma pendência de investigação.
