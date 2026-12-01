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
| Categoria do veículo | Válida econômica | `ECONOMICO`; diária de R$ 120 |
| Categoria do veículo | Válida intermediária | `INTERMEDIARIO`; diária de R$ 180 |
| Categoria do veículo | Válida SUV | `SUV`; diária de R$ 280 |
| Categoria do veículo | Inválida nula | `null`; deve provocar `NullPointerException` |
| Nível do cliente | Válida comum | `COMUM`; nunca recebe desconto de fidelidade |
| Nível do cliente | Válida prata | `PRATA`; 5% de fidelidade a partir de 7 diárias, se não houver atraso anterior |
| Nível do cliente | Válida ouro | `OURO`; 10% de fidelidade a partir de 5 diárias, se não houver atraso anterior |
| Nível do cliente | Inválida nula | `null`; deve provocar `NullPointerException` |
| Atraso anterior | Sem atraso anterior | `false`; permite a fidelidade quando nível e diárias são elegíveis |
| Atraso anterior | Com atraso anterior | `true`; fidelidade igual a 0% para qualquer nível |
| Tipo de seguro | Válida sem seguro | `SEM_SEGURO`; R$ 0 por diária |
| Tipo de seguro | Válida básica | `BASICO`; R$ 25 por diária |
| Tipo de seguro | Válida completa | `COMPLETO`; R$ 45 por diária |
| Tipo de seguro | Inválida nula | `null`; deve provocar `NullPointerException` |
| Número de diárias | Inválida | Inteiro menor ou igual a 0; deve provocar `IllegalArgumentException` |
| Número de diárias | Duração sem desconto | Inteiros de 1 a 2; desconto por duração de 0% |
| Número de diárias | Duração curta | Inteiros de 3 a 6; desconto por duração de 5% |
| Número de diárias | Duração média | Inteiros de 7 a 14; desconto por duração de 10% |
| Número de diárias | Duração longa | Inteiros maiores ou iguais a 15; desconto por duração de 15% |
| Quilometragem rodada | Inválida | Inteiro menor que 0; deve provocar `IllegalArgumentException` |
| Quilometragem rodada | Dentro da franquia | Inteiro entre 0 e `100 × numeroDiarias`; custo de quilometragem igual a 0 |
| Quilometragem rodada | Excedente baixo | Excedente de 1 a 100 km; todo o excedente a R$ 0,80/km |
| Quilometragem rodada | Excedente intermediário | Excedente de 101 a 300 km; todo o excedente a R$ 1,00/km |
| Quilometragem rodada | Excedente alto | Excedente acima de 300 km; todo o excedente a R$ 1,50/km |
| Horas de atraso | Inválida | Inteiro menor que 0; deve provocar `IllegalArgumentException` |
| Horas de atraso | Isenta | Inteiros de 0 a 1; custo de atraso igual a 0 |
| Horas de atraso | Tarifada por hora | Inteiros de 2 a 3; 20% da diária sem desconto por hora |
| Horas de atraso | Equivalente a uma diária | Inteiros maiores ou iguais a 4; uma diária sem desconto, independentemente do número de horas |
| Formato do total | Escala monetária | O retorno sempre tem escala 2. Com as tarifas da especificação, o total nunca tem mais de duas casas decimais antes do `setScale`, então o `HALF_UP` não altera o valor; verificar valor e escala |

#### Valores-limite


