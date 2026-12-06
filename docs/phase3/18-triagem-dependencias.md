# 18 — Triagem dos alertas de dependências (Tiago)

## Âmbito e fonte

Relatório do Drogonsec 0.4.0 gerado no PR #100 (2026-12-06, 18:55 UTC): **101 alertas** — 84 de dependências (73 do frontend, 11 do backend), 15 de código e 2 de segredos. Este documento trata dos 84 de dependências e dos 2 segredos. Os 15 de código (quase todos "Unhandled promise rejection", mais a falta de Content-Security-Policy) ficam fora da issue #95.

## Origem dos alertas

- **Backend (11 alertas, 3 pacotes):** `tomcat-embed-core`, `jackson-core` e `jackson-databind`, trazidos pelo Spring Boot. Correm em produção.
- **Frontend (73 alertas):** todos chegam pelo `react-scripts` 5.0.1 (Create React App), que é ferramenta de compilar, testar e servir em desenvolvimento. Exceções: `http-proxy-middleware` 4.2.0 é uma `devDependency` direta do projeto, e `follow-redirects` vem de `axios` (dependência de execução), mas é o adaptador de Node, que o navegador não usa.
- **Verificação no código compilado:** depois de `npm run build`, procurei no JavaScript gerado (2 ficheiros, 648 KB) o nome de 12 dos pacotes sinalizados (`node-forge`, `webpack-dev-server`, `postcss`, `svgo`, `nth-check`, `fast-uri`, `body-parser`, `serialize-javascript`, `follow-redirects`, `underscore`, `uuid` e `webpack-dev-middleware`). Nenhum aparece; só `axios`, `recharts` e `react`, que não estão sinalizados. É um indício forte e não uma prova de não-exploração.

## Decisões

| Gravidade | Pacote | Versão | Corrigir para | Alertas | Origem | Decisão |
| --- | --- | --- | --- | --- | --- | --- |
| CRITICAL | `node-forge` | 1.4.0 | 1.4.4 | 22 | react-scripts | Corrigido: `package-lock.json` compatível |
| CRITICAL | `websocket-driver` | 0.7.5 | 0.8.3 | 8 | react-scripts | Justificado: `sockjs` pede `^0.7.4` e a correção está na 0.8.3 |
| CRITICAL | `webpack-dev-server` | 4.15.2 | 5.2.6 | 6 | react-scripts | Justificado: pede versão maior, incompatível com o `react-scripts` 5 |
| CRITICAL | `postcss` | 7.0.39 | 8.5.23 | 5 | react-scripts | Justificado: pede versão maior, incompatível com o `react-scripts` 5 |
| CRITICAL | `tools.jackson.core:jackson-databind` | 3.1.5 | 3.1.7 | 5 | backend, via Spring Boot | Corrigido: Spring Boot 4.1.3 |
| CRITICAL | `fast-uri` | 3.1.8 | 3.1.9 | 4 | react-scripts | Corrigido: `package-lock.json` compatível |
| CRITICAL | `org.apache.tomcat.embed:tomcat-embed-core` | 11.0.24 | 11.0.25 | 4 | backend, via Spring Boot | Corrigido: Spring Boot 4.1.3 |
| CRITICAL | `svgo` | 1.3.2 | 2.8.4 | 3 | react-scripts | Justificado: pede versão maior, incompatível com o `react-scripts` 5 |
| CRITICAL | `http-proxy-middleware` | 4.2.0 | 4.2.2 | 2 | direta (devDependency) | Corrigido: `package-lock.json` compatível |
| CRITICAL | `http-proxy-middleware` | 2.0.10 | 2.0.12 | 2 | react-scripts | Corrigido: `package-lock.json` compatível |
| CRITICAL | `tools.jackson.core:jackson-core` | 3.1.5 | 3.1.7 | 2 | backend, via Spring Boot | Corrigido: Spring Boot 4.1.3 |
| CRITICAL | `body-parser` | 1.20.8 | 1.20.9 | 1 | react-scripts | Corrigido: `package-lock.json` compatível |
| CRITICAL | `nth-check` | 1.0.2 | 2.0.1 | 1 | react-scripts | Justificado: pede versão maior, incompatível com o `react-scripts` 5 |
| CRITICAL | `qs` | 6.16.0 | 6.16.1 | 1 | react-scripts | Corrigido: `package-lock.json` compatível |
| CRITICAL | `terser` | 5.51.2 | 5.51.3 | 1 | react-scripts | Corrigido: `package-lock.json` compatível |
| CRITICAL | `uuid` | 8.3.2 | 11.1.1 | 1 | react-scripts | Justificado: pede versão maior, incompatível com o `react-scripts` 5 |
| CRITICAL | `webpack-dev-middleware` | 5.3.4 | 7.4.6 | 1 | react-scripts | Justificado: pede versão maior, incompatível com o `react-scripts` 5 |
| CRITICAL | `ws` | 8.22.0 | 8.23.0 | 1 | react-scripts | Corrigido: `package-lock.json` compatível |
| CRITICAL | `ws` | 7.5.13 | 7.5.14 | 1 | react-scripts | Corrigido: `package-lock.json` compatível |
| HIGH | `cross-spawn` | 7.0.6 | 7.1.1 | 3 | react-scripts | Corrigido: `package-lock.json` compatível |
| HIGH | `serialize-javascript` | 6.0.2 | 7.1.3 | 3 | react-scripts | Justificado: pede versão maior, incompatível com o `react-scripts` 5 |
| HIGH | `serialize-javascript` | 4.0.0 | 7.1.3 | 2 | react-scripts | Justificado: pede versão maior, incompatível com o `react-scripts` 5 |
| HIGH | `follow-redirects` | 1.16.1 | 1.16.2 | 1 | via axios | Corrigido: `package-lock.json` compatível |
| HIGH | `glob` | 7.2.3 | 14.0.6 | 1 | react-scripts | Justificado: pede versão maior, incompatível com o `react-scripts` 5 |
| HIGH | `postcss-selector-parser` | 6.1.4 | 6.1.5 | 1 | react-scripts | Corrigido: `package-lock.json` compatível |
| HIGH | `underscore` | 1.13.6 | 1.13.8 | 1 | react-scripts | Justificado: `jsonpath` fixa a versão `1.13.6` |
| MEDIUM | `@tootallnate/once` | 1.1.2 | 2.0.1 | 1 | react-scripts | Justificado: pede versão maior, incompatível com o `react-scripts` 5 |

