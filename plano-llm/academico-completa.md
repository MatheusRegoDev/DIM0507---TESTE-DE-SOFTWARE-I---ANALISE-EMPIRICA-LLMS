Você é especialista em testes unitários Java com JUnit 5. Use o material fornecido para projetar os casos de teste, escolher as entradas e determinar os resultados ou exceções esperados. Responda somente com o código Java completo da suíte JUnit 5, incluindo o pacote e os imports necessários. Entregue o código em texto puro, sem cercas de Markdown nem explicações.

# Consolidação parcial acadêmica

## API pública

Classe `ConsolidacaoParcial` no pacote `br.com.academico`.

```java
public static SituacaoAcademica consolidarParcialmente(
        Float nota1, Float nota2, Float nota3, Integer frequencia)
```

O enum de retorno `SituacaoAcademica` contém `REMF`, `REPF`, `REP`, `APR`, `APRN` e `REC`.

## Código

`src/main/java/br/com/academico/ConsolidacaoParcial.java`

```java
package br.com.academico;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class ConsolidacaoParcial {
    public static SituacaoAcademica consolidarParcialmente(
            Float nota1, Float nota2, Float nota3, Integer frequencia) {
        Objects.requireNonNull(frequencia, "frequencia");
        if (frequencia < 0 || frequencia > 100) {
            throw new IllegalArgumentException("Frequência deve estar entre 0 e 100");
        }

        BigDecimal primeira = arredondarNota(nota1);
        BigDecimal segunda = arredondarNota(nota2);
        BigDecimal terceira = arredondarNota(nota3);
        BigDecimal media = primeira.add(segunda).add(terceira)
                .divide(BigDecimal.valueOf(3), 1, RoundingMode.HALF_UP);

        if (media.compareTo(BigDecimal.valueOf(3)) < 0) {
            return frequencia < 75 ? SituacaoAcademica.REMF : SituacaoAcademica.REP;
        }
        if (frequencia < 75) {
            return SituacaoAcademica.REPF;
        }
        if (media.compareTo(BigDecimal.valueOf(7)) >= 0) {
            return SituacaoAcademica.APR;
        }
        BigDecimal menorNota = primeira.min(segunda).min(terceira);
        if (media.compareTo(BigDecimal.valueOf(5)) >= 0 && menorNota.compareTo(BigDecimal.valueOf(3)) >= 0) {
            return SituacaoAcademica.APRN;
        }
        return SituacaoAcademica.REC;
    }

    private static BigDecimal arredondarNota(Float nota) {
        Objects.requireNonNull(nota, "nota");
        if (!Float.isFinite(nota) || nota < 0 || nota > 10) {
            throw new IllegalArgumentException("Nota deve ser finita e estar entre 0 e 10");
        }
        return new BigDecimal(nota.toString()).setScale(1, RoundingMode.HALF_UP);
    }
}
```

`src/main/java/br/com/academico/SituacaoAcademica.java`

```java
package br.com.academico;

public enum SituacaoAcademica {
    REPF, REP, REC, APR, APRN, REMF
}
```

## Especificação

### Entradas válidas

As três notas devem ser finitas e pertencer a [0, 10]. A frequência, em porcentagem inteira já calculada sobre a base aplicável, deve pertencer a [0, 100].

### Resultados e exceções

Cada nota é arredondada para uma casa decimal com `HALF_UP`. A média aritmética dessas três notas também é arredondada para uma casa decimal com `HALF_UP`. As decisões usam os valores arredondados.

| Condição | `SituacaoAcademica` |
|---|---|
| Frequência abaixo de 75% e média menor que 3 | `REMF` — reprovado por média e faltas |
| Frequência abaixo de 75% e média de pelo menos 3 | `REPF` — reprovado por faltas |
| Frequência de pelo menos 75% e média menor que 3 | `REP` — reprovado por média |
| Frequência de pelo menos 75% e média de pelo menos 7 | `APR` — aprovado por média |
| Frequência de pelo menos 75%, média de 5 até abaixo de 7 e todas as notas de pelo menos 3 | `APRN` — aprovado por notas |
| Frequência de pelo menos 75% e demais casos com média de pelo menos 3 | `REC` — em recuperação |

Para entradas com um único argumento inválido, nulos provocam `NullPointerException` e valores fora do domínio, incluindo notas não finitas, provocam `IllegalArgumentException`.

## Análise

# Critérios de teste — academico



### Análise caixa-preta do grupo


#### Classes de equivalência