| Parâmetro ou regra | Valor-limite | Classes separadas e inclusão do limite |
|---|---|---|
| Número de diárias | 0 / 1 | `0` é inválido; `1` é a menor quantidade válida e pertence à faixa sem desconto |
| Desconto por duração | 2 / 3 | `2` ainda recebe 0%; `3` inicia a faixa de 5% |
| Desconto por duração | 6 / 7 | `6` ainda recebe 5%; `7` inicia a faixa de 10% |
| Desconto por duração | 14 / 15 | `14` ainda recebe 10%; `15` inicia a faixa de 15% |
| Fidelidade `OURO` | 4 / 5 diárias | `4` não habilita o desconto; `5` habilita 10% se não houver atraso anterior |
| Fidelidade `PRATA` | 6 / 7 diárias | `6` não habilita o desconto; `7` habilita 5% se não houver atraso anterior |
| Quilometragem rodada | -1 / 0 | `-1` é inválido; `0` é válido e fica dentro da franquia |
| Franquia | `100 × numeroDiarias` / `100 × numeroDiarias + 1` | O valor igual à franquia não gera cobrança; uma unidade acima gera 1 km excedente. Verificar com 1 diária e com mais de 1 diária |
| Tarifa de quilometragem | Excedente 100 / 101 km | `100` usa R$ 0,80/km; `101` usa R$ 1,00/km para todo o excedente |
| Tarifa de quilometragem | Excedente 300 / 301 km | `300` usa R$ 1,00/km; `301` usa R$ 1,50/km para todo o excedente |
| Horas de atraso | -1 / 0 | `-1` é inválido; `0` é válido e isento |
| Horas de atraso | 1 / 2 | `1` ainda é isento; `2` inicia a cobrança de 20% da diária por hora |
| Horas de atraso | 3 / 4 | `3` ainda usa a cobrança por hora; `4` passa a cobrar uma diária |

#### Tabela de decisão


| Regra | Combinação de condições | Ação prevista na especificação |
|---|---|---|
| ALUG-01 | Categoria, nível ou seguro nulo (qualquer combinação dos demais argumentos) | Rejeitar com `NullPointerException` |
| ALUG-02 | Referências presentes e número de diárias menor ou igual a 0 | Rejeitar com `IllegalArgumentException` |
| ALUG-03 | Referências presentes e quilometragem negativa | Rejeitar com `IllegalArgumentException` |
| ALUG-04 | Referências presentes e horas de atraso negativas | Rejeitar com `IllegalArgumentException` |
| ALUG-05 | Nível `PRATA`, pelo menos 7 diárias e sem atraso anterior | Aplicar 5% de fidelidade sobre as diárias já com desconto por duração |
| ALUG-06 | Nível `OURO`, pelo menos 5 diárias e sem atraso anterior | Aplicar 10% de fidelidade sobre as diárias já com desconto por duração |
| ALUG-07 | Nível `COMUM` | Não aplicar fidelidade, com qualquer número de diárias e qualquer valor de atraso anterior |
| ALUG-08 | Nível `PRATA` com menos de 7 diárias, ou `OURO` com menos de 5 diárias | Não aplicar fidelidade |
| ALUG-09 | Nível `PRATA` ou `OURO` elegível por diárias, mas com atraso anterior | Não aplicar fidelidade |
| ALUG-10 | Desconto por duração e fidelidade aplicáveis ao mesmo tempo | Aplicar o desconto por duração sobre as diárias brutas e a fidelidade sobre o resultado (descontos compostos, não somados) |
| ALUG-11 | Excedente de quilometragem positivo | Cobrar todo o excedente a uma única tarifa, conforme a faixa do excedente total |
| ALUG-12 | Horas de atraso de 2 a 3 ou de 4 ou mais | Calcular o atraso sobre a diária da categoria sem nenhum desconto (duração ou fidelidade) |
| ALUG-13 | Entradas válidas | Somar diárias após descontos, quilometragem excedente, seguro (valor por diária × número de diárias) e atraso, com escala 2 |

### Análise caixa-branca do grupo


