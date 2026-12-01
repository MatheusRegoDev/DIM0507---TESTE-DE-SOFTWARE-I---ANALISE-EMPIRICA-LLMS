# Registro de execução

- Perfil: poquer-sem-especificacao
- Consulta e tentativas: tentativa 1 (HTTP 429) em [metadados 001](tentativas/001/metadados.json); tentativa 2 (`ok`) em [metadados 002](tentativas/002/metadados.json) e [resposta bruta](tentativas/002/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`, na tentativa 2 após HTTP 429 com espera automática)
- Ocorrências e decisões do grupo: a suíte foi gerada como `MaoTest`, usava `@Nested` e construía listas com elemento nulo via `List.of(...)`. A classe foi renomeada, os métodos promovidos para o tsDetect e `List.of` trocado por `Arrays.asList` nos testes de elemento nulo.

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
| `SuiteSemEspecificacao` (classe) | Declarada como `MaoTest` | Renomeada para `SuiteSemEspecificacao` | O perfil Maven `poquer-sem-especificacao` inclui `br/com/poquer/SuiteSemEspecificacao.java`. |
| `elementoValorNuloDeveLancarNullPointerException` e `elementoNaipeNuloDeveLancarNullPointerException` | Criavam listas com `List.of(..., null, ...)` | Substituído `List.of(...)` por `Arrays.asList(...)` nas listas com elemento nulo | `List.of` lança `NullPointerException` antes de `assertThrows` invocar `new Mao(...)`. |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
