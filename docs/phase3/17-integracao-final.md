# 17 — Integração final e coleção Postman

## Execução verificada

Em 2026-12-06 foi executada a coleção [phase2.postman_collection.json](../../postman/phase2.postman_collection.json) com **Newman 6.2.1**, contra o código integrado `c8f1eae6417adcc27e72dcc39a05d30b33c0cfa2`. Resultado: **12 pedidos e 14 asserções, zero falhas**, numa iteração completa. O [resumo JSON](evidence/final-20261206/postman-summary.json) conserva o hash SHA-256 da coleção, versão do runner, datas, estados HTTP e resultados das asserções, sem cabeçalhos de autenticação ou palavras-passe.

A aplicação usou o perfil `quality`, H2 2.4.240 em memória, endereço `127.0.0.1:18097` e um administrador exclusivo da fixture descartável. Não foi usada nem alterada a base MySQL/MariaDB do utilizador. Os dados e credenciais da fixture são destruídos ao encerrar o processo. O [ambiente completo](evidence/final-20261206/verification.json) identifica a execução Java 25 com compilação release 21; o CI do mesmo commit executou os builds em Java 21.

## Cobertura dos cinco testes mínimos do enunciado

| Teste | Pedidos e asserções da coleção |
| --- | --- |
| Operação válida | Criar quatro estudantes; verificar HTTP 201 e ausência da propriedade password na primeira resposta. |
| Operação inválida | Criar um contexto com estudante repetido; verificar HTTP 400. |
| Persistência | Criar e consultar o contexto e a geração, verificando que os IDs devolvidos correspondem aos guardados nas variáveis. |
| Percurso completo | Registar participantes → testar acesso recusado → criar contexto → consultar → gerar grupos → consultar → exportar CSV; os IDs são transportados automaticamente. |
| Geração de grupos | Verificar HTTP 201, quatro membros no primeiro grupo, presença de meanScore e consulta posterior da geração. |

Adicionalmente, a coleção verifica 401 sem autorização, o cabeçalho/conteúdo e número de linhas do CSV e 404 numa geração inexistente. As verificações detalhadas de distribuição, duplicação, dimensões e desempates pertencem à suite JUnit.

A coleção cria quatro estudantes sem histórico académico e testa o agrupamento com o perfil neutro. O percurso com notas, pesos e transição de autoavaliação para dados académicos é validado separadamente no [relatório 16](16-dados-iniciais.md), com 25 verificações e a evidência MariaDB da #94.

## Reprodução numa fixture descartável

1. Na raiz do repositório, executar `.\mvnw.cmd test-compile`.
2. Gerar um hash com `PasswordHash.create("quality-final-test-password")` em `jshell --class-path target/classes`, como explicado no [README](../../README.md#gerar-o-hash-do-administrador). Esta palavra-passe é apenas um exemplo para a fixture local, não uma credencial de produção.
3. No terminal do backend, definir:

```powershell
$env:GROUP_ADMIN_USERNAME='quality-final'
$env:GROUP_ADMIN_PASSWORD_HASH='<hash completo gerado no passo anterior>'
.\mvnw.cmd spring-boot:test-run '-Dspring-boot.run.main-class=pt.upt.studymatch.studymatchbackend.quality.QualityApplication' '-Dspring-boot.run.profiles=quality' '-Dspring-boot.run.arguments=--server.port=18097'
```

4. Aguardar o arranque da aplicação. A fixture usa apenas loopback e H2; não requer MySQL. A porta 18097 deve estar livre.
5. Importar a coleção no Postman e configurar `baseUrl=http://127.0.0.1:18097`, `adminUser=quality-final` e `adminPassword=quality-final-test-password`. Executar todos os pedidos pela ordem definida no Collection Runner. O primeiro pedido gera um runKey novo e os restantes guardam/consomem os IDs automaticamente.
6. Em alternativa, com Newman 6.2.1 instalado, executar noutro terminal:

```powershell
newman run postman/phase2.postman_collection.json --env-var baseUrl=http://127.0.0.1:18097 --env-var adminUser=quality-final --env-var adminPassword=quality-final-test-password
```

7. Confirmar 12 pedidos, 14 asserções e zero falhas; conservar um resumo sem credenciais e encerrar a fixture com Ctrl+C. Não guardar relatórios completos que contenham os valores de Authorization ou variáveis secretas de outros ambientes.

## Limitações e estado de entrega

Esta execução histórica verifica HTTP → controller → serviço → repositório → H2 e a integração após #92–#94. Não é um teste de carga e não substitui os testes de segurança/CORS. Posteriormente, a #96 executou a mesma coleção contra o JAR candidato 1.0.0 com MySQL 8.4.13 (update 8.4.13.1): [12 pedidos e 14 asserções sem falhas](evidence/release-1.0.0/postman-mysql-summary.json). Também foi confirmada a [persistência após reinício](evidence/release-1.0.0/mysql-validation.json). Docker Compose e publicação da release não foram executados nesta preparação.
