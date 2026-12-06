# Changelog

## 1.0.0 — 2026-12-06

Candidata preparada na #96 para revisão e integração. A tag e a GitHub Release ainda não foram publicadas.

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
- Triagem #95 integrada: atualização Spring Boot 4.1.3 e de dependências compatíveis do frontend, com correções e limitações documentadas no [relatório 18](docs/phase3/18-triagem-dependencias.md).
- Análise SonarQube Cloud no CI com importação do XML JaCoCo; execução de referência `48ef094` concluída com sucesso.
- Versões backend/frontend alinhadas em 1.0.0, script de empacotamento com manifesto e SHA-256 e [Release Notes preparadas](docs/releases/v1.0.0.md).
- Candidata 1.0.0 validada com 116 testes backend, 29 frontend, 25 verificações académicas, 14 asserções Postman e persistência após reinício em MySQL 8.4.13 (update 8.4.13.1).

### Limitações conhecidas

- As medições de desempenho usam H2 local e dados sintéticos; não representam MySQL em produção.
- O scan ZAP é passivo sobre seis endpoints; não cobre toda a aplicação nem substitui uma auditoria.
- Permanecem problemas de manutenção anteriores, listados na evidência SonarQube; o instantâneo Community Build não foi repetido após #92–#94.
- A triagem #95 está concluída, com 33 alertas remanescentes de dependências do tooling justificados no seu relatório; o estado verde do workflow de segurança não prova ausência de vulnerabilidades.
- MySQL 8.4 foi validado numa instância Windows isolada. Docker Compose não foi executado porque Docker não está disponível nesta máquina.
- Contas antigas em texto simples não são migradas automaticamente.
- O frontend de produção precisa de alojamento estático, proxy `/api` e HTTPS.
- As versões 1.0.0 estão preparadas; a tag, a publicação e a regeneração dos artefactos sobre o commit final aprovado continuam pendentes na #96. Os pacotes locais são candidatos e não substituem o build desse commit final.
