# Fase 2: integração

## Indicadores de matching

O algoritmo continua a ordenar estudantes por média de competências, com nível neutro 3 quando falta um nível. Em cada vaga, escolhe o grupo que maximiza `10 × ganho complementar − soma das médias atuais do grupo`; grupos vazios recebem primeiro os estudantes de maior média. Desempates entre estudantes usam ID crescente; entre grupos usam índice crescente. Os tamanhos continuam a ser 4 ou 5, com preferência pelo maior número de grupos de 5.

Cada grupo guarda, no momento da geração, a média das médias individuais (`meanScore`), a diferença entre maior e menor média (`scoreSpread`) e os IDs de competências complementares (`complementaryCompetencyIds`). Uma competência é complementar se algum membro tem nível pelo menos 4 e a diferença entre maior e menor nível é pelo menos 2. Estes indicadores são descritivos: não são a pontuação exata de seleção, que depende da ordem e do estado parcial dos grupos. A explicação não reflete alterações futuras aos perfis. Níveis em falta contam como 3. Gerações anteriores a esta versão não têm indicadores guardados: a API devolve `null` para as pontuações e a interface indica que estão indisponíveis, sem inventar valores históricos.

## Proteção

Definir `GROUP_ADMIN_USERNAME` e `GROUP_ADMIN_PASSWORD_HASH` antes de iniciar o backend. O hash é PBKDF2-HMAC-SHA256 com salt aleatório e 210000 iterações. Para criar o hash pode executar `PasswordHash.create("segredo")` numa consola Java com o projeto no classpath. Sem estas variáveis, a criação de contextos e a geração de grupos falham com 401. O frontend mantém as credenciais só em memória e envia Basic apenas nessas operações. Usar HTTPS fora do ambiente local. As novas contas de estudantes exigem palavra-passe e são guardadas com hash; contas existentes com texto simples precisam de migração antes de uma futura autenticação de estudantes.

## CSV e Postman

`GET /api/group-generations/{id}/csv` exporta UTF-8 com BOM, cabeçalho `atividade,grupo,numero_estudante,nome`, e uma linha por estudante. Campos são citados e fórmulas de folha de cálculo são neutralizadas. Uma geração inexistente devolve 404.

Importar `postman/phase2.postman_collection.json`, configurar `baseUrl`, `adminUser` e `adminPassword` e iniciar o backend com as mesmas credenciais. Executar a coleção pela ordem indicada numa base de dados limpa. A coleção cria quatro estudantes, transporta os IDs, testa autorização e pedido inválido, cria e consulta o contexto, gera e consulta os grupos e verifica o CSV. Cada execução da coleção cria um `runKey` novo no primeiro pedido, permitindo repetir o fluxo sem colisões de números ou endereços de estudante.

A coleção foi novamente executada após a integração de #92–#94, sobre `c8f1eae`, com Newman 6.2.1 e uma fixture H2 descartável: 12 pedidos e 14 asserções, sem falhas. As [instruções de reprodução e a evidência final](phase3/17-integracao-final.md) estão acessíveis a partir do índice da fase 3. O percurso académico com notas e cold start tem evidência separada no [relatório de dados iniciais](phase3/16-dados-iniciais.md).
