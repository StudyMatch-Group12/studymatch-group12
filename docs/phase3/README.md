# Fase 3 — medição, melhoria e entrega

Estado verificado em 2026-12-06: os trabalhos #82–#86, #92–#95 e #97 estão integrados, com base atual `48ef094`. O CI e a análise SonarQube Cloud dessa base passaram, incluindo a importação JaCoCo. A #96 prepara a candidata 1.0.0 em staging, com validação MySQL 8.4 concluída. A revisão, o CI do commit final, a tag e a GitHub Release ainda estão pendentes na [#96](https://github.com/StudyMatch-Group12/studymatch-group12/issues/96).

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
- [Release Notes da candidata v1.0.0](../releases/v1.0.0.md)
- [Verificação da candidata, artefactos e ambiente MySQL](evidence/release-1.0.0/verification.json)

Cada relatório identifica o âmbito, comandos, resultados e limitações das respetivas medições. Os testes com H2 e dados sintéticos não demonstram comportamento MySQL em produção.

A [configuração local](evidence/environment.json) e a [verificação do build](evidence/verification.json) originais pertencem à preparação #86. A [verificação após #94](evidence/final-20261206/verification.json), o [JaCoCo dessa revisão](evidence/final-20261206/coverage-summary.json) e o [Postman H2](evidence/final-20261206/postman-summary.json) identificam a medição de `c8f1eae`. A [verificação da candidata 1.0.0](evidence/release-1.0.0/verification.json) acrescenta MySQL 8.4, reinício/persistência, Postman e frontend de produção. Nenhuma destas execuções substitui os instantâneos históricos JMeter, ZAP e Community Build. Docker Compose não foi executado.

## Integração e entrega

O fluxo `Issue → Branch → Implementation → Pull Request → Review → Merge` foi seguido nas correções integradas. O [CI da base atual](https://github.com/StudyMatch-Group12/studymatch-group12/actions/runs/47693432078) passou. As versões 1.0.0 e os pacotes candidatos estão preparados; depois da revisão e integração, repetir o build e gerar os artefactos do commit final antes de publicar a tag/release e encerrar a #96. Consultar o [relatório de release](15-release.md) e o [resumo de qualidade](00-quality-summary.md).
