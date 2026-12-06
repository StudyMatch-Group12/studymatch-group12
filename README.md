# studymatch-group12
Adaptive Student Group Formation

## Build and run

Requirements: JDK 21, Node.js 24 and npm 10.9.4, and MySQL. Maven is supplied by the wrapper. Tests use isolated H2 databases and do not require MySQL.

For a fresh local MySQL database, copy `.env.example` to `.env`, choose `DB_PASSWORD` and `MYSQL_ROOT_PASSWORD`, then run `docker compose up -d --wait`. Docker is optional: an existing MySQL installation can also provide `studymatch_db`. The container binds only to localhost; if port 3306 is already occupied, use your existing database or change the published port and `DB_URL`. Do not commit `.env`.

Compose reads `.env`; Spring Boot reads process environment variables. Set `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` in the backend shell (PowerShell example):

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/studymatch_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:DB_USERNAME='studymatch'
$env:DB_PASSWORD='<the password chosen in .env>'
.\mvnw.cmd spring-boot:run
```

In a second terminal, run `cd frontend`, `npm ci` and `npm start`. Open `http://localhost:3000`. The development proxy forwards `/api` to `http://localhost:8080`. For the complete grouping workflow configure the administrator below. Stop the local database with `docker compose stop`; its named volume preserves data.

Run backend tests with `./mvnw test` and frontend tests with `cd frontend && npm test -- --watch=false`. Build the frontend with `npm run build` from `frontend`.

The release verification command is `./mvnw clean test package` (Windows: `.\mvnw.cmd clean test package`). On Windows, `./scripts/quality/build.ps1` also installs, tests and builds the frontend. Outputs are `target/studymatch-backend-1.0.0.jar`, `target/site/jacoco/index.html` and `frontend/build/`. Run the packaged backend with `java -jar target/studymatch-backend-1.0.0.jar`. The frontend build is a separate static application; its production host must forward `/api` to the backend and provide HTTPS.

See the [phase 3 evidence index](docs/phase3/README.md), [quality summary](docs/phase3/00-quality-summary.md), [release instructions](docs/phase3/15-release.md), [v1.0.0 candidate notes](docs/releases/v1.0.0.md) and [CHANGELOG](CHANGELOG.md). Issues #92–#95 and #97 are integrated; build and SonarQube Cloud analysis passed on `48ef094`. Version 1.0.0 and local release files are prepared, and clean MySQL 8.4 Windows validation passed. Final review, CI, tag and release publication remain tracked in [issue #96](https://github.com/StudyMatch-Group12/studymatch-group12/issues/96). Docker Compose was not executed on this machine.

Package reviewed builds with `.\scripts\release\package.ps1`; outputs include the JAR, frontend ZIP, source manifest and SHA-256 checksums in `target/release-v1.0.0/`. Use `-AllowDirty` only for local candidates; regenerate the published files from the clean final commit. The legacy registration form still targets `http://localhost:8080/api/estudantes`, so its documented local setup uses backend port 8080 and frontend localhost:3000/5173. Remote deployment of that form needs an API URL adjustment; the remaining API client uses the `/api` proxy.

The [cold-start design](docs/cold-start.md) explains the provisional profile, onboarding flow and transition to academic results.

A [estratégia de matching](docs/group-matching.md) descreve as regras de dimensão dos grupos, a pontuação baseada nos perfis de competências e o algoritmo de distribuição.

O [scan de segurança](docs/security-scan.md) explica como o Drogonsec corre no CI e como ler o relatório.


## CORS

A API aplica uma política CORS única em `/api/**`. Por omissão, permite as origens locais `http://localhost:3000` e `http://localhost:5173`, os métodos GET, POST e OPTIONS e os cabeçalhos Content-Type e Authorization. Os preflights não exigem credenciais; os POSTs de agrupamento continuam a exigir autenticação. As respostas 401 incluem os cabeçalhos CORS para que o frontend autorizado possa apresentar o erro.

Para outro ambiente, definir `CORS_ALLOWED_ORIGINS` no processo do backend com as origens de confiança separadas por vírgulas, incluindo esquema e porta quando aplicável, sem caminhos ou barra final. Por exemplo: `$env:CORS_ALLOWED_ORIGINS='https://studymatch.example'`. O valor substitui a lista local. Não usar `*`: a configuração recusa esse wildcard no arranque. O ficheiro `.env.example` mostra a variável, mas o Spring Boot continua a ler as variáveis do processo.

