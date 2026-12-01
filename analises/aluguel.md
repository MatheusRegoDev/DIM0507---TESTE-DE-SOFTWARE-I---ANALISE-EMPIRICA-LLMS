# Critérios de teste — aluguel

> Orientação: Acrescentem uma linha por classe, fronteira, regra ou obrigação de cobertura. Se um critério não se aplicar, substituam sua tabela por uma justificativa breve.

> Orientação: Registrem somente os critérios e seus resultados de análise. A LLM escolhe os valores de entrada para cada caso, determina o resultado esperado e escreve os testes JUnit.

### Análise caixa-preta do grupo

> Orientação: Usem a especificação como fonte. Considerem as faixas de diárias, quilometragem e atraso e as regras de fidelidade.

#### Classes de equivalência

> Orientação: Informem o parâmetro ou regra, deem um nome à classe e descrevam a faixa ou propriedade que inclui seus membros. Registrem classes válidas e inválidas quando previstas.

| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| Categoria do veículo | Válidas (`ECONOMICO`, `INTERMEDIARIO`, `SUV`) | Diárias de R$ 120, R$ 180 e R$ 280 |
| Categoria do veículo | Inválida nula | `null` → `NullPointerException` |
| Nível do cliente | Válidas (`COMUM`, `PRATA`, `OURO`) | `COMUM` 0%; `PRATA` 5% (`>= 7` diárias); `OURO` 10% (`>= 5` diárias) |
| Nível do cliente | Inválida nula | `null` → `NullPointerException` |
| Atraso anterior | Sem / com atraso anterior | `false` (permite fidelidade) / `true` (zera fidelidade) |
| Tipo de seguro | Válidas (`SEM_SEGURO`, `BASICO`, `COMPLETO`) | R$ 0, R$ 25 e R$ 45 por diária |
| Tipo de seguro | Inválida nula | `null` → `NullPointerException` |
| Número de diárias | Inválida (`<= 0`) | Inteiro `<= 0` → `IllegalArgumentException` |
| Número de diárias | Válidas — 4 faixas de duração | 1–2 (0%), 3–6 (5%), 7–14 (10%), `>= 15` (15%) |
| Quilometragem rodada | Inválida (`< 0`) | Inteiro `< 0` → `IllegalArgumentException` |
| Quilometragem rodada | Dentro da franquia | `0` a `100 × numeroDiarias` (custo R$ 0) |
| Excedente de km | Válidas — 3 faixas de tarifa única | 1–100 (R$ 0,80/km), 101–300 (R$ 1,00/km), `> 300` (R$ 1,50/km) |
| Horas de atraso | Inválida (`< 0`) | Inteiro `< 0` → `IllegalArgumentException` |
| Horas de atraso | Válidas — 3 faixas | 0–1 (R$ 0), 2–3 (20% diária bruta/h), `>= 4` (1 diária bruta) |
| Formato do total | Escala monetária | `BigDecimal` com escala 2 e `HALF_UP`; verificar valor e escala |

#### Valores-limite

> Orientação: Indiquem o valor onde muda a validade ou o comportamento e descrevam as classes que ele separa. Esclareçam a qual classe pertence o próprio limite.

| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Número de diárias | 0 / 1 | `0` inválido (`IAE`); `1` incluído em 0% |
| Desconto por duração | 2 / 3; 6 / 7; 14 / 15 | `2` em 0%; `3`–`6` em 5%; `7`–`14` em 10%; `>= 15` em 15% |
| Fidelidade `OURO` e `PRATA` | 4 / 5 (`OURO`); 6 / 7 (`PRATA`) | `4` sem `OURO`, `5` habilita; `6` sem `PRATA`, `7` habilita |
| Quilometragem rodada | -1 / 0 | `-1` inválido (`IAE`); `0` válido dentro da franquia |
| Franquia | `100 × diarias` / `+ 1` | Na franquia é isento; `+1` gera 1 km excedente (testar com 1 e `> 1` diária) |
| Tarifa de quilometragem | 100 / 101; 300 / 301 km | `100` em 0,80/km; `101`–`300` em 1,00/km; `>= 301` em 1,50/km |
| Horas de atraso | -1 / 0; 1 / 2; 3 / 4 | `-1` inválido (`IAE`); `0`–`1` isento; `2`–`3` em 20%/h; `>= 4` em 1 diária bruta |

#### Tabela de decisão

