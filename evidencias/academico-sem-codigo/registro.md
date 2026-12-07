# Registro de execução

- Perfil: academico-sem-codigo
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi gerada no pacote `br.com.academico.test` como `ConsolidacaoParcialTest` com duas classes `@Nested`. Nenhum oráculo apresentou erro; foram feitos apenas o ajuste de pacote/classe e a promoção de `@Nested` para o tsDetect.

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
| `SuiteSemCodigo` (pacote e classe) | `package br.com.academico.test;` e `class ConsolidacaoParcialTest` | Alterado para `package br.com.academico;` e `class SuiteSemCodigo` | O perfil Maven `academico-sem-codigo` executa `br/com/academico/SuiteSemCodigo.java`. |
| Estrutura da suíte | Classes `@Nested` (`NullArguments`, `InvalidDomain`) | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
