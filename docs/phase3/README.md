# Fase 3 — medição, melhoria e entrega

Estado verificado em 2026-12-06 no commit integrado `c8f1eae`: os trabalhos #82–#86 e as correções #92, #93 e #94 estão na `main`. O CI desse commit passou. A release ainda não foi publicada; as pendências de entrega são acompanhadas na [#96](https://github.com/StudyMatch-Group12/studymatch-group12/issues/96), e a triagem de dependências na [#95](https://github.com/StudyMatch-Group12/studymatch-group12/issues/95).

## Relatórios e evidência

- [Resumo final — seis métricas, interpretação, melhorias e estado da entrega](00-quality-summary.md)
- [11 — JaCoCo e regressão](11-coverage.md)
- [12 — JMeter](12-performance.md)
- [13 — ZAP e testes manuais](13-security.md)
- [14 — SonarQube e manutenção](14-maintainability.md)
- [15 — Build e release](15-release.md)
- [16 — Dados iniciais de UCs e pesos](16-dados-iniciais.md)
- [17 — Integração final e reprodução da coleção Postman](17-integracao-final.md)
- [18 — Triagem dos alertas de dependências](18-triagem-dependencias.md)

Cada relatório identifica o âmbito, comandos, resultados e limitações das respetivas medições. Os testes com H2 e dados sintéticos não demonstram comportamento MySQL em produção.

A [configuração local](evidence/environment.json) e a [verificação do build](evidence/verification.json) originais pertencem à preparação #86. A [verificação após #94](evidence/final-20261206/verification.json), o [JaCoCo atual](evidence/final-20261206/coverage-summary.json) e o [Postman executado](evidence/final-20261206/postman-summary.json) identificam o commit e o ambiente atuais. Não substituem os instantâneos históricos JMeter, ZAP e SonarQube. A evidência de base de dados da #94 foi recolhida em MariaDB 10.4.32; MySQL 8.4/Compose continua por confirmar.

## Integração e entrega

O fluxo `Issue → Branch → Implementation → Pull Request → Review → Merge` foi seguido nas correções integradas. O [CI da main](https://github.com/StudyMatch-Group12/studymatch-group12/actions/runs/47688386770) passou. Falta concluir a confirmação MySQL 8.4, o versionamento, a tag e a GitHub Release na #96. Consultar o [relatório de release](15-release.md) e o [resumo de qualidade](00-quality-summary.md).
