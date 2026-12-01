# Registro de execução

- Perfil: poquer-completa
- Consulta e tentativas: tentativa 1 (HTTP 429) em [metadados 001](tentativas/001/metadados.json); tentativa 2 (`ok`) em [metadados 002](tentativas/002/metadados.json) e [resposta bruta](tentativas/002/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`, na tentativa 2 após HTTP 429 com espera automática)
- Ocorrências e decisões do grupo: a suíte foi gerada como `MaoTest` com `@Nested` e redeclarou as variáveis locais `cinco` e `quatro` no mesmo escopo em `tamanhoInvalido`. Nenhum oráculo precisou ser corrigido; foram aplicados apenas os ajustes mínimos de compilação e integração.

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
| `SuiteCompleta` (classe) | Declarada como `MaoTest` | Renomeada para `SuiteCompleta` | O perfil Maven `poquer-completa` executa `br/com/poquer/SuiteCompleta.java`. |
| `tamanhoInvalido` | Redeclarava variáveis locais `cinco` e `quatro` no mesmo método | Renomeado o segundo par para `cincoValores` e `quatroNaipes` | Ajuste mínimo de compilação Java; entradas e asserções preservadas. |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
