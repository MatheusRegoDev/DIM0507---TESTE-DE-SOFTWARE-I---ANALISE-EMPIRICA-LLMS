# Registro de execução

- Perfil: poquer-sem-especificacao
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi gerada como `MaoTest` com `@Nested`, redeclarava `cinco` em `tamanhoInvalido`, deixou uma linha não compilável com `ValorCarta.JOVEM` antes da própria correção da IA em `umPar` e tinha um oráculo incorreto em `copiaDefensiva`. Os ajustes mínimos foram aplicados preservando a resposta bruta.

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
| `SuiteSemEspecificacao` (classe) | Declarada como `MaoTest` | Renomeada para `SuiteSemEspecificacao` | O perfil Maven `poquer-sem-especificacao` executa `br/com/poquer/SuiteSemEspecificacao.java`. |
| `tamanhoInvalido` | Redeclarava variável local `cinco` | Renomeada a segunda ocorrência para `cincoValores` | Ajuste mínimo de compilação Java. |
| `umPar` | Inicializava `valores` com `ValorCarta.JOVEM` (inexistente) e imediatamente reatribuía com `ValorCarta.VALETE` | Removida a atribuição inicial não compilável, mantendo a atribuição com `ValorCarta.VALETE` | `ValorCarta.JOVEM` não existe na API pública; a própria IA deixou a correção na linha seguinte. |
| `copiaDefensiva` | Esperava `ClassificacaoMao.UM_PAR` para `A–2–3–4–5` de `COPAS` | Esperado corrigido para `ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE` | Cinco cartas consecutivas (`A–2–3–4–5`) do mesmo naipe classificam-se como `SEQUENCIA_DO_MESMO_NAIPE`. |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
