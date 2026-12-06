# 15 — Build reproduzível e entrega

## Estado e dependências

A preparação original #86 usou a base `755e4f2` e foi integrada no PR #91. Em 2026-12-06, a `main` está em `c8f1eae`, com #92, #93 e #94 também integradas e CI aprovado. As versões continuam `0.0.1-SNAPSHOT` no Maven e `0.1.0` no frontend. A versão final, a tag e a GitHub Release ainda não foram publicadas; a [#96](https://github.com/StudyMatch-Group12/studymatch-group12/issues/96) acompanha esses passos e a validação MySQL 8.4/Compose.

## Instalação limpa

Usar JDK 21, Node.js 24 e npm 10.9.4. O Maven Wrapper fornece Maven 3.9.16, sem depender da configuração da IDE. O primeiro build necessita de acesso à rede para descarregar dependências. Para alinhar npm com o CI, executar `npm install --global npm@10.9.4`.

Copiar `.env.example` para `.env`, escolher `DB_USERNAME`, `DB_PASSWORD` e `MYSQL_ROOT_PASSWORD`, e executar:

```powershell
Copy-Item .env.example .env
# Editar .env antes de iniciar o serviço
docker compose up -d --wait
```

O Compose usa MySQL 8.4 fixado por digest, publica a porta apenas em localhost e preserva os dados num volume. A porta 3306 deve estar livre. Havendo MySQL local, usar essa instalação ou mudar a porta publicada e ajustar `DB_URL`. `docker compose stop` para o serviço sem remover os dados. Alterar as palavras-passe no `.env` não altera automaticamente os utilizadores de um volume já inicializado.

Como alternativa ao Docker, criar `studymatch_db` em MySQL, com charset `utf8mb4`, e um utilizador com permissões sobre essa base. Hibernate cria/atualiza as tabelas; não existem migrações versionadas.

O Compose lê `.env`; o Spring Boot lê variáveis do processo. Definir no terminal do backend:

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/studymatch_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:DB_USERNAME='studymatch'
$env:DB_PASSWORD='<palavra-passe escolhida>'
.\mvnw.cmd spring-boot:run
```

Para criar contextos e gerar grupos, configurar também `GROUP_ADMIN_USERNAME` e `GROUP_ADMIN_PASSWORD_HASH`, conforme o [README](../../README.md#administração-do-agrupamento). Usar `PasswordHash.create` no JShell depois de compilar. Em PowerShell, colocar o hash entre aspas simples para preservar `$`. O administrador é independente das contas de estudante; sem estas variáveis, os POSTs protegidos devolvem 401.

Noutro terminal, executar `cd frontend`, `npm ci` e `npm start`. Abrir `http://localhost:3000`. O proxy de desenvolvimento encaminha `/api` para `http://localhost:8080`.

## Build e validação

```powershell
# Windows, na raiz
.\mvnw.cmd clean test package

cd frontend
npm ci
$env:CI='true'
npm test -- --watchAll=false --runInBand --coverage
npm run build
```

O script `.\scripts\quality\build.ps1` automatiza estes passos e termina com erro se algum falhar. Em Linux/macOS, executar `chmod +x mvnw` e `./mvnw clean test package`, seguidos dos mesmos comandos npm com `CI=true`.

Os testes Java usam H2 isolada e dispensam MySQL. O teste de contexto está reativado com configuração H2 explícita. A correção do lockfile acrescenta apenas a dependência transitiva `yaml` em falta; não atualiza as dependências diretas da aplicação.

O workflow `Build and regression` executa os testes/builds nos PRs, na `main` e manualmente. A preparação #86 tem os seus resultados em [verification.json](evidence/verification.json) e [environment.json](evidence/environment.json), preservados como registos históricos. O [CI de `c8f1eae`](https://github.com/StudyMatch-Group12/studymatch-group12/actions/runs/47688386770) passou nos jobs backend e frontend. A [verificação local após #94](evidence/final-20261206/verification.json) passou com 116 testes backend, 29 testes frontend e 14 asserções Postman; o [resumo de qualidade](00-quality-summary.md) identifica o âmbito de cada medição.