> Orientação: Uma linha descreve uma combinação geral de condições e a ação que a especificação prevê. Usem estados ou categorias, como condição satisfeita, condição insatisfeita ou indiferente, quando couber.

| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| ALUG-01 | Categoria, nível ou seguro nulo (demais argumentos indiferentes) | Lançar `NullPointerException` |
| ALUG-02 | Referências presentes e diárias `<= 0`, km `< 0` ou atraso `< 0` | Lançar `IllegalArgumentException` |
| ALUG-03 | `PRATA`, `>= 7` diárias e sem atraso anterior | Aplicar 5% de fidelidade sobre diárias após desconto por duração |
| ALUG-04 | `OURO`, `>= 5` diárias e sem atraso anterior | Aplicar 10% de fidelidade sobre diárias após desconto por duração |
| ALUG-05 | `COMUM`, `PRATA` com `< 7`, `OURO` com `< 5` ou com atraso anterior | Não aplicar desconto de fidelidade (0%) |
| ALUG-06 | Duração e fidelidade simultâneos | Aplicar descontos compostos (fidelidade sobre subtotal descontado) |
| ALUG-07 | Excedente positivo de km | Cobrar todo o excedente pela tarifa única da faixa |
| ALUG-08 | Seguro e atraso com descontos ativos | Somar seguro (`taxa × diárias`) e atraso (sobre diária bruta) sem descontos, com escala 2 |

### Análise caixa-branca do grupo

> Orientação: Usem o código de produção. Na primeira coluna, indiquem o método e o trecho ou a decisão. Na segunda, descrevam em linguagem natural como a decisão, condição ou caminho funciona. Na terceira, indiquem quais resultados de decisão, ramos ou caminhos a suíte deve exercitar. Se houver curto-circuito, indiquem quando uma condição posterior chega a ser avaliada.

| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| `calcularCustoLocacao`, validação de referências | Três condições ligadas por "ou" (`categoria`, `nivelCliente`, `seguro`); curto-circuito avalia cada condição só se as anteriores forem falsas. | Exercitar cada referência nula isoladamente (inclusive com numéricos inválidos) e todas presentes. |
| `calcularCustoLocacao`, validações numéricas | Três `if` sequenciais: `numeroDiarias <= 0`, `quilometrosRodados < 0` e `horasAtraso < 0`. | Exercitar verdadeiro e falso de cada um nos limites `0` e `-1`. |
| `calcularCustoLocacao`, diária e seguro | Duas cadeias `if / else if / else` (3 ramos cada); seguro multiplica por `numeroDiarias`. | Exercitar os 3 enums de `categoria` e de `seguro` com `numeroDiarias > 1`. |
| `calcularCustoLocacao`, desconto por duração | Cadeia `<= 2`, `<= 6`, `<= 14` e `else`. | Exercitar os 4 ramos nos limites exatos: `2`, `3`, `6`, `7`, `14` e `15`. |
| `calcularCustoLocacao`, fidelidade `PRATA` | Curto-circuito "e": `PRATA`, `numeroDiarias >= 7`, `!possuiAtrasoAnterior`. | Partir do caso elegível (`7` diárias) e inverter uma condição por vez (outro nível, `6` diárias, atraso anterior `true`). |
| `calcularCustoLocacao`, fidelidade `OURO` | `else if` alcançado quando `PRATA` falha; curto-circuito "e": `OURO`, `numeroDiarias >= 5`, `!possuiAtrasoAnterior`. | Partir do caso elegível (`5` diárias) e inverter uma condição por vez (`COMUM`, `4` diárias, atraso anterior `true`; incluir `PRATA` com `5`–`6` diárias). |
| `calcularCustoLocacao`, franquia e tarifa km | `100L * numeroDiarias` em `long`; `quilometrosExcedentes <= 0`; cadeia interna `<= 100`, `<= 300`, `else`. | Exercitar abaixo, exatamente na franquia (`0`), `1`, `100`, `101`, `300`, `301` km excedentes com `> 1` diária e cenário sem overflow. |
| `calcularCustoLocacao`, atraso e total | Cadeia `<= 1`, `<= 3`, `else` sobre `valorDiaria` bruto; soma final com `setScale(2, HALF_UP)`. | Exercitar `0`, `1`, `2`, `3`, `4` e `> 4` horas com descontos ativos, confirmando valor e escala 2. |
