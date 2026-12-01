# Registro de execução

- Perfil: academico-completa
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi gerada como `ConsolidacaoParcialTest`, usava `@Nested` e continha um identificador de método inválido em Java (`mediaExatamente5PermiteAPRNQuandoNotas>=3`). Foram aplicados apenas os ajustes mínimos de compilação e integração, sem alterar entradas ou asserções.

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
| `SuiteCompleta` (classe) | Declarada como `ConsolidacaoParcialTest` | Renomeada para `SuiteCompleta` | O perfil Maven `academico-completa` inclui `br/com/academico/SuiteCompleta.java`. |
| `mediaExatamente5PermiteAPRNQuandoNotas>=3` | Nome de método continha o operador `>=` (erro de sintaxe Java) | Renomeado para `mediaExatamente5PermiteAPRNQuandoNotasMaiorOuIgual3` | Ajuste mínimo de compilação; corpo e asserção preservados. |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