## Artefactos e execução

| Artefacto | Caminho |
| --- | --- |
| Backend executável | `target/studymatch-backend-0.0.1-SNAPSHOT.jar` |
| Relatórios JUnit | `target/surefire-reports/` |
| JaCoCo HTML/XML/CSV | `target/site/jacoco/` |
| Frontend estático | `frontend/build/` |
| Cobertura frontend | `frontend/coverage/` |

Executar o backend com `java -jar target/studymatch-backend-0.0.1-SNAPSHOT.jar`, no terminal que contém as variáveis MySQL e do administrador. H2 e a fixture `QualityApplication` pertencem ao âmbito de teste e não integram a aplicação de produção. O frontend é uma distribuição separada; o alojamento de produção deve servir os ficheiros estáticos, encaminhar `/api` e fornecer HTTPS.

O [relatório 16](16-dados-iniciais.md) conserva a validação de dados iniciais e do percurso académico em MariaDB 10.4.32. A instalação e o percurso completo em MySQL 8.4/Compose continuam por confirmar na #96. A [coleção Postman](../../postman/phase2.postman_collection.json) foi executada contra H2 após #94; as [instruções e evidência](17-integracao-final.md) permitem repetir a integração sem depender de uma base pessoal.

## Notas preparadas para v1.0.0

Funcionalidades: estudantes e histórico académico, perfis de competências e cold start, contextos e participantes, grupos determinísticos de 4/5, gerações persistidas, histórico, explicações e exportação CSV. As operações de escrita de agrupamento exigem autorização.

Melhorias: regressão e cobertura de regras críticas, separação da política de dimensão, cabeçalhos de segurança, redução da informação interna nos erros, DTO de registo que impede alterações a estudantes existentes, CORS centralizado e dados iniciais de UCs/pesos. A documentação inclui JaCoCo, JMeter, ZAP e SonarQube com os respetivos âmbitos e datas, evidência de integração e instruções de build/testes.

Limitações: medições com H2 e dados sintéticos; ZAP passivo de âmbito limitado; SonarQube Community Build histórico ainda sem reanálise após #92–#94; triagem de dependências pendente na [#95](https://github.com/StudyMatch-Group12/studymatch-group12/issues/95); palavras-passe antigas sem migração automática; ausência de migrações de esquema; frontend de produção dependente de proxy/HTTPS. A evidência MariaDB não substitui a validação MySQL 8.4/Compose. O CI remoto já está confirmado para `c8f1eae`; a release e a confirmação MySQL continuam na #96.

## Publicação depois da revisão

1. A #86 e as correções #92–#94 já estão integradas. Antes da publicação, confirmar as restantes pendências da #96, o CI do commit de entrega e a validação MySQL 8.4/Compose.
2. Numa branch de preparação final, alterar a versão Maven para `1.0.0` e executar `npm version 1.0.0 --no-git-tag-version` em `frontend`, atualizando manifesto e lockfile. Converter a secção Unreleased do CHANGELOG em `1.0.0` com a data real, e atualizar os caminhos do JAR na documentação.
3. Repetir o build completo, rever e integrar essas alterações. Atualizar a `main` local com `git pull --ff-only` e confirmar que está limpa e coincide com o commit aprovado no CI.
4. Sobre esse commit integrado, criar a tag anotada: `git tag -a v1.0.0 -m "StudyMatch v1.0.0"`. Publicar com `git push origin v1.0.0`.
5. Recolher o JAR e a distribuição frontend do build desse commit; comprimir `frontend/build/` num ZIP e gerar checksums SHA-256 com `Get-FileHash` ou `sha256sum`.
6. Criar uma GitHub Release para a tag `v1.0.0`, com as funcionalidades, melhorias, limitações e instruções acima. Anexar o JAR, ZIP frontend e ficheiro de checksums. Verificar os downloads e registar o link no issue #86 antes de o encerrar.

Estes passos de publicação são futuros. Esta preparação não cria a tag nem publica a release.
