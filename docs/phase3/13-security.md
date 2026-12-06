# 13 — ZAP e teste manual (João)

## Âmbito e execução

ZAP 2.17.1 executado como daemon em `127.0.0.1:18090`, contra a fixture H2 em `127.0.0.1:18080`. Foi realizado um **scan passivo**, com pedidos explícitos a seis endpoints: estudantes, contextos, histórico do contexto, geração, CSV e geração inexistente. O script espera que a fila passiva esvazie e usa uma sessão nova em cada comparação. Não houve scan ativo nem alteração de dados MySQL existentes.

```powershell
# Terminal 1, na raiz
.\scripts\quality\start-fixture.ps1
# Terminal 2, na distribuição oficial ZAP
java -jar zap-2.17.1.jar -daemon -host 127.0.0.1 -port 18090 -dir <pasta-local-zap> -config api.disablekey=true -config autoupdate.checkOnStart=false -config callhome.enabled=false
# Terminal 3, na raiz
.\scripts\quality\security.ps1 -Label after
```

Usar uma pasta ZAP de teste, por exemplo o caminho absoluto de `.tools/zap-home`, e manter o daemon exclusivamente no loopback. A API sem chave é apenas para este daemon local descartável. No fim, encerrar os processos. O script requer PowerShell 7 (`-SkipHttpErrorCheck`).

## Alerta analisado e decisão

O alerta **10021 — X-Content-Type-Options Header Missing**, risco baixo/CWE-693, apareceu em cinco respostas antes da correção, incluindo a exportação CSV. A inspeção confirmou a ausência do cabeçalho; não foi classificado como falso positivo. Sem `nosniff`, clientes podem interpretar o conteúdo de forma diferente do tipo declarado. A correção adiciona `X-Content-Type-Options: nosniff` e `Cache-Control: no-store` antes dos filtros de autorização, evitando também cache de dados de estudantes e de credenciais recusadas.

O mesmo scan após a correção produziu **zero alertas** no âmbito definido. Isto verifica o alerta observado, não significa ausência de vulnerabilidades em toda a aplicação. O endpoint 404 pode gerar resultados diferentes consoante as regras/versão ZAP; a evidência guarda a versão usada.

Adicionalmente, a revisão manual encontrou a devolução de `Exception.getMessage()` no erro genérico de registo. Uma exceção de persistência podia devolver detalhes internos. A resposta é agora genérica; `StudentErrorDisclosureTest` provoca uma exceção com SQL e dados sensíveis e confirma que esses detalhes não chegam à resposta.

## Testes manuais HTTP

| Pedido/observação | Esperado | Observado antes/depois |
| --- | --- | --- |
| GET da geração pública | 200 | 200 |
| POST contexto sem credenciais | 401 | 401 |
| POST geração sem credenciais | 401 | 401 |
| POST contexto com parâmetro de matriz `;probe=1` | 401, sem bypass | 401 |
| GET estudantes com campo de ordenação SQL inválido | 400 | 400 |
| GET estudantes | Sem propriedade password nem hash PBKDF2 | Ausentes |

Estes pedidos reais foram enviados fora do MockMvc e guardados pelo script. O acesso autorizado continua coberto pela integração das fases anteriores. A fixture não configura administrador, permitindo verificar que as escritas falham fechadas. O teste unitário do novo filtro confirma também os cabeçalhos numa resposta 401.

Evidência: [alertas antes](evidence/security-before/zap-alerts.json), [relatório antes](evidence/security-before/zap-report.html), [testes antes](evidence/security-before/manual-tests.json), [alertas depois](evidence/security-after/zap-alerts.json), [relatório depois](evidence/security-after/zap-report.html) e [testes depois](evidence/security-after/manual-tests.json).

As respostas públicas da API continuam públicas conforme a fase 2. Este trabalho não introduz um novo modelo de permissões de leitura. O scan não cobre o frontend, autenticação positiva no ZAP, todas as rotas ou dependências. O workflow Drogonsec existente é preservado para SAST/SCA.

Referência do ZAP: [regra 10021](https://www.zaproxy.org/docs/alerts/10021/).
