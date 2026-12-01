# Registro de execução

- Perfil: poquer-completa
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi gerada com nome de classe `MaoTest` e usou `List.of(..., null, ...)` em dois testes de elemento nulo, o que lançava `NullPointerException` antes de invocar o construtor `Mao`. A classe foi renomeada para `SuiteCompleta` e as listas com elemento nulo foram trocadas para `Arrays.asList(...)`, preservando todos os casos e asserções.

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
| `SuiteCompleta` (classe) | Declarada como `MaoTest` | Renomeada para `SuiteCompleta` | O perfil Maven `poquer-completa` inclui `br/com/poquer/SuiteCompleta.java`; com outro nome de classe o Surefire não encontrava testes. |
| `deveLancarNullPointerExceptionQuandoAlgumValorEhNulo` e `deveLancarNullPointerExceptionQuandoAlgumNaipeEhNulo` | Criavam listas com `List.of(..., null, ...)` | Substituído `List.of(...)` por `Arrays.asList(...)` nas listas com elemento nulo | `List.of` não aceita `null` e lançava `NullPointerException` antes de `assertThrows` executar `new Mao(...)`. A especificação exige que `Mao` rejeite elemento nulo com `NullPointerException`. |
