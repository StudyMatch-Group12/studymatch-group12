# Fase 3 — medição, melhoria e entrega

Os trabalhos de cobertura, desempenho (#83), segurança (#84) e manutenção (#85) estão integrados na `main`. O issue #86 prepara o build e a entrega, numa branch própria sujeita a revisão. A release v1.0.0 ainda não foi publicada.

## Relatórios e evidência

- [11 — JaCoCo e regressão](11-coverage.md)
- [12 — JMeter](12-performance.md)
- [13 — ZAP e testes manuais](13-security.md)
- [14 — SonarQube e manutenção](14-maintainability.md)
- [15 — Build e release](15-release.md)
- [16 — Dados iniciais de UCs e pesos](16-dados-iniciais.md)

Cada relatório identifica o âmbito, comandos, resultados e limitações das respetivas medições. Os testes com H2 e dados sintéticos não demonstram comportamento MySQL em produção.

A [configuração local](evidence/environment.json) e a [verificação do build](evidence/verification.json) registam a execução do issue #86. Estes registos não substituem nem repetem as medições JMeter, ZAP e SonarQube dos outros issues.

## Integração e entrega

Seguir `Issue → Branch → Implementation → Pull Request → Review → Merge`. Depois da revisão e integração, confirmar CI e instalação MySQL, atualizar versões para 1.0.0 e publicar a tag e release sobre o commit integrado. As instruções detalhadas estão no [relatório de release](15-release.md).
