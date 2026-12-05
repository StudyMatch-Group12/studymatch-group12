# 12 — JMeter (Daniel)

## Operação e dados

Foi escolhido `GET /api/group-generations/{id}`: é a consulta dos resultados persistidos usada pela interface, exercita leitura na base de dados e serialização de grupos/membros/indicadores, sem criar novas gerações a cada amostra. Não é um teste do custo de gerar grupos, nem de autenticação PBKDF2. A fixture descartável contém 100 estudantes sintéticos sem competências (cold start) e uma geração de 20 grupos de 5. Todos os pedidos leem essa mesma geração.

Plano: [generation-read.jmx](../../quality/jmeter/generation-read.jmx). Cada resposta exige HTTP 200, 20 grupos e 100 membros; uma resposta errada conta como erro mesmo que devolva 200. Timeout de ligação: 5 s; resposta: 10 s; keep-alive ativo; pausa de 100 ms por utilizador. Asserções Groovy e geração do relatório executam no cliente JMeter.

## Execuções finais

Ensaios realizados em 2026-12-03, na mesma máquina Windows, com Java 25.0.4.1, Maven 3.9.16, Spring Boot 4.1.1, H2 2.4.240 em memória, JMeter 5.6.3 e Node 24.22.3 para calcular o resumo. SonarQube e ZAP foram encerrados antes destas medições. Foram feitos 20 pedidos de aquecimento antes de cada cenário. Duração agendada: 30 s por cenário; ramp-up incluído. Valores finais em [summary.json](evidence/performance-20261203-221654/summary.json).

| Medida | Baseline | Carga concorrente |
| --- | --- | --- |
| Utilizadores | 1 | 20 |
| Ramp-up | 1 s | 5 s |
| Duração agendada | 30 s | 30 s |
| Amostras | 247 | 4853 |
| Média | 8,842 ms | 8,067 ms |
| Mediana | 8 ms | 6 ms |
| p95 | 17 ms | 16 ms |
| Throughput observado | 8,306 pedidos/s | 163,511 pedidos/s |
| Taxa de erro | 0% | 0% |

O throughput aumentou cerca de 19,69 vezes para 20 vezes mais utilizadores. Nesta carga curta não se observou saturação nem erros. A média e o p95 ligeiramente inferiores na carga não provam que a concorrência torne a API mais rápida: a JVM e os caches continuam a aquecer, o cliente partilha CPU com o servidor e só há uma execução por cenário. Não se pode extrapolar capacidade máxima, latência MySQL ou comportamento de rede em produção. Para dimensionar uma instalação real seriam necessárias repetições, maior duração, base de dados real e gerador separado.

O throughput do resumo usa amostras divididas pelo intervalo entre o início da primeira e o fim da última resposta; não inclui o tempo de arranque do JMeter. Mediana e p95 usam nearest-rank sobre `elapsed`. Por isso o resumo de consola do JMeter, que usa a sua própria janela, pode mostrar um throughput ligeiramente diferente.

## Reprodução

1. Obter e extrair [Apache JMeter 5.6.3](https://archive.apache.org/dist/jmeter/binaries/), verificando o SHA-512 publicado.
2. Num terminal na raiz: `.\scripts\quality\start-fixture.ps1`. Aguardar `target/quality-fixture.json`; o serviço fica apenas em `127.0.0.1:18080` e não usa MySQL.
3. Noutro terminal: `.\scripts\quality\performance.ps1 -JMeterHome .tools/apache-jmeter-5.6.3`.
4. Consultar a nova pasta `docs/phase3/evidence/performance-<data-hora>/`. Encerrar a fixture com Ctrl+C.

O script executa JMeter em modo não gráfico com `-n -t ... -Jusers=... -Jramp=... -Jduration=30 -l ... -e -o ...`. O ID é lido da fixture, sem depender de um ID de produção. Os dashboards HTML e logs são gerados localmente e não devem ser incluídos nos commits. Os dashboards podem ser reconstruídos a partir dos JTL com `jmeter -g <ficheiro.jtl> -o <pasta-vazia>`.

Evidência bruta final: [baseline.jtl](evidence/performance-20261203-221654/baseline.jtl), [concurrent.jtl](evidence/performance-20261203-221654/concurrent.jtl) e [fixture.json](evidence/performance-20261203-221654/fixture.json). A execução exploratória anterior foi eliminada por ser redundante; a comparação acima usa apenas as duas execuções finais conservadas.

Referências: [execução CLI](https://jmeter.apache.org/usermanual/get-started.html) e [dashboards](https://jmeter.apache.org/usermanual/generating-dashboard).
