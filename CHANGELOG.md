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
- Análise SonarQube antes/depois, com Quality Gate final aprovado.
- Agente Mockito explícito, compatível com JaCoCo, e teste de arranque reativado com H2.
- Correção mínima do lockfile npm para permitir `npm ci`.
- CI de build/testes, MySQL via Compose e documentação de execução e entrega.

### Limitações conhecidas

- As medições de desempenho usam H2 local e dados sintéticos; não representam MySQL em produção.
- O scan ZAP é passivo sobre seis endpoints; não cobre toda a aplicação nem substitui uma auditoria.
- Permanecem problemas de manutenção anteriores, listados na evidência SonarQube.
- Contas antigas em texto simples não são migradas automaticamente.
- O frontend de produção precisa de alojamento estático, proxy `/api` e HTTPS.
- A publicação, tag e mudança de versão para v1.0.0 ficam pendentes da revisão e integração.
