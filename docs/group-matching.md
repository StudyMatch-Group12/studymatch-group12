# Estratégia de matching e regras de dimensão

O `GroupMatcher` forma grupos de estudantes a partir dos perfis de competências existentes. O resultado é determinístico: a mesma entrada produz sempre os mesmos grupos.

## Regras de dimensão

- Cada grupo tem 4 ou 5 estudantes.
- São necessários pelo menos 4 estudantes.
- Não se repete nem se omite nenhum estudante.
- Preferem-se grupos de 5. Por exemplo, 23 estudantes dão 5, 5, 5, 4 e 4.
- Se não for possível formar apenas grupos de 4 ou 5 (por exemplo com 6 ou 7 estudantes), o algoritmo explica o motivo com um erro em vez de produzir grupos inválidos.

## Pontuação

- A pontuação de cada estudante é a média dos níveis nas competências existentes.
- Cold start: se um estudante não tem nível numa competência, ou não tem perfil, essa competência conta como nível neutro (3).
- Os níveis provisórios do cold start são usados da mesma forma que os restantes.

## Distribuição

1. Os estudantes são ordenados da pontuação mais alta para a mais baixa, com desempate pelo identificador.
2. Cada estudante é colocado, por esta ordem, num dos grupos que ainda tem vaga.
3. Num grupo vazio entra sempre o primeiro estudante disponível.
4. Num grupo já iniciado, o estudante vai para o grupo onde mais complementa as competências (níveis acima do melhor nível já presente no grupo), penalizando os grupos que já estão mais fortes.
5. Em caso de empate de pontuação, escolhe-se o grupo de menor índice.

## Indicadores de explicação dos grupos

Cada grupo gerado traz 3 indicadores, para ajudar a perceber o resultado. São calculados pela classe `GroupExplanation`, com a mesma regra de cold start do algoritmo: quando um estudante não tem avaliação numa competência, conta o nível neutro (3).

### Fórmula

- **Média (`meanScore`)**: média das pontuações dos membros do grupo. A pontuação de um membro é a média dos seus níveis (escala de 1 a 5) em todas as competências existentes.
- **Diferença (`scoreSpread`)**: pontuação do melhor membro menos a pontuação do pior membro do grupo. Quanto mais perto de 0, mais equilibrado é o grupo.
- **Competências complementares (`complementaryCompetencyIds`)**: competências em que alguém do grupo tem nível 4 ou mais e a diferença entre o maior e o menor nível do grupo é pelo menos 2. Mostram onde os membros se completam uns aos outros.

### Pesos e desempates

- Não há pesos: todas as competências contam por igual.
- A lista de competências complementares vem ordenada pelo identificador da competência.
- Os grupos mantêm a numeração da geração.

### Quando são guardados

Os indicadores são guardados em cada atribuição, no momento da geração, e aparecem na resposta da API ao gerar, consultar e listar. Por isso não mudam quando os perfis dos estudantes forem atualizados depois.

### Limitações

- As competências consideradas são só as que algum estudante do contexto tem avaliadas. Se nenhum estudante tem avaliações, a média é 3 e a diferença é 0.
- Como o nível em falta conta como 3, uma competência em que só um estudante tem avaliação alta pode aparecer como complementar.
- Os limites da complementaridade (nível 4 e diferença de 2) são fixos e não se configuram.
