# Changelog

## Unreleased — candidato a v1.0.0

### Funcionalidades das fases 1 e 2

- Contextos com seleção e validação de participantes.
- Grupos determinísticos de 4 ou 5, com competências e cold start.
- Persistência de gerações, histórico e explicações dos resultados.
- Fluxo React para preparar contextos, gerar e consultar grupos.
- Exportação CSV UTF-8 da geração selecionada, com proteção contra fórmulas.
- Autorização das operações de agrupamento e armazenamento PBKDF2 de novas palavras-passe.
- Coleção Postman com fluxo de integração.

### Medição e melhorias da fase 3

- Evidência JaCoCo antes/depois e testes de regressão de autorização e matching.
- Limite de 100% de cobertura de linhas e ramos para o filtro de autorização e matcher.
- Plano JMeter parametrizado, duas cargas e resumo reproduzível das medições.
- Scan passivo ZAP antes/depois e testes manuais HTTP da API.
- Cabeçalhos `nosniff` e `no-store`; erros de registo deixam de devolver detalhes internos.
- Separação da política de dimensões e das responsabilidades do matching.
- Análise SonarQube antes/depois, com Quality Gate aprovado no instantâneo histórico do refactor.
- Agente Mockito explícito, compatível com JaCoCo, e teste de arranque reativado com H2.
- Correção mínima do lockfile npm para permitir `npm ci`.
- CI de build/testes, MySQL via Compose e documentação de execução e entrega.
- Registo com DTO e criação de uma entidade nova no servidor, impedindo alterações a estudantes existentes por IDs enviados no pedido (#92).
- Política CORS centralizada, com origens configuráveis, tratamento de preflights e respostas de autorização (#93).
- Dados iniciais transacionais de 11 UCs e 19 pesos, preservando UCs existentes; evidência do percurso académico em MariaDB 10.4.32 (#94).
- Resumo das seis métricas obrigatórias, proveniência dos resultados e comparação das melhorias; verificação após #94 com 116 testes backend, 29 frontend e 14 asserções Postman (#97). Ver [resumo de qualidade](docs/phase3/00-quality-summary.md).

### Limitações conhecidas

- As medições de desempenho usam H2 local e dados sintéticos; não representam MySQL em produção.
- O scan ZAP é passivo sobre seis endpoints; não cobre toda a aplicação nem substitui uma auditoria.
- Permanecem problemas de manutenção anteriores, listados na evidência SonarQube; o instantâneo Community Build não foi repetido após #92–#94.
- A triagem dos alertas de dependências é acompanhada na #95; o estado verde do workflow de segurança não prova ausência de vulnerabilidades.
- A evidência MariaDB 10.4.32 não demonstra o arranque em MySQL 8.4/Compose, ainda acompanhado na #96.
- Contas antigas em texto simples não são migradas automaticamente.
- O frontend de produção precisa de alojamento estático, proxy `/api` e HTTPS.
- A publicação, tag e mudança de versão para v1.0.0 continuam pendentes na #96. A #86 e as correções #92–#94 já estão integradas e o CI de `c8f1eae` passou.
