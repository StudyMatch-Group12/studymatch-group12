# 11 — cobertura e testes de regressão (Rodrigo)

## Baseline e interpretação

As duas medições foram feitas com `mvnw.cmd clean test package`, através de `scripts/quality/coverage.ps1`, sobre o `main` no commit `04dbeae`. A única alteração à baseline foi configurar explicitamente o agente Mockito no Surefire, mantendo `@{argLine}` para o agente JaCoCo continuar a medir. Sem esta configuração, o Mockito liga-se a si próprio em tempo de execução, o que o JDK já avisa que deixará de funcionar. Não foi removido nenhum teste nem excluído código de produção da medição.

| Medida JaCoCo | Antes | Depois |
| --- | --- | --- |
| Testes executados | 78 (1 ignorado) | 86 (1 ignorado) |
| Linhas cobertas / total | 690 / 867 (79,58%) | 693 / 867 (79,93%) |
| Ramos cobertos / total | 201 / 266 (75,56%) | 207 / 266 (77,82%) |
| Filtro de autorização — linhas | 26 / 28 (92,86%) | 28 / 28 (100%) |
| Filtro de autorização — ramos | 16 / 20 (80%) | 20 / 20 (100%) |
| Matcher — linhas | 73 / 74 (98,65%) | 74 / 74 (100%) |
| Matcher — ramos | 30 / 32 (93,75%) | 32 / 32 (100%) |

**O denominador não mudou.** O total de linhas (867) e de ramos (266) é igual antes e depois, e o código de produção não foi alterado. Toda a subida resulta de testes novos que executam código que antes não era exercitado.

A regra crítica escolhida é **falhar fechado quando a configuração de autorização está incompleta ou o Basic é malformado**. Os 4 testes novos do filtro cobrem esquema diferente de Basic, credenciais sem separador, nome de utilizador vazio, configuração parcial do servidor, rotas sob um contexto servlet, codificação inválida, preflight `OPTIONS` e pedidos alheios ao agrupamento. Também verificam que um pedido recusado não chega à cadeia MVC.

Os 4 testes novos do matcher fixam o desempate por ID no cold start independentemente da ordem de entrada, uma distribuição conhecida com complementaridade (também com a entrada invertida), a rejeição de entradas nulas, vazias ou com menos de 4 estudantes, e todas as dimensões viáveis entre 4 e 100 sem estudantes em falta ou repetidos, incluindo a rejeição de 11.

## Reprodução e evidência

```powershell
.\scripts\quality\coverage.ps1 -Label after
```

O script executa `mvnw.cmd clean test package` e guarda XML, CSV e resumo em `docs/phase3/evidence/coverage-after/`. O HTML navegável fica em `target/site/jacoco/index.html`.

O `jacoco:check` corre na fase `test` e exige 100% de linhas e ramos no filtro de autorização e no matcher. Se um teste destas regras for removido, o build falha com *"Coverage checks have not been met"*, o que foi confirmado executando a configuração nova com os testes anteriores.

- [XML antes](evidence/coverage-before/jacoco.xml), [CSV antes](evidence/coverage-before/jacoco.csv), [resumo antes](evidence/coverage-before/summary.json).
- [XML depois](evidence/coverage-after/jacoco.xml), [CSV depois](evidence/coverage-after/jacoco.csv), [resumo depois](evidence/coverage-after/summary.json).

Para repetir a baseline, fazer checkout de `04dbeae` numa pasta separada, copiar apenas o bloco `maven-surefire-plugin` do `pom.xml` e a pasta `scripts/quality`, e executar `.\scripts\quality\coverage.ps1 -Label before`. Executar a etiqueta `before` no código final apenas muda o nome do relatório; não recupera a suite antiga.

## Limitações

Esta comparação é histórica da #82. Nessa altura, o teste de arranque `StudymatchBackendApplicationTests` estava desativado; a #86 reativou-o com H2 isolada. A verificação atual após #94 tem 116 testes sem testes ignorados e cobertura de 84,85% de linhas e 80,30% de ramos, com denominadores diferentes dos da comparação acima. Consultar o [resumo final](00-quality-summary.md) e a [evidência atual](evidence/final-20261206/coverage-summary.json). Existem áreas menos cobertas; cobertura mede execução, não prova por si só a qualidade das asserções. Para novas medições, usar uma etiqueta própria no script e preservar os ficheiros before/after desta comparação.

Referência: [integração JaCoCo no SonarQube](https://docs.sonarsource.com/sonarqube-server/2026.1/analyzing-source-code/test-coverage/java-test-coverage).
