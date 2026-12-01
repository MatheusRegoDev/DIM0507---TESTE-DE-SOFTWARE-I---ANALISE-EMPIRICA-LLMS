# Registro de execução

- Perfil: academico-sem-especificacao
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi gerada como `ConsolidacaoParcialTest`, usava `@Nested` e continha cinco oráculos incorretos que esperavam `REPF` ou `REP` para cenários com frequência >= 75% e média em `[3.0, 5.0)`. Os oráculos foram corrigidos contra a especificação e a estrutura foi ajustada para o tsDetect.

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
| `SuiteSemEspecificacao` (classe) | Declarada como `ConsolidacaoParcialTest` | Renomeada para `SuiteSemEspecificacao` | O perfil Maven `academico-sem-especificacao` inclui `br/com/academico/SuiteSemEspecificacao.java`. |
| `roundDown`, `roundHalfUp`, `roundUp` | Esperavam `REPF` para notas `4.24`/`4.25`/`4.26` com frequência `80` | Esperado corrigido para `REC` | Com frequência >= 75% e média arredondada entre 3,0 e 4,9 (`4,2` ou `4,3`), a situação prevista é `REC`, não `REPF`. |
| `mediaExactlyThreeSufficientFreq` | Esperava `REP` para `(3f, 3f, 3f, 75)` | Esperado corrigido para `REC` | Com frequência >= 75% e média exatamente `3,0` (não menor que 3), a situação prevista é `REC`. |
| `freqSetentaECinco` | Esperava `REPF` para `(4f, 4f, 4f, 75)` | Esperado corrigido para `REC` | Frequência `75` é suficiente (`>= 75%`); com média `4,0`, a situação prevista é `REC`. |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