Dos 84 alertas, **51 ficam corrigidos** (11 do backend e 40 do frontend) e **33 justificados**.

## O que foi alterado

- **Backend:** Spring Boot 4.1.1 → 4.1.3 no `pom.xml` (versão de correções da mesma linha). Segundo as tabelas de versões do Spring Boot, o Tomcat passa de 11.0.24 para 11.0.27 e o Jackson de 3.1.5 para 3.1.8, ambos acima das versões corrigidas. A suite do backend passa: 116 testes.
- **Frontend:** `package-lock.json` atualizado com `npm update` apenas dentro dos intervalos de versões que o projeto já aceita; o `package.json` não mudou. Numa instalação limpa (`npm ci`) passam os 29 testes e o build compila. O `npm audit` desce de 69 para 59 alertas (critical de 2 para 1, high de 21 para 16).
- **Não se fizeram atualizações incompatíveis só para baixar a contagem.** Os 33 alertas justificados pedem versões maiores de ferramentas que o `react-scripts` 5 não aceita (`webpack-dev-server` 5, `postcss` 8, `svgo` 2, `uuid` 11, `serialize-javascript` 7, `glob` 14, entre outras) ou estão presos pelo pacote que os usa. A solução real seria substituir o `react-scripts`, que já não tem manutenção, por outra ferramenta de build: é uma mudança grande, fora desta issue, e fica como recomendação.

## Segredos

- **LEAK-120, HIGH, `scripts/quality/validar-dados-iniciais.mjs`:** o script de validação tinha a palavra-passe de teste escrita no ficheiro. **Corrigido:** passa a ler `GROUP_ADMIN_USERNAME` e `GROUP_ADMIN_PASSWORD` do ambiente, e as palavras-passe dos alunos de teste são geradas em cada execução.
- **LEAK-120, LOW, `StudentRegistrationApiTest.java:41`:** palavra-passe de um teste. **Justificado:** é um valor de fixture intencional, sem valor fora do teste. O próprio scanner já o classifica como fixture de teste.

## Política do CI

O Drogonsec termina com código 1 quando encontra alertas HIGH ou CRITICAL, mas também quando falha, por isso o código de saída não distingue os dois casos. O workflow antigo escondia ambos (`continue-on-error` e `|| true`). Agora:

- **O scanner falhou** (não gerou relatório HTML nem JSON válido): o job **falha**. Um último passo verifica que `drogonsec-report.html` existe e que o JSON contém `total_findings`.
- **O scanner encontrou alertas:** o job continua a **informar sem bloquear**. O resumo aparece em comentário no PR e o relatório completo no artefacto `drogonsec-report`. Quem faz a review deve ler o comentário.

O passo foi testado com quatro situações: relatório real (válido), JSON em falta, JSON inválido e HTML vazio (as três últimas falham).

## Verificação e novo scan

Backend (`./mvnw test`): 116 testes sem falhas. Frontend: 29 testes e build.

O scan foi repetido no PR (2026-12-06, 19:33 UTC) e os relatórios completos estão guardados em [antes](evidence/triagem-dependencias/antes/drogonsec-report.json) e [depois](evidence/triagem-dependencias/depois/drogonsec-report.json) (HTML na mesma pasta):

| Medida | Antes | Depois |
| --- | --- | --- |
| Alertas no total | 101 | 48 |
| Critical | 47 | 22 |
| High | 37 | 10 |
| Medium | 2 | 1 |
| Low | 15 | 15 |
| Dependências do backend (`pom.xml`) | 11 | **0** |
| Dependências do frontend | 73 | 33 |
| Segredos | 2 (1 HIGH, 1 LOW) | 1 (LOW, fixture de teste) |

Os 33 alertas de dependências que sobram são exatamente os que esta triagem justifica (11 pacotes, 12 versões, do `react-scripts`: `websocket-driver`, `webpack-dev-server`, `postcss`, `svgo`, `serialize-javascript`, `nth-check`, `uuid`, `webpack-dev-middleware`, `glob`, `underscore` e `@tootallnate/once`), por isso 84 − 51 corrigidos = 33. Os alertas de código (SAST) passaram de 15 para 14 e continuam fora desta issue.

Este scan correu sobre o commit anterior à regeneração do `package-lock.json` com o npm 10. Comparei os dois ficheiros e as versões dos 21 pacotes sinalizados são as mesmas.

## Limitações

- O Drogonsec e o `npm audit` contam de forma diferente (101 alertas contra 69 vulnerabilidades) e o Drogonsec atribui CVSS 9.0 a quase tudo o que classifica como Critical.
- A aplicabilidade foi avaliada pelo caminho de dependência e pela procura no código compilado, não por uma tentativa de exploração.
- O novo scan confirma o backend: deixou de haver alertas no `pom.xml`.
