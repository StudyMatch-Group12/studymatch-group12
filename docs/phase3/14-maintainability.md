# 14 — SonarQube e manutenção (Tiago)

## Análise reproduzível

Foi usado SonarQube Community Build **26.11.0.134175**, scanner Maven **5.1.0.4751** e perfil oficial **Sonar way comprehensive** para Java, nos dois lados da comparação. Fontes: `src/main/java`; testes: `src/test/java`; cobertura importada de `target/site/jacoco/jacoco.xml`. A baseline Sonar foi recolhida com produção ainda original e testes de caracterização já preparados. Não confundir esta baseline com a medição JaCoCo inicial, que usa apenas a suite anterior.

Para repetir, iniciar uma instalação local SonarQube, criar um projeto `studymatch-grupo12`, associar o perfil **Sonar way comprehensive**, criar um token e executar:

```powershell
.\scripts\quality\coverage.ps1 -Label after
$env:SONAR_TOKEN='<token local, não guardar no Git>'
.\scripts\quality\sonar.ps1 -Label after
```

O servidor por omissão é `http://127.0.0.1:9000`. O script espera o processamento, guarda métricas/problemas/Quality Gate e falha se a análise ou gate falhar. Os resultados incluem problemas já corrigidos com `resolution=FIXED`; o contador de problemas ativos é a métrica `code_smells`, não o tamanho da lista histórica.

## Problema, desenho e comparação

O Sonar identificou `java:S3776` no método `GroupMatcher.generate`: complexidade cognitiva **17**, acima de 15. O método misturava validação, política de dimensões, ordenação, escolha de destino e conversão de resultados. Foram extraídos métodos com responsabilidades explícitas e a classe pura `GroupSizePolicy`, que mantém a preferência por grupos de cinco quando existem várias soluções.

Não foram alterados fórmula, pesos, nível neutro 3, ordem por pontuação/ID ou desempate pelo primeiro grupo. Comparações estritas e ordem dos grupos foram preservadas. Testes com resultados conhecidos passaram antes/depois, além de entradas invertidas e todas as quantidades viáveis até 100.

| Métrica SonarQube | Antes | Depois |
| --- | --- | --- |
| Complexidade cognitiva — `GroupMatcher.java` | 28 | 13 |
| Complexidade ciclomática — `GroupMatcher.java` | 27 | 26 |
| Nova `GroupSizePolicy` — cognitiva / ciclomática | — | 3 / 4 |
| Cognitiva combinada matcher + política | 28 | 16 |
| Ciclomática combinada matcher + política | 27 | 30 |
| Complexidade cognitiva global | 161 | 149 |
| Complexidade ciclomática global | 384 | 388 |
| Linhas duplicadas / densidade | 0 / 0% | 0 / 0% |
| Code smells ativos | 36 | 34 |
| Dívida de manutenção estimada pelo Sonar | 234 min | 222 min |

A melhoria é menor complexidade cognitiva e responsabilidades separadas, com remoção do alerta S3776. A complexidade ciclomática agregada **aumentou**, pois cada método/classe extraído acrescenta uma base de contagem e foi adicionado um filtro; não se apresenta esse aumento como melhoria. As estimativas de dívida do Sonar são heurísticas, não horas efetivamente poupadas.

O primeiro gate depois do refactor encontrou uma asserção nova com duas chamadas potencialmente lançadoras (`S5778`). A preparação dos candidatos foi retirada da lambda e o teste voltou a passar. A análise final mantém o mesmo perfil e limites: **Quality Gate OK**, cobertura de código novo 100%, duplicação nova 0%, violações novas 0. Não foram desativadas regras ou marcados falsos positivos para obter aprovação. Continuam 34 problemas anteriores fora do âmbito deste refactor.

Evidência: [métricas antes](evidence/sonar-before/measures.json), [ficheiros antes](evidence/sonar-before/files.json), [problemas antes](evidence/sonar-before/issues-1.json), [perfil](evidence/sonar-before/profile.json), [métricas depois](evidence/sonar-after/measures.json), [ficheiros depois](evidence/sonar-after/files.json), [problemas depois](evidence/sonar-after/issues-1.json) e [gate final](evidence/sonar-after/gate.json).

Na recolha destes instantâneos, os ficheiros novos ainda não tinham blame Git por não estarem commitados. O aviso SCM não impediu a análise; o gate baseou-se no período local registado no JSON. A revisão SCM exata da execução não foi registada; os ficheiros de evidência foram depois versionados em `ab55072`. O servidor foi usado apenas para avaliação local e encerrado após a exportação.

Estes valores e o Quality Gate OK pertencem à comparação histórica da #85. Não representam uma reanálise do código após #92–#94. O [resumo final](00-quality-summary.md) distingue essa análise da cobertura e testes atuais. Para uma análise futura, usar uma etiqueta diferente em `sonar.ps1`, preservando estes resultados antes/depois.
