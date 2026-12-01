# Registro de execução

- Perfil: academico-completa
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte compilou e passou integralmente sem erros de oráculo e já veio sem classes `@Nested`. Foi necessário apenas renomear a classe de `ConsolidacaoParcialTest` para `SuiteCompleta` para aderir ao perfil Maven.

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
| `SuiteCompleta` (classe) | Declarada como `ConsolidacaoParcialTest` | Renomeada para `SuiteCompleta` | O perfil Maven `academico-completa` executa `br/com/academico/SuiteCompleta.java`. Nenhum caso ou asserção foi alterado. |
