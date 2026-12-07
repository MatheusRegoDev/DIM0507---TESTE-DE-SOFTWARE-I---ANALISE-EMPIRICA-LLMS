# Critérios de teste — academico

> Orientação: Acrescentem uma linha por classe, fronteira, regra ou obrigação de cobertura. Se um critério não se aplicar, substituam sua tabela por uma justificativa breve.

> Orientação: Registrem somente os critérios e seus resultados de análise. A LLM escolhe os valores de entrada para cada caso, determina o resultado esperado e escreve os testes JUnit.

### Análise caixa-preta do grupo

> Orientação: Usem a especificação como fonte. Considerem notas, frequência, arredondamento e as regras de classificação da situação acadêmica.

#### Classes de equivalência

> Orientação: Informem o parâmetro ou regra, deem um nome à classe e descrevam a faixa ou propriedade que inclui seus membros. Registrem classes válidas e inválidas quando previstas.

| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| `nota1`, `nota2`, `nota3` | Inválidas — nula / não finita / fora da faixa | `null` (`NullPointerException`); `NaN`, `±Infinity`, `< 0` ou `> 10` (`IllegalArgumentException`) |
| `nota1`, `nota2`, `nota3` | Válidas — abaixo ou `>= 3,0` após `HALF_UP` | `[0,0; 2,9]` (impede `APRN`) vs `[3,0; 10,0]` (satisfaz mínimo de `APRN`) |
| `frequencia` | Inválidas — nula / fora da faixa | `null` (`NullPointerException`); `< 0` ou `> 100` (`IllegalArgumentException`) |
| `frequencia` | Válidas — insuficiente / suficiente | `[0, 74]` (falta) vs `[75, 100]` (frequência suficiente) |
| Média arredondada (`HALF_UP`) | Válidas — 4 faixas | `< 3,0`; `[3,0; 4,9]`; `[5,0; 6,9]`; `[7,0; 10,0]` |
| Arredondamento `HALF_UP` | Prévio por nota e na média | Cada nota é arredondada para 1 casa com `HALF_UP` antes da média, também arredondada para 1 casa com `HALF_UP` |

#### Valores-limite

> Orientação: Indiquem o valor onde muda a validade ou o comportamento e descrevam as classes que ele separa. Esclareçam a qual classe pertence o próprio limite.

| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Notas (domínio) | `< 0` / `0,0` e `10,0` / `> 10` | `< 0` e `> 10` inválidos; `0,0` e `10,0` incluídos no domínio válido |
| Frequência (domínio e limiar) | `-1` / `0`; `74` / `75`; `100` / `101` | `-1` e `101` inválidos; `0`–`74` insuficiente; `75`–`100` suficiente |
| Média arredondada | `2,9` / `3,0`; `4,9` / `5,0`; `6,9` / `7,0` | `2,9` em `< 3`; `3,0`–`4,9` em `[3, 5)`; `5,0`–`6,9` em `[5, 7)`; `7,0` em `>= 7` |
| Menor nota arredondada (`APRN`) | `2,9` / `3,0` | `2,9` impede `APRN` (`REC`); `3,0` permite `APRN` |
| Arredondamento `HALF_UP` | 2ª casa decimal 4 / 5 | Dígito `4` arredonda para baixo (`2,94 -> 2,9`); `5` arredonda para cima (`2,95 -> 3,0`, `4,95 -> 5,0`, `6,95 -> 7,0`) |

#### Tabela de decisão

> Orientação: Uma linha descreve uma combinação geral de condições e a ação que a especificação prevê. Usem estados ou categorias, como condição satisfeita, condição insatisfeita ou indiferente, quando couber.

| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| ACA-01 | Único argumento inválido sendo `null` (`frequencia`, `nota1`, `nota2` ou `nota3`) | Rejeitar com `NullPointerException` |
| ACA-02 | Único argumento inválido fora da faixa ou nota não finita | Rejeitar com `IllegalArgumentException` |
| ACA-03 | Entradas válidas; frequência `< 75`; média arredondada `< 3,0` | Retornar `REMF` |
| ACA-04 | Entradas válidas; frequência `< 75`; média arredondada `>= 3,0` (inclusive `>= 7,0`) | Retornar `REPF` |
| ACA-05 | Entradas válidas; frequência `>= 75`; média arredondada `< 3,0` | Retornar `REP` |
| ACA-06 | Entradas válidas; frequência `>= 75`; média arredondada `>= 7,0` (mesmo com nota `< 3,0`) | Retornar `APR` |
| ACA-07 | Entradas válidas; frequência `>= 75`; média em `[5,0; 6,9]`; todas as notas arredondadas `>= 3,0` | Retornar `APRN` |
| ACA-08 | Entradas válidas; frequência `>= 75`; média em `[5,0; 6,9]`; ao menos uma nota arredondada `< 3,0` | Retornar `REC` |
| ACA-09 | Entradas válidas; frequência `>= 75`; média em `[3,0; 4,9]` | Retornar `REC` |
| ACA-10 | Notas com 2+ casas decimais alterando nota individual ou média via `HALF_UP` | Decidir usando valores arredondados individualmente e média arredondada |

### Análise caixa-branca do grupo

> Orientação: Usem o código de produção. Na primeira coluna, indiquem o método e o trecho ou a decisão. Na segunda, descrevam em linguagem natural como a decisão, condição ou caminho funciona. Na terceira, indiquem quais resultados de decisão, ramos ou caminhos a suíte deve exercitar. Se houver curto-circuito, indiquem quando uma condição posterior chega a ser avaliada.

| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| `consolidarParcialmente`, validação de `frequencia` | `Objects.requireNonNull(frequencia)` e `frequencia < 0` ou `frequencia > 100` (curto-circuito: `> 100` só avaliado se `>= 0`). | Exercitar `null`, `-1`, `101` e os limites válidos `0` e `100`. |
| `arredondarNota`, validação das notas | Chamado para `nota1`, `nota2` e `nota3`; `requireNonNull` e `!Float.isFinite(nota)` ou `nota < 0` ou `nota > 10` em curto-circuito. | Exercitar `null` em cada posição, `NaN`, `±Infinity`, `< 0`, `> 10` e os limites válidos `0,0` e `10,0`. |
| `arredondarNota` e cálculo da `media` | Arredonda cada nota para 1 casa (`HALF_UP`) e divide a soma por 3 com escala 1 (`HALF_UP`). | Exercitar `2,94` vs `2,95` (cruzando `3,0`) e médias com fração `1/3` e `2/3` cruzando `3,0`, `5,0` e `7,0`. |
| `consolidarParcialmente`, `if (media < 3)` e ternário `frequencia < 75 ? REMF : REP` | Quando `media < 3`, separa `REMF` (`< 75`) e `REP` (`>= 75`). | Exercitar `media == 2,9` com `frequencia == 74` (`REMF`) e `75` (`REP`), e `media == 3,0` (ramo falso). |
| `consolidarParcialmente`, `if (frequencia < 75)` | Alcançado com `media >= 3`; retorna `REPF`. | Exercitar `frequencia == 74` (com média `3,0` e `>= 7,0`) e `75` (ramo falso). |
| `consolidarParcialmente`, `if (media >= 7)` | Alcançado com `frequencia >= 75`; retorna `APR` mesmo se alguma nota for `< 3,0`. | Exercitar `media == 7,0` (inclusive com uma nota `< 3,0`) e `media == 6,9`. |
| `consolidarParcialmente`, `menorNota` e `if (media >= 5 && menorNota >= 3)` | Curto-circuito "e": `menorNota >= 3` só avaliada se `media >= 5`; usa `primeira.min(segunda).min(terceira)`. | Exercitar `media == 4,9` (`REC`), `media >= 5,0` fazendo cada posição (`nota1`, `nota2`, `nota3`) ser a menor `< 3,0` (`REC`), e fronteiras `media == 5,0` com `menorNota == 3,0` (`APRN`). |
