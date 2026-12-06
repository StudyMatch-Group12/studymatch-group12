# 15 — Build reproduzível e entrega

## Estado e dependências

A preparação original #86 foi integrada no PR #91. A base atual é `48ef094`, com #92–#95 e #97 integradas. O [CI dessa base](https://github.com/StudyMatch-Group12/studymatch-group12/actions/runs/47693432078) passou na segunda tentativa, incluindo a análise SonarQube Cloud com importação de um relatório JaCoCo. A #96 alinha as versões Maven, frontend e lockfile em **1.0.0** e prepara as [Release Notes](../releases/v1.0.0.md), os artefactos e os checksums.

A tag e a GitHub Release não são criadas nesta preparação: devem usar o commit final revisto e integrado.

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

Os testes Java usam H2 isolada e dispensam MySQL. O teste de contexto está reativado com configuração H2 explícita. A triagem #95 atualizou dependências compatíveis e regenerou o lockfile com npm 10; a #96 altera apenas as versões de release nos manifestos, sem atualizar dependências.

O workflow `Build and regression` executa os testes/builds nos PRs, na `main` e manualmente. A preparação #86 tem os seus resultados em [verification.json](evidence/verification.json) e [environment.json](evidence/environment.json), preservados como registos históricos. O [CI de `c8f1eae`](https://github.com/StudyMatch-Group12/studymatch-group12/actions/runs/47688386770) passou nos jobs backend e frontend. A [verificação local após #94](evidence/final-20261206/verification.json) passou com 116 testes backend, 29 testes frontend e 14 asserções Postman; o [resumo de qualidade](00-quality-summary.md) identifica o âmbito de cada medição.

## Artefactos e execução

| Artefacto | Caminho |
| --- | --- |
| Backend executável | `target/studymatch-backend-1.0.0.jar` |
| Relatórios JUnit | `target/surefire-reports/` |
| JaCoCo HTML/XML/CSV | `target/site/jacoco/` |
| Frontend estático | `frontend/build/` |
| Cobertura frontend | `frontend/coverage/` |

Executar o backend com `java -jar target/studymatch-backend-1.0.0.jar`, no terminal que contém as variáveis MySQL e do administrador. H2 e a fixture `QualityApplication` pertencem ao âmbito de teste e não integram a aplicação de produção. O frontend é uma distribuição separada; o alojamento de produção deve servir os ficheiros estáticos, encaminhar `/api` e fornecer HTTPS.

O [relatório 16](16-dados-iniciais.md) conserva a evidência histórica MariaDB da #94. Na #96, o JAR 1.0.0 foi executado sobre uma base nova em **MySQL Community Server 8.4.13, update 8.4.13.1**, usando a distribuição ZIP oficial Windows, com checksum publicado verificado, uma pasta de dados própria e portas 13306/18096 exclusivamente em loopback. Nenhuma base pessoal foi usada. Docker não está disponível; a configuração Compose permanece sem execução nesta máquina.

Passaram 25 verificações académicas e 14 asserções da coleção Postman. Depois de reiniciar o JAR, a geração e o CSV mantiveram-se, assim como as contagens de 11 UCs/19 pesos. Também passaram sete verificações do frontend de produção com proxy. A [evidência MySQL](evidence/release-1.0.0/mysql-validation.json), o [Postman](evidence/release-1.0.0/postman-mysql-summary.json), o [percurso académico](evidence/release-1.0.0/academic-workflow.txt) e o [frontend](evidence/release-1.0.0/frontend-smoke.json) registam os resultados sem credenciais.

Para repetir o percurso académico numa instalação descartável noutra porta, definir `STUDYMATCH_BASE_URL`, `GROUP_ADMIN_USERNAME` e `GROUP_ADMIN_PASSWORD` e executar `node scripts/quality/validar-dados-iniciais.mjs`. O backend deve ter o hash correspondente configurado. O script cria estudantes sintéticos e outros dados; usar uma base de teste.

## Empacotamento e proveniência

Depois dos builds backend/frontend, executar `.\scripts\release\package.ps1`. O script valida as versões, exige uma árvore Git limpa e gera em `target/release-v1.0.0/` o JAR, ZIP frontend, manifesto com o commit de origem e checksums SHA-256. Para preparar ficheiros de revisão antes do commit, usar `-AllowDirty`; o manifesto marca-os como `candidate: true`.

Os pacotes de revisão foram gerados e verificados: ZIP com index.html/assets, checksums consistentes e JAR sem H2 ou fixture QualityApplication. A [verificação da candidata](evidence/release-1.0.0/verification.json) conserva hashes, ambiente e limitações. Estes hashes pertencem aos candidatos locais, baseados em `48ef094` mais as alterações de preparação; não se atribuem a um commit final que ainda não existe.

## Notas preparadas para v1.0.0

Funcionalidades: estudantes e histórico académico, perfis de competências e cold start, contextos e participantes, grupos determinísticos de 4/5, gerações persistidas, histórico, explicações e exportação CSV. As operações de escrita de agrupamento exigem autorização.

Melhorias: regressão e cobertura de regras críticas, separação da política de dimensão, cabeçalhos de segurança, redução da informação interna nos erros, DTO de registo que impede alterações a estudantes existentes, CORS centralizado e dados iniciais de UCs/pesos. A documentação inclui JaCoCo, JMeter, ZAP e SonarQube com os respetivos âmbitos e datas, evidência de integração e instruções de build/testes.

Limitações: JMeter com H2/dados sintéticos; ZAP passivo de âmbito limitado; Community Build histórico; alertas remanescentes justificados na [triagem #95](18-triagem-dependencias.md); palavras-passe antigas sem migração automática; ausência de migrações de esquema; frontend de produção dependente de proxy/HTTPS. MySQL 8.4 Windows foi validado, mas Docker Compose não foi executado. O CI/Sonar Cloud da base `48ef094` passou; a candidata e os artefactos finais precisam do CI e do build do commit revisto.

## Publicação depois da revisão

1. Rever e fazer commit dos ficheiros da #96, abrir PR e obter revisão de outro membro. Confirmar que as alterações locais de configuração não fazem parte do commit por engano.
2. As versões e o CHANGELOG já estão preparados. Confirmar a data efetiva de publicação nas notas, integrar o PR e aguardar o CI/Sonar Cloud do commit de entrega.
3. Atualizar a `main` local com `git pull --ff-only` e confirmar que está limpa e coincide com o commit aprovado no CI.
4. Repetir os builds sobre esse commit limpo e executar `.\scripts\release\package.ps1` sem `-AllowDirty`. Confirmar no manifesto o commit correto e `candidate: false`, e verificar os checksums.
5. Sobre esse commit integrado e validado, criar a tag anotada: `git tag -a v1.0.0 -m "StudyMatch v1.0.0"`. Publicar com `git push origin v1.0.0`.
6. Criar a GitHub Release para `v1.0.0`, usando `docs/releases/v1.0.0.md` e atualizando o estado de candidata para publicada. Anexar JAR, ZIP frontend, manifesto e checksums. Descarregar os artefactos, comparar SHA-256 e registar o link na #96 e na #86. Só encerrar a #96 após esses passos.

Estes passos de publicação são futuros. Esta preparação não cria a tag nem publica a release.
