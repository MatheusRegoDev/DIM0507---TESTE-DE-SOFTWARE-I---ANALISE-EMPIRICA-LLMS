# Registro de execução

- Perfil: poquer-sem-codigo
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi gerada no pacote `br.com.poquer.test` como `MaoTest` com `@Nested` e redeclarou as variáveis locais `cinco` e `quatro` no mesmo escopo em `deveLancarIllegalArgumentExceptionQuandoTamanhoDiferenteDeCinco`. Todos os oráculos vieram corretos; foram feitos apenas os ajustes mínimos de compilação e integração.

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
| `SuiteSemCodigo` (pacote e classe) | `package br.com.poquer.test;` e `class MaoTest` | Alterado para `package br.com.poquer;` e `class SuiteSemCodigo` | O perfil Maven `poquer-sem-codigo` executa `br/com/poquer/SuiteSemCodigo.java`. |
| `deveLancarIllegalArgumentExceptionQuandoTamanhoDiferenteDeCinco` | Redeclarava variáveis locais `cinco` e `quatro` no mesmo método | Renomeado o segundo par para `cincoValores` e `quatroNaipes` | Ajuste mínimo de compilação Java; entradas e asserções preservadas. |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