| Método ou trecho | Decisão, condição ou caminho | Obrigação de cobertura |
|---|---|---|
| `calcularCustoLocacao`, validação de referências | A decisão `categoria == null`, `nivelCliente == null` ou `seguro == null` (três condições ligadas por "ou"). Cada condição só é avaliada se as anteriores forem falsas. | Exercitar cada referência nula isoladamente (categoria, nível, seguro) e o caso com todas presentes. Confirmar `NullPointerException` mesmo com diárias, quilometragem ou atraso inválidos. |
| `calcularCustoLocacao`, validações numéricas | Três decisões independentes e sequenciais: `numeroDiarias <= 0`, `quilometrosRodados < 0` e `horasAtraso < 0`. | Para cada uma, exercitar o resultado verdadeiro (com os demais argumentos válidos) e o falso. Incluir o limite exato de cada decisão (0 para diárias, -1 para quilometragem e atraso). |
| `calcularCustoLocacao`, escolha da diária | Cadeia: `ECONOMICO`, depois `INTERMEDIARIO`, e ramo final para `SUV`. | Exercitar os três ramos, confirmando R$ 120, R$ 180 e R$ 280. |
| `calcularCustoLocacao`, desconto por duração | Cadeia `numeroDiarias <= 2`, `<= 6`, `<= 14` e ramo final. | Exercitar os quatro ramos (0%, 5%, 10%, 15%) nos dois lados de cada fronteira: 2, 3, 6, 7, 14 e 15. |
| `calcularCustoLocacao`, fidelidade `PRATA` | Decisão composta: nível `PRATA`, `numeroDiarias >= 7` e `!possuiAtrasoAnterior`. A segunda só é avaliada se a primeira for verdadeira; a terceira só se as duas primeiras forem. | Partir de uma entrada que satisfaz as três e inverter uma condição por vez: nível diferente de `PRATA`, 6 diárias, atraso anterior verdadeiro. Cada inversão deve mudar o resultado. |
| `calcularCustoLocacao`, fidelidade `OURO` | O ramo `else if` só é alcançado quando a condição `PRATA` é falsa. Exige nível `OURO`, `numeroDiarias >= 5` e `!possuiAtrasoAnterior`. | Mesma estratégia: entrada que satisfaz as três e inversão de cada condição (nível diferente, 4 diárias, atraso anterior). Incluir `PRATA` com 5 ou 6 diárias, que chega ao ramo `OURO` e deve ficar sem desconto. |
| `calcularCustoLocacao`, sem fidelidade | Ramo final com taxa zero. | Exercitar com `COMUM`, `PRATA` abaixo de 7 diárias, `OURO` abaixo de 5 diárias e cliente elegível com atraso anterior. |
| `calcularCustoLocacao`, composição das diárias | O desconto de fidelidade é calculado sobre o valor já descontado por duração. | Exercitar entrada com desconto por duração e fidelidade simultâneos, para distinguir composição de soma das taxas. |
| `calcularCustoLocacao`, franquia e excedente | Franquia `100L * numeroDiarias`; excedente é a quilometragem menos a franquia; decisão `quilometrosExcedentes <= 0`. | Exercitar abaixo da franquia, exatamente na franquia e uma unidade acima, com 1 diária e com mais de 1 diária (a multiplicação pelas diárias). |
| `calcularCustoLocacao`, tarifa de quilometragem | Cadeia `quilometrosExcedentes <= 100`, depois `<= 300` e ramo final. | Exercitar os três ramos com excedente 100, 101, 300 e 301, verificando que a tarifa incide sobre todo o excedente. |
| `calcularCustoLocacao`, seguro | Cadeia `SEM_SEGURO`, depois `BASICO` e ramo final `COMPLETO`; custo multiplicado pelo número de diárias. | Exercitar os três ramos com mais de 1 diária, confirmando R$ 0, R$ 25 e R$ 45 por diária. |
| `calcularCustoLocacao`, atraso | Cadeia `horasAtraso <= 1`, depois `<= 3` e ramo final; o ramo intermediário multiplica 20% da diária sem desconto pelas horas. | Exercitar os três ramos com 0, 1, 2, 3 e 4 horas, em mais de uma categoria, e atraso maior que 4 para confirmar que o custo permanece uma diária. |
| `calcularCustoLocacao`, total e arredondamento | O total soma os quatro componentes e aplica `setScale(2, HALF_UP)`. | Exercitar casos com cada componente igual a zero e casos com todos positivos. Verificar escala 2 no retorno (por exemplo, valor inteiro retornado com duas casas). |
