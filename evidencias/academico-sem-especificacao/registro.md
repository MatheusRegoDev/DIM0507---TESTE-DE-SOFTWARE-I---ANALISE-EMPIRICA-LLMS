# Registro de execução

- Perfil: academico-sem-especificacao
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi gerada como `ConsolidacaoParcialTest` com uma classe `@Nested` (`NotaValidacao`). Todos os oráculos vieram corretos; foram feitos apenas a renomeação da classe e a promoção dos métodos para o tsDetect.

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
| `SuiteSemEspecificacao` (classe) | Declarada como `ConsolidacaoParcialTest` | Renomeada para `SuiteSemEspecificacao` | O perfil Maven `academico-sem-especificacao` executa `br/com/academico/SuiteSemEspecificacao.java`. |
| Estrutura da suíte | Classe `@Nested` (`NotaValidacao`) | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
