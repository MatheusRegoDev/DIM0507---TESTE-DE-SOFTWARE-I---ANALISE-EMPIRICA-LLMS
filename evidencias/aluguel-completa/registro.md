# Registro de execução

- Perfil: aluguel-completa
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi gerada como `CalculadoraCustoLocacaoTest` com classes `@Nested`, dois erros de compilação (`Executive` em vez de `Executable`, espaço no nome do método `desconto15PorcentoA partirDe15Diarias` e chamada inexistente `total.roundingMode()`), além de três oráculos incorretos de desconto por duração. Os erros foram corrigidos contra a especificação e a estrutura foi ajustada para o tsDetect.

## Arquivos do perfil

| Evidência | Caminho relativo a este registro |
|---|---|
| Prompt enviado | `prompt.md` |
| Corpo completo da requisição enviada, com instruções de sistema quando usadas e sem credenciais | `requisicao.json` |
| Respostas e metadados por tentativa | `tentativas/NNN/` |
| Saída da execução Maven | `execucao.log` |
| Surefire | `surefire/` |
| JaCoCo | `jacoco/` |
| PIT | `pit/` |
| tsDetect | `tsdetect/test-smells.csv` e `tsdetect/summary.json` |

Nenhum arquivo indisponível.

## Histórico de ajustes

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| `SuiteCompleta` (classe) | Declarada como `CalculadoraCustoLocacaoTest` | Renomeada para `SuiteCompleta` | O perfil Maven `aluguel-completa` executa `br/com/aluguelcarros/SuiteCompleta.java`. |
| `atrasoNegativoThrowsIAE` | Declarava variável com tipo `Executive` | Corrigido para `Executable` | Erro de digitação na resposta da IA que impedia compilação. |
| `desconto15PorcentoA partirDe15Diarias` | Nome de método continha espaço | Renomeado para `desconto15PorcentoAPartirDe15Diarias` | Ajuste mínimo de sintaxe Java. |
| `escalaSempre2Casas` | Chamava `total.roundingMode()` (método inexistente em `BigDecimal`) | Removida a linha `assertEquals(RoundingMode.HALF_UP, total.roundingMode())`, mantendo `assertEquals(2, total.scale())` | `BigDecimal` não possui método `roundingMode()`. |
| `dentroDaFranquiaSemCusto` | Esperava `360.00` para 3 diárias econômicas | Corrigido para `342.00` | Faixa de 3–6 diárias aplica 5% de desconto por duração (`360 × 0,95 = 342,00`). |
| `seguroCompletoValorCorreto` | Esperava `975.00` para 3 diárias SUV + seguro completo | Corrigido para `933.00` | 3 diárias SUV recebem 5% de desconto (`840 × 0,95 = 798,00`), mais seguro `135,00 = 933,00`. |
| `atrasoMuitoAltoCobraUmaDiariaInteiraMesmoComDescontos` | Esperava `660.00` aplicando 10% em 5 diárias econômicas | Corrigido para `690.00` | 5 diárias pertencem à faixa de 3–6 (5% de desconto: `600 × 0,95 = 570,00`), mais 1 diária de atraso (`120,00`) = `690,00`. |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
