# Critérios de teste — academico

> Orientação: As linhas preenchidas usam um pedido fictício e servem para testar a montagem dos prompts. Substituam todas essas linhas pela análise da funcionalidade deste arquivo antes de preparar o plano oficial. Acrescentem uma linha por classe, fronteira, regra ou obrigação de cobertura. Se um critério não se aplicar, substituam sua tabela por uma justificativa breve.

> Orientação: Registrem somente os critérios e seus resultados de análise. A LLM escolhe os valores de entrada para cada caso, determina o resultado esperado e escreve os testes JUnit.

### Análise caixa-preta do grupo

> Orientação: Usem a especificação como fonte. Considerem notas, frequência, arredondamento e as regras de classificação da situação acadêmica.

#### Classes de equivalência

> Orientação: Informem o parâmetro ou regra, deem um nome à classe e descrevam a faixa ou propriedade que inclui seus membros. Registrem classes válidas e inválidas quando previstas.

| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| Nota 1, nota 2 ou nota 3 | Nota válida | 0 a 10 |
| Nota 1, nota 2 ou nota 3 | Nota fora do domínio | Nota < 0 ou Nota > 10 |
| Nota 1, nota 2 ou nota 3 | Nota nula | Null |
| Frequência | Frequência válida insuficiente | 0 a 74% |
| Frequência | Frequência válida suficiente | 75% a 100% |
| Frequência | Frequência fora do domínio | Frequência < 0 ou Frequência > 100% |
| Frequência | Frequência nula | null |
| Média | Média < 3 | REMF ou REP|
| Média | Média >= 3 a < 5| REPF ou REC |
| Média | Média >= 5 a < 7 e Notas 1, 2 e 3 >= 3| APRN |
| Média | Média >= 5 a < 7 e Nota 1 ou 2 ou 3 < 3| REC |
| Média | Média >= 7 | APR |
| Frequência e Média | Média baixa com frequência insuficiente | REMF: Média < 3 e Frequênca < 75% |
| Frequência e Média | Média suficiente com frequência insuficiente | REPF: Média >= 3 e Frequênca < 75% |
| Frequência e Média | Média baixa com frequência suficiente | REP: Média < 3 e Frequênca >= 75% |
| Frequência e Média | Média suficiente e frequência suficiente | APRN: Média > 3 e Frequênca >= 75% |

#### Valores-limite

> Orientação: Indiquem o valor onde muda a validade ou o comportamento e descrevam as classes que ele separa. Esclareçam a qual classe pertence o próprio limite.

| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Nota no limite inferior do domínio | 0,0 | Nota < 0,0 é inválida e Nota = 0 a 10 é válida  |
| Nota no limite supeior do domínio | 10,0 | Nota de 0 a 10 é válida e Nota > 10 é inválida  |
| Frequência no limite inferior do domínio | 0% | Frequência < 0% é inválida e Frequência de 0% a 100% é válida  |
| Frequência no limite superior do domínio | 100% | Frequência > 100% é inválida e Frequência de 0% a 100% é válida  |
| Frequência na situação acadêmica | 75% | Frequência de 0% a 74% é insuficiente e Frequência de 75% a 100% é suficiente  |
| Média em 3,0 | 3,0 | Média < 3 é separada da média >= 3. O limite 3,0 pertence à classe >= 3  |
| Classificação de APRN | 5,0 | O limite 5,0 pertence APRN, dependendo da condição das notas  |
| Classificação de APR | 7,0 | O limite 7,0 pertence à classe APR |

#### Tabela de decisão

> Orientação: Uma linha descreve uma combinação geral de condições e a ação que a especificação prevê. Usem estados ou categorias, como condição satisfeita, condição insatisfeita ou indiferente, quando couber.

 Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| R1 | Entrada válida; frequência < 75%; Média < 3,0 | REMF |
| R2 | Entrada válida; frequência < 75%; Média >= 3,0 | REPF |
| R3 | Entrada válida; frequência >= 75%; Média < 3,0 | REP |
| R4 | Entrada válida; frequência >= 75%; Média >= 7,0 | APR |
| R5 | Entrada válida; frequência >= 75%; Média >= 5,0 e Média <= 7,0, todas as notas são pelo menos 3,0 | APRN |
| R6 | Entrada válida; frequência >= 75%; Média >= 5,0 e Média <= 7,0, alguma nota não é pelo menos 3,0 | REC |
| R7 | Entrada válida; frequência >= 75%; Média <= 3,0 | REC |

### Análise caixa-branca do grupo

> Orientação: Usem o código de produção. Na primeira coluna, indiquem o método e o trecho ou a decisão. Na segunda, descrevam em linguagem natural como a decisão, condição ou caminho funciona. Na terceira, indiquem quais resultados de decisão, ramos ou caminhos a suíte deve exercitar. Se houver curto-circuito, indiquem quando uma condição posterior chega a ser avaliada.

| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| `consolidarParcialmente`, validação de frequência nula | `NullPointerException` é lançado quando nulo e caso contrário continua | Cobrir excessão |
| Validação de frequência: frequência < 0 ou frequência > 100 | A segunda condição só é avaliada se a primeira for falsa | Cobrir resultado verdadeiro/falso da decisão, ambos resultados de cada condição quando avaliável e curto-circuito |
| `arredondarNota` para cada nota | Cada resultado é arredondado antes de calcular a média | Cobrir caminho válido de cada parâmetro e sua validação individual |
| `arredondarNota` | `NullPointerException` é lançado quando nulo e caso contrário continua | Cobrir os caminhos para cada posição de nota |
| Cálculo da média | Soma as três notas já arredondadas e arredonda a média | Cobrir o caminho sequencial e valores da média em torno de 3,0, 5,0 e 7,0 |
| `if (media < 3)` | Se verdadeiro, retorna situação definida por frequência; se falso, continua | Cobrir ambos os ramos |
| `if (frequencia < 75)` após média >= 3 | Verdadeiro retorna REPF; falso continua | Cobrir ambos os ramos no contexto alcançável |
| `if (media >= 7)` | Verdadeiro retorna APR; falso segue | Cobrir ambos os ramos após frequência >= 75% e média >= 3 |
| `media >= 5 && menorNota >= 3` | APRN; a condição da menor nota só é avaliada se a média for >= 5 | Cobrir decisão verdadeiro/falso, resultados de cada condição quando avaliável e curto-circuito |