# Registro de execução

- Perfil: aluguel-sem-codigo
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `truncada` (`motivo_termino: length`, teto de 4.096 tokens)
- Ocorrências e decisões do grupo: a resposta foi truncada no último método, que foi completado com ajuste mínimo. A suíte também tinha um oráculo incorreto no seguro básico e usava `@Nested`/`switch` com setas; os casos foram corrigidos e a estrutura ajustada para a medição.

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

Nenhum arquivo indisponível; a resposta truncada está preservada em `tentativas/001/resposta.txt`.

## Histórico de ajustes

| Caso ou método | Situação original | Alteração ou exclusão | Motivo e regra da especificação, se aplicável |
|---|---|---|---|
| `SuiteSemCodigo.FullCalculation.casoComplexo` | Resposta terminava em `afterDuracao.multiply` | Método completado com fidelidade PRATA, quilometragem, seguro e atraso | Resposta truncada pela API; o restante foi derivado da especificação e das linhas já geradas. |
| `SuiteSemCodigo.InsuranceCharges.seguroBasicoCobra25PorDiaria` | Esperava R$ 615,00 | Esperado corrigido para R$ 588,00 | 3 diárias têm desconto de duração de 5%; a IA somou as diárias sem o desconto. |
| Estrutura da suíte | Classes `@Nested` e `switch` com setas | Métodos promovidos ao nível da classe e `switch` convertido para a forma tradicional | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas nem aceita `switch` expression. Casos e asserções preservados. |
