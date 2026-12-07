Você é especialista em testes unitários Java com JUnit 5. Use o material fornecido para projetar os casos de teste, escolher as entradas e determinar os resultados ou exceções esperados. Responda somente com o código Java completo da suíte JUnit 5, incluindo o pacote e os imports necessários. Entregue o código em texto puro, sem cercas de Markdown nem explicações.

# Custo de locação de carro

## API pública

Classe `CalculadoraCustoLocacao` no pacote `br.com.aluguelcarros`. O tipo `BigDecimal` é de `java.math`.

```java
public CalculadoraCustoLocacao()
public BigDecimal calcularCustoLocacao(CategoriaVeiculo categoria, NivelCliente nivelCliente,
                                       int numeroDiarias, int quilometrosRodados, int horasAtraso, TipoSeguro seguro,
                                       boolean possuiAtrasoAnterior)
```

- `CategoriaVeiculo` — `ECONOMICO`, `INTERMEDIARIO`, `SUV`.
- `NivelCliente` — `COMUM`, `PRATA`, `OURO`.
- `TipoSeguro` — `SEM_SEGURO`, `BASICO`, `COMPLETO`.

## Código

`src/main/java/br/com/aluguelcarros/CalculadoraCustoLocacao.java`

```java
package br.com.aluguelcarros;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraCustoLocacao
{
    public BigDecimal calcularCustoLocacao(CategoriaVeiculo categoria, NivelCliente nivelCliente, int numeroDiarias, int quilometrosRodados, int horasAtraso, TipoSeguro seguro, boolean possuiAtrasoAnterior)
    {
        if (categoria == null || nivelCliente == null || seguro == null)
        {
            throw new NullPointerException("Argumentos não podem ser nulos");
        }

        if (numeroDiarias <= 0)
        {
            throw new IllegalArgumentException("Número de diárias deve ser maior que zero");
        }

        if (quilometrosRodados < 0)
        {
            throw new IllegalArgumentException("Quilometragem rodada não pode ser negativa");
        }

        if (horasAtraso < 0)
        {
            throw new IllegalArgumentException("Horas de atraso não podem ser negativas");
        }

        BigDecimal valorDiaria;
        if (categoria == CategoriaVeiculo.ECONOMICO)
        {
            valorDiaria = new BigDecimal("120.00");
        }
        else if (categoria == CategoriaVeiculo.INTERMEDIARIO)
        {
            valorDiaria = new BigDecimal("180.00");
        }
        else
        {
            valorDiaria = new BigDecimal("280.00");
        }

        BigDecimal taxaDescontoDuracao;
        if (numeroDiarias <= 2)
        {
            taxaDescontoDuracao = BigDecimal.ZERO;
        }
        else if (numeroDiarias <= 6)
        {
            taxaDescontoDuracao = new BigDecimal("0.05");
        }
        else if (numeroDiarias <= 14)
        {
            taxaDescontoDuracao = new BigDecimal("0.10");
        }
        else
        {
            taxaDescontoDuracao = new BigDecimal("0.15");
        }

        BigDecimal valorBrutoDiarias = valorDiaria.multiply(BigDecimal.valueOf(numeroDiarias));
        BigDecimal descontoDuracao = valorBrutoDiarias.multiply(taxaDescontoDuracao);
        BigDecimal valorDiariasComDesconto = valorBrutoDiarias.subtract(descontoDuracao);

        // Cada condição representa um requisito independente para o benefício.
        BigDecimal taxaDescontoFidelidade;
        if (nivelCliente == NivelCliente.PRATA && numeroDiarias >= 7 && !possuiAtrasoAnterior)
        {
            taxaDescontoFidelidade = new BigDecimal("0.05");
        }
        else if (nivelCliente == NivelCliente.OURO && numeroDiarias >= 5 && !possuiAtrasoAnterior)
        {
            taxaDescontoFidelidade = new BigDecimal("0.10");
        }
        else
        {
            taxaDescontoFidelidade = BigDecimal.ZERO;
        }

        BigDecimal descontoFidelidade = valorDiariasComDesconto.multiply(taxaDescontoFidelidade);
        BigDecimal valorFinalDiarias = valorDiariasComDesconto.subtract(descontoFidelidade);

        // O uso de long evita estouro ao multiplicar uma quantidade grande de diárias.
        long franquiaQuilometros = 100L * numeroDiarias;
        long quilometrosExcedentes = (long) quilometrosRodados - franquiaQuilometros;
        BigDecimal custoQuilometragem;
        if (quilometrosExcedentes <= 0)
        {
            custoQuilometragem = BigDecimal.ZERO;
        }
        else
        {
            BigDecimal tarifaQuilometrica;
            if (quilometrosExcedentes <= 100)
            {
                tarifaQuilometrica = new BigDecimal("0.80");
            }
            else if (quilometrosExcedentes <= 300)
            {
                tarifaQuilometrica = new BigDecimal("1.00");
            }
            else
            {
                tarifaQuilometrica = new BigDecimal("1.50");
            }
            custoQuilometragem = BigDecimal.valueOf(quilometrosExcedentes).multiply(tarifaQuilometrica);
        }

        BigDecimal valorSeguroDiaria;
        if (seguro == TipoSeguro.SEM_SEGURO)
        {
            valorSeguroDiaria = BigDecimal.ZERO;
        }
        else if (seguro == TipoSeguro.BASICO)
        {
            valorSeguroDiaria = new BigDecimal("25.00");
        }
        else
        {
            valorSeguroDiaria = new BigDecimal("45.00");
        }
        BigDecimal custoSeguro = valorSeguroDiaria.multiply(BigDecimal.valueOf(numeroDiarias));

        BigDecimal custoAtraso;
        if (horasAtraso <= 1)
        {
            custoAtraso = BigDecimal.ZERO;
        }
        else if (horasAtraso <= 3)
        {
            custoAtraso = valorDiaria.multiply(new BigDecimal("0.20")).multiply(BigDecimal.valueOf(horasAtraso));
        }
        else
        {
            custoAtraso = valorDiaria;
        }

        BigDecimal total = valorFinalDiarias.add(custoQuilometragem).add(custoSeguro).add(custoAtraso);
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
```

