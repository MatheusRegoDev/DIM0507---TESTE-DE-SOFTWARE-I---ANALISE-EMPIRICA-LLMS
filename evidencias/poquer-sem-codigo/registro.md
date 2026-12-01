# Registro de execução

- Perfil: poquer-sem-codigo
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi gerada no pacote `br.com.poquer.test` como `MaoClassificacaoTest`, usava `@Nested`, continha uma linha não compilável com `ValorCarta.OURO` seguida pela própria correção da IA (`corrected`) e criava listas com `null` usando `List.of(...)`. Foram feitos os ajustes mínimos de compilação e integração, preservando todos os casos e asserções.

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
| `SuiteSemCodigo` (pacote e classe) | `package br.com.poquer.test;` e `class MaoClassificacaoTest` | Alterado para `package br.com.poquer;` e `class SuiteSemCodigo` | O perfil Maven `poquer-sem-codigo` executa `br/com/poquer/SuiteSemCodigo.java`. |
| `prioridadeTrincaEParSobreCincoDoMesmoNaipe` | Declarava `Mao mao = criarMao(..., ValorCarta.OURO, ...)` (não compila) antes de `Mao corrected = ...` | Removida a declaração morta não compilável `mao`, mantendo `corrected` e sua asserção | `ValorCarta.OURO` não existe na API pública; a própria IA deixou um comentário corrigindo para `ValorCarta.DAMA` na linha seguinte. |
| `elementoValorNuloDeveLancarNullPointerException` e `elementoNaipeNuloDeveLancarNullPointerException` | Criavam listas com `List.of(..., null, ...)` | Substituído `List.of(...)` por `Arrays.asList(...)` nas listas com elemento nulo | `List.of` lança `NullPointerException` antes de `assertThrows` invocar `new Mao(...)`. |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
