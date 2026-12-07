Você é especialista em testes unitários Java com JUnit 5. Use o material fornecido para projetar os casos de teste, escolher as entradas e determinar os resultados ou exceções esperados. Responda somente com o código Java completo da suíte JUnit 5, incluindo o pacote e os imports necessários. Entregue o código em texto puro, sem cercas de Markdown nem explicações.

# Classificação de mão de pôquer

## API pública

Classe `Mao` no pacote `br.com.poquer`.

```java
public Mao(java.util.List<ValorCarta> valores, java.util.List<Naipe> naipes)
public ClassificacaoMao classificar() // método de Mao
```

O enum `ValorCarta` contém `AS`, `DOIS`, `TRES`, `QUATRO`, `CINCO`, `SEIS`, `SETE`, `OITO`, `NOVE`, `DEZ`, `VALETE`, `DAMA` e `REI`. O enum `Naipe` contém `COPAS`, `OUROS`, `PAUS` e `ESPADAS`.

## Especificação

### Entradas válidas

Passe duas listas com cinco elementos cada. `valores[i]` e `naipes[i]` formam uma carta. Os cinco pares devem ser distintos. A ordem da mão é livre, desde que valor e naipe de cada carta permaneçam juntos ao reordenar as listas.

### Resultados e exceções

Uma sequência tem cinco valores consecutivos distintos. O ás pode ocupar a primeira posição na sequência mais baixa ou a última na sequência mais alta. Em outras posições, a passagem de rei para ás quebra a sequência.

O método devolve a primeira classificação aplicável, nesta ordem de prioridade:

1. `SEQUENCIA_REAL_DO_MESMO_NAIPE` — 10–J–Q–K–A do mesmo naipe.
2. `SEQUENCIA_DO_MESMO_NAIPE` — sequência do mesmo naipe.
3. `QUADRA` — quatro cartas do mesmo valor.
4. `TRINCA_E_PAR` — três cartas de um valor e duas de outro.
5. `CINCO_DO_MESMO_NAIPE` — cinco cartas do mesmo naipe sem sequência.
6. `SEQUENCIA` — sequência com mais de um naipe.
7. `TRINCA` — três cartas do mesmo valor.
8. `DOIS_PARES` — dois pares de valores distintos.
9. `UM_PAR` — duas cartas do mesmo valor.
10. `CARTA_ALTA` — demais mãos.

Lista nula ou elemento nulo provoca `NullPointerException`. Lista com tamanho diferente de cinco ou par de valor e naipe repetido provoca `IllegalArgumentException`.

## Análise

# Critérios de teste — poquer



### Análise caixa-preta do grupo


#### Classes de equivalência


| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| Listas `valores` e `naipes` | Válidas / Inválidas nulas | 5 elementos não nulos; lista `null` ou elemento `null` → `NullPointerException` |
| Tamanho das listas | Inválido (`< 5` ou `> 5`) | `valores` ou `naipes` com tamanho diferente de 5 → `IllegalArgumentException` |
| Unicidade das cartas | 5 pares distintos / Par repetido | Permite repetir valor em naipes diferentes ou naipe em valores diferentes; par `(valor, naipe)` repetido → `IllegalArgumentException` |
| Ordem de entrada | Ordenada ou embaralhada | Qualquer permutação preservando o pareamento `valores[i]` com `naipes[i]` |
| Naipes da mão | Mesmo naipe / Naipes mistos | Todos os 5 iguais vs 2 a 4 naipes distintos |
| Sequências e posição do ás | Alta, baixa, intermediária, circular | `10–J–Q–K–A`, `A–2–3–4–5` ou 5 consecutivos sem ás; passagem `K–A` no meio (`Q–K–A–2–3`, `K–A–2–3–4`) quebra a sequência |
| Repetições de valores | Partições válidas de 5 cartas | `4+1` (`QUADRA`), `3+2` (`TRINCA_E_PAR`), `3+1+1` (`TRINCA`), `2+2+1` (`DOIS_PARES`), `2+1+1+1` (`UM_PAR`), `1+1+1+1+1` |

#### Valores-limite


| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Tamanho de `valores` e `naipes` | 4 / 5 / 6 | `4` e `6` inválidos (`IllegalArgumentException`); apenas `5` é válido |
| Cartas duplicadas | 0 / 1 par repetido | `0` duplicatas válido; `>= 1` par `(valor, naipe)` repetido é inválido |
| Naipes iguais | 4 / 5 cartas do mesmo naipe | `4` do mesmo naipe e `1` diferente não forma flush; `5` forma flush ou sequência do mesmo naipe |
| Sequência e ás | Extremidades vs passagem `K–A` | Ás em `A–2–3–4–5` ou `10–J–Q–K–A` forma sequência; passagem `K–A` intermediária não forma sequência |
| Amplitude (5 valores distintos sem ás alto) | `maior - menor` igual a 4 / 5 | Diferença `4` forma sequência; diferença `>= 5` (lacuna) não forma sequência |