O proxy React mantém o encaminhamento de `/api` para `http://localhost:8080`. Pedidos da mesma origem e clientes sem cabeçalho Origin, como Postman, continuam disponíveis segundo as regras normais de autorização. CORS controla o acesso entre origens no navegador; não substitui autenticação.

## Git Workflow

All relevant development work must be associated with a GitHub Issue.

### Branch Naming Convention

Branches must be created from `main` and follow this convention:

- `feature/<issue-number>-short-description`
- `fix/<issue-number>-short-description`
- `docs/<issue-number>-short-description`
- `refactor/<issue-number>-short-description`
- `test/<issue-number>-short-description`

Examples:

- `feature/12-student-profile`
- `fix/18-api-validation`
- `docs/1-git-workflow`

Direct development on `main` should be avoided.

### Development Workflow

The team follows this development flow:

`Issue → Branch → Implementation → Pull Request → Review → Merge`

1. Create or select a GitHub Issue.
2. Assign the Issue to the team member responsible for the work.
3. Create a branch associated with the Issue.
4. Implement the required changes.
5. Commit and push the branch.
6. Open a Pull Request to `main`.
7. Link the Pull Request to the corresponding Issue.
8. Another team member reviews the Pull Request.
9. Resolve any requested changes or review comments.
10. Merge the Pull Request after approval.
11. Delete the branch after the merge.

### Pull Request Rules

- Every relevant Pull Request must be linked to a GitHub Issue.
- At least one other team member must review the Pull Request.
- Authors must not approve their own Pull Requests.
- Requested changes must be resolved before merging.
- Direct commits to `main` should be avoided.
- The branch should be deleted after a successful merge.
- At least one Pull Request during Sprint 1 must contain a meaningful review discussion.

### Commit Convention

Commits should be small and descriptive.

Recommended format:

`<type>: <short description>`

Examples:

- `feat: add health endpoint`
- `fix: correct student validation`
- `docs: document git workflow`
- `test: add backend health endpoint test`

### Issue Assignment

Before development begins:

- the Issue should have a clear objective;
- it should be assigned to the responsible team member;
- appropriate labels should be added;
- it should be associated with the current Sprint milestone when applicable.

### Branch Cleanup

After a Pull Request is merged:

- close the associated Issue when the work is complete;
- delete the merged branch;
- verify that `main` remains stable.

## Administração do agrupamento

Define estas variáveis de ambiente no processo que executa o backend:

- `GROUP_ADMIN_USERNAME` com o nome do administrador.
- `GROUP_ADMIN_PASSWORD_HASH` com o resultado de `PasswordHash.create` para a palavra-passe do administrador. Usa o valor completo, incluindo os separadores `$`. Guarda o hash na configuração privada do ambiente.

Se faltar uma das variáveis, a API devolve `401` ao tentar criar um contexto ou gerar grupos. As consultas continuam disponíveis. No ecrã **Grupos**, usa o formulário de credenciais antes de executar uma operação protegida. O navegador conserva as credenciais em memória até a página ser recarregada. Usa HTTPS fora do ambiente local, pois o HTTP Basic envia as credenciais em Base64.

Os novos registos de estudantes exigem uma palavra-passe e guardam o seu hash PBKDF2. As contas antigas mantêm o valor que já tinham na base de dados. Esta alteração não faz uma migração automática. Se a base contiver palavras-passe antigas em texto simples, planeia uma reposição antes de utilizar essas contas para autenticação. A credencial de administrador é configurada separadamente das contas de estudante.

Para verificar a autorização no Postman, repete a criação de um contexto e a geração de grupos com um pedido válido sem credenciais, com credenciais erradas e com credenciais corretas. Os dois primeiros casos devem devolver `401` e o terceiro deve concluir a operação. Na resposta ao registo de um estudante, verifica que nem a palavra-passe nem o hash aparecem.

### Gerar o hash do administrador

Depois de compilar com `.\mvnw.cmd compile`, abrir `jshell --class-path target/classes`:

```java
import pt.upt.studymatch.studymatchbackend.service.PasswordHash;
PasswordHash.create("<palavra-passe local escolhida>")
/exit
```

Copiar o resultado completo para `GROUP_ADMIN_PASSWORD_HASH`. Em PowerShell, usar aspas simples para preservar os separadores `$`. Não colocar a palavra-passe real em ficheiros partilhados ou no Git. Configurar as variáveis no mesmo terminal antes de arrancar o backend. O ficheiro `.env.example` contém apenas campos vazios para as credenciais.