| Parâmetro ou regra | Classe de equivalência | Domínio ou condição |
|---|---|---|
| `nota1`, `nota2`, `nota3` | Inválidas — nula / não finita / fora da faixa | `null` (`NullPointerException`); `NaN`, `±Infinity`, `< 0` ou `> 10` (`IllegalArgumentException`) |
| `nota1`, `nota2`, `nota3` | Válidas — abaixo ou `>= 3,0` após `HALF_UP` | `[0,0; 2,9]` (impede `APRN`) vs `[3,0; 10,0]` (satisfaz mínimo de `APRN`) |
| `frequencia` | Inválidas — nula / fora da faixa | `null` (`NullPointerException`); `< 0` ou `> 100` (`IllegalArgumentException`) |
| `frequencia` | Válidas — insuficiente / suficiente | `[0, 74]` (falta) vs `[75, 100]` (frequência suficiente) |
| Média arredondada (`HALF_UP`) | Válidas — 4 faixas | `< 3,0`; `[3,0; 4,9]`; `[5,0; 6,9]`; `[7,0; 10,0]` |
| Arredondamento `HALF_UP` | Prévio por nota e na média | Cada nota é arredondada para 1 casa com `HALF_UP` antes da média, também arredondada para 1 casa com `HALF_UP` |

#### Valores-limite


| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Notas (domínio) | `< 0` / `0,0` e `10,0` / `> 10` | `< 0` e `> 10` inválidos; `0,0` e `10,0` incluídos no domínio válido |
| Frequência (domínio e limiar) | `-1` / `0`; `74` / `75`; `100` / `101` | `-1` e `101` inválidos; `0`–`74` insuficiente; `75`–`100` suficiente |
| Média arredondada | `2,9` / `3,0`; `4,9` / `5,0`; `6,9` / `7,0` | `2,9` em `< 3`; `3,0`–`4,9` em `[3, 5)`; `5,0`–`6,9` em `[5, 7)`; `7,0` em `>= 7` |
| Menor nota arredondada (`APRN`) | `2,9` / `3,0` | `2,9` impede `APRN` (`REC`); `3,0` permite `APRN` |
| Arredondamento `HALF_UP` | 2ª casa decimal 4 / 5 | Dígito `4` arredonda para baixo (`2,94 -> 2,9`); `5` arredonda para cima (`2,95 -> 3,0`, `4,95 -> 5,0`, `6,95 -> 7,0`) |

#### Tabela de decisão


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


| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| `consolidarParcialmente`, validação de `frequencia` | `Objects.requireNonNull(frequencia)` e `frequencia < 0` ou `frequencia > 100` (curto-circuito: `> 100` só avaliado se `>= 0`). | Exercitar `null`, `-1`, `101` e os limites válidos `0` e `100`. |
| `arredondarNota`, validação das notas | Chamado para `nota1`, `nota2` e `nota3`; `requireNonNull` e `!Float.isFinite(nota)` ou `nota < 0` ou `nota > 10` em curto-circuito. | Exercitar `null` em cada posição, `NaN`, `±Infinity`, `< 0`, `> 10` e os limites válidos `0,0` e `10,0`. |
| `arredondarNota` e cálculo da `media` | Arredonda cada nota para 1 casa (`HALF_UP`) e divide a soma por 3 com escala 1 (`HALF_UP`). | Exercitar `2,94` vs `2,95` (cruzando `3,0`) e médias com fração `1/3` e `2/3` cruzando `3,0`, `5,0` e `7,0`. |
| `consolidarParcialmente`, `if (media < 3)` e ternário `frequencia < 75 ? REMF : REP` | Quando `media < 3`, separa `REMF` (`< 75`) e `REP` (`>= 75`). | Exercitar `media == 2,9` com `frequencia == 74` (`REMF`) e `75` (`REP`), e `media == 3,0` (ramo falso). |
| `consolidarParcialmente`, `if (frequencia < 75)` | Alcançado com `media >= 3`; retorna `REPF`. | Exercitar `frequencia == 74` (com média `3,0` e `>= 7,0`) e `75` (ramo falso). |
| `consolidarParcialmente`, `if (media >= 7)` | Alcançado com `frequencia >= 75`; retorna `APR` mesmo se alguma nota for `< 3,0`. | Exercitar `media == 7,0` (inclusive com uma nota `< 3,0`) e `media == 6,9`. |
| `consolidarParcialmente`, `menorNota` e `if (media >= 5 && menorNota >= 3)` | Curto-circuito "e": `menorNota >= 3` só avaliada se `media >= 5`; usa `primeira.min(segunda).min(terceira)`. | Exercitar `media == 4,9` (`REC`), `media >= 5,0` fazendo cada posição (`nota1`, `nota2`, `nota3`) ser a menor `< 3,0` (`REC`), e fronteiras `media == 5,0` com `menorNota == 3,0` (`APRN`). |