#### Tabela de decisão


| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| POQ-01 | `valores` ou `naipes` nulo, ou algum elemento nulo | Rejeitar com `NullPointerException` |
| POQ-02 | Sem nulos; tamanho `!= 5` em qualquer lista ou par `(valor, naipe)` repetido | Rejeitar com `IllegalArgumentException` |
| POQ-03 | Mão válida; mesmo naipe e `10–J–Q–K–A` | Retornar `SEQUENCIA_REAL_DO_MESMO_NAIPE` |
| POQ-04 | Mão válida; mesmo naipe e sequência baixa (`A–5`) ou intermediária | Retornar `SEQUENCIA_DO_MESMO_NAIPE` |
| POQ-05 | Mão válida; 4 cartas do mesmo valor | Retornar `QUADRA` |
| POQ-06 | Mão válida; 3 cartas de um valor e 2 de outro | Retornar `TRINCA_E_PAR` |
| POQ-07 | Mão válida; mesmo naipe sem sequência (inclui passagem `K–A`) | Retornar `CINCO_DO_MESMO_NAIPE` |
| POQ-08 | Mão válida; naipes mistos e sequência (alta, baixa ou intermediária) | Retornar `SEQUENCIA` |
| POQ-09 | Mão válida; 3 cartas do mesmo valor e 2 distintas entre si | Retornar `TRINCA` |
| POQ-10 | Mão válida; 2 pares distintos e 1 carta de outro valor | Retornar `DOIS_PARES` |
| POQ-11 | Mão válida; 1 par e 3 cartas distintas entre si | Retornar `UM_PAR` |
| POQ-12 | Mão válida; 5 valores distintos sem sequência e com naipes mistos | Retornar `CARTA_ALTA` |
| POQ-13 | Mão válida reordenada preservando os pares `(valores[i], naipes[i])` | Manter exatamente a mesma classificação |

### Análise caixa-branca do grupo


| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| Construtor `Mao`, `List.copyOf` | Rejeita lista nula ou elemento nulo (`NullPointerException`) e copia defensivamente as listas. | Exercitar `valores == null`, `naipes == null`, elemento nulo em `valores` e em `naipes` (usando lista que aceita `null`, como `Arrays.asList`), além de mutação externa após criação. |
| Construtor `Mao`, tamanho das listas | Decisão `valores.size() != 5` ou `naipes.size() != 5` em curto-circuito: a segunda condição só é avaliada se `valores.size() == 5`. | Exercitar `valores` com 4/6 mantendo `naipes` com 5; `valores` com 5 e `naipes` com 4/6; e ambas com 5. |
| Construtor `Mao`, unicidade no laço | Insere `Map.entry(valor, naipe)` em `HashSet` e rejeita repetição com `IllegalArgumentException`. | Exercitar 5 pares distintos (inclusive mesmo valor com naipes diferentes) e par `(valor, naipe)` duplicado. |
| `classificar`, cálculo de `sequencia` | `sequenciaAltaComAs` ou (`valoresOrdenados.size() == 5` e `get(4) - get(0) == 4`), com curto-circuito em "ou" e "e". | Exercitar `10–J–Q–K–A` (T no 1º termo); mão com repetição (`size < 5`); sequência baixa `A–5` e intermediária (`size == 5` e diferença 4); e 5 distintas sem sequência (diferença 5 e circular `K–A`). |
| `classificar`, `mesmoNaipe` | `allMatch` compara cada naipe com `naipes.get(0)`. | Exercitar 5 naipes iguais e divergência em diferentes posições (inclusive apenas na última carta). |
| `classificar`, frequências, `pares` e `maiorFrequencia` | Vetor indexado por `valor.numero()` (1..13) conta `pares` (`== 2`) e `maiorFrequencia`. | Exercitar limites `AS` (1) e `REI` (13), `pares` em {0, 1, 2} e `maiorFrequencia` em {1, 2, 3, 4}. |
| `classificar`, cascata de prioridades | Decisões em ordem: `mesmoNaipe && sequenciaAltaComAs`, `mesmoNaipe && sequencia`, `maiorFrequencia == 4`, `maiorFrequencia == 3 && pares == 1`, `mesmoNaipe`, `sequencia`, `maiorFrequencia == 3`, `pares == 2`, `pares == 1`, `CARTA_ALTA`. | Exercitar verdadeiro e falso (e curto-circuito nos "e") de todas as decisões, cobrindo todas as 10 classificações e reordenação com naipes mistos. |