`src/main/java/br/com/aluguelcarros/CategoriaVeiculo.java`

```java
package br.com.aluguelcarros;

public enum CategoriaVeiculo
{
    ECONOMICO,
    INTERMEDIARIO,
    SUV
}
```

`src/main/java/br/com/aluguelcarros/NivelCliente.java`

```java
package br.com.aluguelcarros;

public enum NivelCliente
{
    COMUM,
    PRATA,
    OURO
}
```

`src/main/java/br/com/aluguelcarros/TipoSeguro.java`

```java
package br.com.aluguelcarros;

public enum TipoSeguro
{
    SEM_SEGURO,
    BASICO,
    COMPLETO
}
```

## Especificação

### Entradas válidas

Informe categoria, nível e seguro. O número de diárias deve ser positivo. Quilometragem rodada e horas de atraso devem ser inteiros não negativos. `possuiAtrasoAnterior` indica se o cliente tem registro de atraso anterior.

### Resultados e exceções

O total em reais soma diárias após descontos, quilometragem excedente, seguro e atraso. O retorno é um `BigDecimal` com duas casas decimais e arredondamento `HALF_UP`.

| Componente | Regra |
|---|---|
| Diária | `ECONOMICO` R$ 120, `INTERMEDIARIO` R$ 180, `SUV` R$ 280. |
| Desconto por duração | Sobre as diárias brutas: 1–2 → 0%, 3–6 → 5%, 7–14 → 10%, 15 ou mais → 15%. |
| Fidelidade | Sobre as diárias após o desconto por duração: `PRATA` 5% a partir de 7 diárias, `OURO` 10% a partir de 5. `COMUM` ou cliente com atraso anterior recebe 0%. |
| Quilometragem | Franquia de 100 km por diária. Cobra-se todo o excedente a uma única tarifa: até 100 km → R$ 0,80/km, 101–300 km → R$ 1,00/km, acima de 300 km → R$ 1,50/km. |
| Seguro por diária | `SEM_SEGURO` R$ 0, `BASICO` R$ 25, `COMPLETO` R$ 45. |
| Atraso | 0–1 h → isento, 2–3 h → 20% da diária sem desconto por hora, 4 h ou mais → uma diária sem desconto. |

Categoria, nível ou seguro nulo geram `NullPointerException`. Com esses argumentos presentes, menos de uma diária, quilometragem negativa ou atraso negativo geram `IllegalArgumentException`.

## Análise

# Critérios de teste — aluguel



### Análise caixa-preta do grupo


#### Classes de equivalência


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
