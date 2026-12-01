# Registro de execução

- Perfil: poquer-sem-analise
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi gerada como `MaoTest`, usava `@Nested` e construía listas com elemento nulo via `List.of(...)`. A classe foi renomeada para `SuiteSemAnalise`, os métodos promovidos ao nível da suíte para o tsDetect e `List.of` trocado por `Arrays.asList` no teste de elemento nulo.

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
| `SuiteSemAnalise` (classe) | Declarada como `MaoTest` | Renomeada para `SuiteSemAnalise` | O perfil Maven `poquer-sem-analise` inclui `br/com/poquer/SuiteSemAnalise.java`. |
| `elementoNulo` | Criava `valoresComNulo` e `naipesComNulo` com `List.of(..., null, ...)` | Substituído `List.of(...)` por `Arrays.asList(...)` | `List.of` lança `NullPointerException` antes de `assertThrows` invocar `new Mao(...)`. |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
