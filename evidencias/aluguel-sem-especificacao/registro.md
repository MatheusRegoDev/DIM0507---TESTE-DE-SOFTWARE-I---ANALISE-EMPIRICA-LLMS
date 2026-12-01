# Registro de execução

- Perfil: aluguel-sem-especificacao
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte gerada pela IA ignorou o desconto de duração em uma expectativa de fidelidade e usava `@Nested`, que o tsDetect não conta. O oráculo foi corrigido e a estrutura ajustada para a medição.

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
| `SuiteSemEspecificacao.Fidelidade.ouroQuatroDiariasSemFidelidade` | Esperava R$ 480,00, com comentário de desconto 0% | Esperado corrigido para R$ 456,00 | Quatro diárias estão na faixa de 3–6 e recebem 5% de desconto por duração; a fidelidade OURO não se aplica porque exige 5 diárias. |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
