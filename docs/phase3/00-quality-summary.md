# Resumo final de qualidade — Sprint 3

## Estado verificado em 6 de dezembro de 2026

O código integrado de referência é `c8f1eae6417adcc27e72dcc39a05d30b33c0cfa2`. Inclui as correções de registo (#92, PR #98), CORS (#93, PR #99) e dados iniciais (#94, PR #100). Os três PRs foram revistos e integrados. A [verificação local](evidence/final-20261206/verification.json) passou com **116 testes backend**, **29 testes frontend** e **14 asserções Postman em 12 pedidos**, sem falhas ou testes ignorados no backend.

O [CI de build e regressão desse commit](https://github.com/StudyMatch-Group12/studymatch-group12/actions/runs/47688386770) passou nos jobs backend e frontend. A [consulta do estado GitHub](evidence/final-20261206/github-status.json) conserva os links e os resultados observados. A GitHub Release ainda não está publicada; a entrega é acompanhada na [#96](https://github.com/StudyMatch-Group12/studymatch-group12/issues/96).

## Métricas obrigatórias e interpretação

Os valores JaCoCo foram recolhidos novamente após #94. Os valores SonarQube são os instantâneos históricos do refactor #85, identificados abaixo; **não são uma nova análise de `c8f1eae`**.

| Métrica | Resultado e origem | Interpretação |
| --- | --- | --- |
| Cobertura de linhas | **84,85%**, 767/904; JaCoCo atual, `c8f1eae` | Mede linhas executadas, não a qualidade das asserções. Existem 137 linhas não cobertas. Matcher e filtro de autorização mantêm 100% de linhas e ramos. |
| Cobertura de ramos | **80,30%**, 212/264; JaCoCo atual, `c8f1eae` | Restam 52 ramos não exercitados. As regras críticas de matching e autorização são verificadas também pelo limite JaCoCo do build. |
| Complexidade ciclomática | **388** global; SonarQube histórico após #85, contra 384 antes | O matcher passou de 27 para 26, mas matcher + política de dimensões passaram de 27 para 30. A extração de métodos/classes não reduziu a contagem agregada de caminhos. |
| Linhas duplicadas | **0 linhas / 0,0%**; SonarQube histórico após #85 | Não foram identificados blocos duplicados nesse âmbito Java. Este resultado não cobre o frontend nem demonstra ausência de duplicação no código posterior. |
| Problemas de manutenção | **34 code smells ativos**, contra 36; SonarQube histórico após #85 | Foi removido o alerta de complexidade do matching. Permaneceram problemas anteriores; o enunciado pede análise e decisão, não a eliminação de todos os avisos. |
| Métrica adicional: complexidade cognitiva | **149** global, contra 161; matcher 28 → 13 e matcher + política 28 → 16; SonarQube histórico | Foi escolhida por medir a dificuldade de seguir o fluxo de controlo. Ajuda a avaliar a separação de responsabilidades, mesmo quando a complexidade ciclomática agregada aumenta. |

Evidência atual: [resumo JaCoCo](evidence/final-20261206/coverage-summary.json), [XML](evidence/final-20261206/jacoco.xml) e [CSV](evidence/final-20261206/jacoco.csv). Evidência SonarQube: [antes](evidence/sonar-before/measures.json), [depois](evidence/sonar-after/measures.json), [problemas](evidence/sonar-after/issues-1.json) e [interpretação detalhada](14-maintainability.md).

A lógica de perfis e geração tem cobertura de linhas de 97,44% em `PerfilCompetenciasService`, 96,81% em `GroupGenerationService` e 86,21% em `ColdStartService`. Os controllers de competências (36,36%) e cold start (45,45%) continuam menos exercitados; a prioridade de testes futuros são os caminhos HTTP de entrada inválida e erros desses controllers. A #97 regista essa decisão e não altera código para subir a percentagem.

## Proveniência e comparabilidade

| Medição | Revisão / registo | Ferramenta e âmbito |
| --- | --- | --- |
| Testes, cobertura e Postman atuais | Código integrado `c8f1eae`, execução de 2026-12-06; [ambiente e resultados](evidence/final-20261206/verification.json) | JaCoCo 0.8.13, Surefire 3.5.6, Maven Wrapper 3.9.16, Temurin 25.0.4.1 com compilação release 21, Spring Boot 4.1.1 e H2 2.4.240. Frontend com Node 24.22.3; coleção Postman executada por Newman 6.2.1. |
| JaCoCo antes/depois de #82 | Base `04dbeae`, com a configuração dos agentes descrita no [relatório 11](11-coverage.md); resultados versionados em `7c499c8` | Mesmo denominador: linhas 690/867 → 693/867; ramos 201/266 → 207/266. Esta comparação isola o reforço dos testes. |
| SonarQube antes/depois de #85 | Instantâneos versionados em `ab55072`; a revisão SCM exata analisada não foi registada, pois a medição antecedeu os commits dos ficheiros novos | Community Build 26.11.0.134175, scanner Maven 5.1.0.4751, perfil Java Sonar way comprehensive; fontes `src/main/java`, testes `src/test/java`, cobertura importada de JaCoCo. Não se atribuem estas medidas ao commit final. |
| JMeter de 2026-12-03 | Evidência versionada em `022d491`; [relatório 12](12-performance.md) | JMeter 5.6.3, GET de uma geração persistida, H2 local, 100 estudantes, 20 grupos; baseline e carga de 1/20 utilizadores durante 30 s. |
| ZAP antes/depois de #84 | Evidência versionada em `cb6829b`; [relatório 13](13-security.md) | ZAP 2.17.1, scan passivo de seis endpoints da fixture H2 e testes manuais HTTP. Não é uma auditoria completa da aplicação. |
| Dados iniciais de #94 | Evidência versionada em `4fec644` e integrada em `c8f1eae`; [relatório 16](16-dados-iniciais.md) | MariaDB 10.4.32 em instância descartável: 3 competências, 11 UCs e 19 pesos, sem duplicação no segundo arranque; 25 verificações do percurso académico. Não foi MySQL 8.4. |

A execução local atual preservou duas alterações pré-existentes que repetem os mesmos valores de CORS em `.env.example` e `application.properties`; não alteram a lista efetiva e ficam fora da #97. Não havia alterações locais ao código Java ou frontend durante a medição. O CI confirma separadamente o commit integrado em Java 21.

Os denominadores atuais (904 linhas e 264 ramos) diferem dos da comparação #82 (867 e 266), após refactor e novas funcionalidades. A subida para 84,85%/80,30% não deve ser apresentada como efeito exclusivo de acrescentar testes. Os resultados originais são preservados; não foram substituídos pelos valores atuais.

## Melhorias: problema → evidência → modificação → verificação

| Problema e evidência | Modificação | Verificação e resultado |
| --- | --- | --- |
| `GroupMatcher.generate` misturava várias responsabilidades; alerta S3776, complexidade cognitiva 17 no método | Extração de métodos de validação, ordenação e escolha de grupo, e de `GroupSizePolicy` (#85) | Testes de caracterização e regressão; complexidade cognitiva do matcher 28 → 13 e remoção do alerta no instantâneo Sonar. Fórmula e desempates preservados. |
| Filtro de autorização com 92,86% de linhas e 80% de ramos; matcher com 98,65% e 93,75% | Testes para credenciais malformadas, configuração incompleta, cold start, desempates e dimensões (#82) | Ambos chegaram a 100% de linhas e ramos; o build atual continua a impor esses limites. |
| Registo aceitava uma entidade com ID existente e podia alterar o estudante | DTO limitado aos campos de registo e construção de uma entidade nova no serviço (#92) | 10 testes de integração verificam, entre outros casos, preservação do estudante/histórico, rejeição de dados inválidos e ausência de palavras-passe nas respostas. |
| CORS com wildcard no histórico e configuração global fora do component scan | Política central num filtro anterior à autorização, com origens configuráveis e métodos/cabeçalhos limitados (#93) | 17 testes de CORS verificam origens, preflights, escrita autenticada, resposta 401 e recusa de wildcard; passam na suite atual. |
| Uma instalação limpa não tinha UCs nem pesos | Carregamento inicial transacional por código de UC, preservando UCs existentes (#94) | Teste H2 de contagens/idempotência e evidência MariaDB do percurso nota → perfil → grupos, incluindo a transição do cold start. |
| ZAP identificou cinco respostas sem `X-Content-Type-Options`; erros de registo podiam expor detalhes internos | Cabeçalhos `nosniff`/`no-store` e mensagem genérica para erros inesperados (#84) | Scan histórico após correção com zero alertas no âmbito definido; testes manuais e teste de não divulgação de SQL/dados sensíveis. |

## Integração, desempenho e entrega

Atualização #96: a base integrada passou a `48ef094`, incluindo #95 e a análise SonarQube Cloud com importação JaCoCo. A candidata 1.0.0 passou os builds, testes e a validação MySQL descritos nas [Release Notes](../releases/v1.0.0.md) e na [evidência própria](evidence/release-1.0.0/verification.json). As tabelas anteriores conservam a proveniência original; não se atribuem os seus instantâneos SonarQube Community Build à candidata.

- **Postman:** coleção exportada executada de ponta a ponta; [instruções, âmbito e resultados](17-integracao-final.md), com [resumo sem credenciais](evidence/final-20261206/postman-summary.json). O percurso académico com notas e cold start tem evidência própria na #94; a coleção de agrupamento não o substitui.
- **JMeter:** baseline/carga com médias de 8,842/8,067 ms, medianas de 8/6 ms, p95 de 17/16 ms, throughput de 8,306/163,511 pedidos/s e 0% de erros. O ensaio curto não demonstrou saturação e não estima capacidade MySQL ou de produção. [Dados e interpretação](12-performance.md).
- **Segurança:** #92/#93 e a [triagem #95](18-triagem-dependencias.md) estão integradas. O Quality Gate Community Build preservado pertence à análise histórica de código novo. O CI Cloud de `48ef094` passou e importou JaCoCo. O workflow Drogonsec distingue falhas técnicas de findings, mantendo alertas informativos; o seu estado verde continua sem provar ausência de vulnerabilidades.
- **Base de dados:** a evidência MariaDB da #94 é histórica. A #96 validou o JAR candidato 1.0.0 em MySQL 8.4.13 (update 8.4.13.1), incluindo notas, perfis, cold start, grupos, CSV e persistência após reinício. Docker Compose não foi executado.
- **Release:** versões 1.0.0, CHANGELOG, notas e pacotes candidatos preparados na #96. Não houve criação de commit, tag ou GitHub Release nesta preparação. A publicação requer revisão, integração, CI e regeneração dos artefactos a partir do commit final limpo.

## Repetir a verificação

Executar `mvnw clean test package`, os testes frontend e a coleção segundo o [relatório 17](17-integracao-final.md). O HTML JaCoCo é gerado em `target/site/jacoco/index.html`. Para novas medições usar uma etiqueta própria nos scripts de cobertura/Sonar e conservar commit, ambiente, relatórios e limitações. A reanálise Community Build do código após #92–#94 requer o servidor e token descritos no [relatório 14](14-maintainability.md); os resultados aqui identificados como históricos não foram reexecutados na #97.
