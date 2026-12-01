# Registro de execução

- Perfil: academico-sem-analise
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi gerada como `ConsolidacaoParcialTest`, usava `@Nested`, tinha um oráculo incorreto no arredondamento de `2.95` e incluía uma linha contraditória/duplicada no `@CsvSource` de `tabelaDecisaoComValoresCalculados`. O oráculo foi corrigido, a linha contraditória removida (1 exclusão) e a estrutura ajustada para o tsDetect.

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
| `SuiteSemAnalise` (classe) | Declarada como `ConsolidacaoParcialTest` | Renomeada para `SuiteSemAnalise` | O perfil Maven `academico-sem-analise` inclui `br/com/academico/SuiteSemAnalise.java`. |
| `aprnQuandoMediaArredondadaEntre5E7EMenorNotaArredondadaIgual3` | Esperava `REC` para `(2.95f, 5.0f, 7.0f, 80)` com comentário de que `2.95` arredondaria para `2.9` | Esperado corrigido para `APRN` | Pela especificação (`HALF_UP` para 1 casa), `2,95` arredonda para `3,0`, resultando em média `5,0`, frequência `80 >= 75` e todas as notas `>= 3,0` (`APRN`). |
| `tabelaDecisaoComValoresCalculados` (linha `"5.5, 80, REC"`) | Passava três notas iguais `(5.5f, 5.5f, 5.5f, 80)` esperando `REC`, logo após a linha `"5.5, 80, APRN"` | Linha removida (1 exclusão) | Como o teste parametrizado repete a mesma nota nas três posições, `(5.5, 5.5, 5.5, 80)` tem todas as notas `>= 3,0` e resulta obrigatoriamente em `APRN`, já coberto na linha anterior. |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
