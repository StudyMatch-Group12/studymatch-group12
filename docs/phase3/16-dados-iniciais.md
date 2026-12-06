# 16 — Dados iniciais de UCs e pesos (Tiago)

## Problema

Uma instalação nova criava as tabelas e as três competências, mas `course_units` e `competencia_pesos` ficavam vazias. `GET /api/course-units` devolvia `[]`, o formulário de histórico académico não tinha UCs para escolher e o cálculo do perfil não tinha pesos para ponderar as notas.

## Solução

`CompetenciaCatalogoConfig` tem agora um segundo `CommandLineRunner`, `inicializarUnidadesCurriculares`, que corre em cada arranque:

- Para cada UC da lista inicial, se o código **já existe**, não faz nada: não altera a UC nem os seus pesos.
- Se não existe, grava a UC e os seus pesos **numa só transação**. Uma falha a meio não deixa uma UC sem pesos.
- Os pesos apontam para as competências pelo nome (os IDs são gerados pela base de dados). As competências são garantidas antes, porque a ordem entre os dois runners do Spring não é garantida.
- Não há script SQL à parte: o mesmo arranque serve H2 e MySQL.

O peso só é comparável entre UCs da **mesma competência**: o perfil é a média ponderada das notas dessa competência, por isso os pesos de uma UC não têm de somar 100 (cada um fica entre 0 e 100).

## Dados carregados

11 UCs e 19 pesos. Os códigos, os ECTS e os pesos são os definidos neste projeto.

| Código | UC | Ano / sem. | ECTS | Pesos |
| --- | --- | --- | --- | --- |
| EI-FP | Fundamentos de Programação | 1 / 1 | 6 | Programação 90 |
| EI-MD | Matemática Discreta | 1 / 1 | 6 | Programação 30 |
| EI-POO | Programação Orientada a Objetos | 1 / 2 | 6 | Programação 90, Trabalho em equipa 30 |
| EI-AED | Algoritmos e Estruturas de Dados | 2 / 1 | 6 | Programação 100 |
| EI-BD | Bases de Dados | 2 / 1 | 6 | Programação 60 |
| EI-RC | Redes de Computadores | 2 / 2 | 6 | Programação 40, Trabalho em equipa 30 |
| EI-ES | Engenharia de Software | 2 / 2 | 6 | Programação 60, Trabalho em equipa 80, Comunicação 50 |
| EI-IPM | Interação Pessoa-Máquina | 3 / 1 | 6 | Comunicação 70, Trabalho em equipa 40 |
| EI-QS | Qualidade de Software | 3 / 1 | 6 | Programação 50, Trabalho em equipa 40 |
| EI-IA | Inteligência Artificial | 3 / 2 | 6 | Programação 70 |
| EI-PEI | Projeto de Engenharia Informática | 3 / 2 | 12 | Programação 70, Comunicação 80, Trabalho em equipa 100 |

## Como preparar uma base MySQL limpa

1. Criar uma base de dados vazia, por exemplo `CREATE DATABASE studymatch_limpo CHARACTER SET utf8mb4;`.
2. Definir `DB_URL` (`jdbc:mysql://<servidor>:<porta>/studymatch_limpo?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true`), `DB_USERNAME` e `DB_PASSWORD`. Para gerar grupos, definir também `GROUP_ADMIN_USERNAME` e `GROUP_ADMIN_PASSWORD_HASH` (ver `docs/phase2.md`).
3. Arrancar o backend com `./mvnw spring-boot:run`. O Hibernate cria as tabelas e o arranque carrega competências, UCs e pesos.
4. Confirmar com `GET /api/course-units` (11 UCs) ou com `SELECT COUNT(*) FROM course_units;`.

Arrancar outra vez sobre a mesma base não duplica nada. Uma UC que alguém tenha alterado, ou a que tenha retirado pesos, **não é reposta**: para a recuperar é preciso apagá-la.

## Verificação

- Teste `UnidadesCurricularesIniciaisTest` (H2): 11 UCs, todas com pesos; voltar a carregar não muda o total; uma UC alterada à mão e sem pesos fica como estava.
- Instalação limpa em MariaDB 10.4.32: 3 competências, 11 UCs e 19 pesos ao primeiro arranque e **as mesmas** contagens ao segundo ([unidades e pesos](evidence/dados-iniciais/unidades-e-pesos.txt)). Esta execução não é uma validação MySQL 8.4.
- Percurso completo com `scripts/quality/validar-dados-iniciais.mjs` ([resultado](evidence/dados-iniciais/validacao-percurso.txt)), 25 verificações. O script lê a palavra-passe do administrador da variável `GROUP_ADMIN_PASSWORD` (a que corresponde ao hash em `GROUP_ADMIN_PASSWORD_HASH`) e o utilizador de `GROUP_ADMIN_USERNAME`, por omissão `docente`. Nada fica escrito no ficheiro:
  - as UCs aparecem em `GET /api/course-units`;
  - uma nota produz o nível esperado: 18 em EI-FP e 16 em EI-AED dão média ponderada 16,95 e nível 4 em Programação; 12 em EI-POO dá nível 2 em Programação e em Trabalho em equipa; 15 em EI-ES dá nível 3 nas três competências;
  - transição da autoavaliação: nível 5 em Programação com origem `AUTOAVALIACAO`; depois de uma nota 10 em EI-FP passa a nível 4 com origem `MISTO`;
  - criar o contexto sem credenciais devolve 401, com credenciais 201, e gerar grupos devolve 1 grupo de 4 estudantes com indicadores.

## Ambiente e limitações

A evidência em MySQL foi recolhida numa instalação **MariaDB 10.4.32** (a que vem com o XAMPP), numa instância descartável em `127.0.0.1:3307` e numa base nova (`studymatch_limpo`), eliminada no fim. Não foi usado MySQL 8: o comportamento do `unique` e do `AUTO_INCREMENT` é o mesmo, mas esta execução não o prova.

Os alunos da validação são sintéticos. Mudanças futuras ao catálogo (um novo peso numa UC já existente) não são aplicadas automaticamente: só se carregam UCs novas.

## Verificação posterior na #96

A preparação da candidata 1.0.0 validou também uma base nova em MySQL Community Server 8.4.13 (update 8.4.13.1), com o JAR empacotado. Passaram as 25 verificações académicas, a coleção Postman e o reinício do backend sem alteração da geração/CSV nem duplicação de UCs/pesos. Consultar a [evidência MySQL](evidence/release-1.0.0/mysql-validation.json) e o [relatório de release](15-release.md). A evidência MariaDB acima é preservada; a nova execução não usou Docker Compose.
