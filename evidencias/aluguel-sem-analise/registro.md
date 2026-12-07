# Registro de execução

- Perfil: aluguel-sem-analise
- Consulta e tentativas: tentativa 1 (HTTP 429) em [metadados 001](tentativas/001/metadados.json); tentativa 2 (`ok`) em [metadados 002](tentativas/002/metadados.json) e [resposta bruta](tentativas/002/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`, na tentativa 2 após HTTP 429 com espera automática)
- Ocorrências e decisões do grupo: a suíte foi gerada como `CalculadoraCustoLocacaoTest` com `@Nested` e apresentou um oráculo incorreto no `@CsvSource` de duração (6 diárias SUV). O nome da classe foi ajustado, o oráculo corrigido contra a especificação e os métodos promovidos ao nível da classe para o tsDetect.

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
| `SuiteSemAnalise` (classe) | Declarada como `CalculadoraCustoLocacaoTest` | Renomeada para `SuiteSemAnalise` | O perfil Maven `aluguel-sem-analise` executa `br/com/aluguelcarros/SuiteSemAnalise.java`. |
| `calculaValorDiariasComDescontoDuracao` (`"6, SUV, 1512.00"`) | Esperava `1512.00` (aplicou 10% de desconto) | Corrigido para `1596.00` | 6 diárias pertencem à faixa de 3–6 e recebem 5% de desconto por duração (`6 × 280 × 0,95 = 1596,00`). |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
