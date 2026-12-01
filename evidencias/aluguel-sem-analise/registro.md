# Registro de execução

- Perfil: aluguel-sem-analise
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi transcrita com o nome de classe da resposta da IA, o que impedia o Surefire de encontrá-la, e tinha quatro oráculos incorretos. O nome foi corrigido, os casos ajustados contra a especificação e a estrutura adaptada para o tsDetect.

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
| `SuiteSemAnalise` (classe) | Declarada como `CalculadoraCustoLocacaoTest` | Renomeada para `SuiteSemAnalise` | O perfil inclui `br/com/aluguelcarros/SuiteSemAnalise.java`; com outro nome de classe o Surefire não encontrava testes. |
| Cenário de 15 diárias com cliente OURO | Esperava R$ 1.275,00 | Esperado corrigido para R$ 1.377,00 | 15 diárias recebem 15% de desconto; OURO recebe mais 10% sobre o valor já descontado. |
| Cenário de 2 diárias e 250 km | Esperava R$ 460,00 | Esperado corrigido para R$ 400,00 | Franquia de 200 km; excedente de 50 km a R$ 0,80/km. |
| Cenário de 2 diárias e 800 km | Esperava R$ 1.060,00 | Esperado corrigido para R$ 1.260,00 | Excedente de 600 km a R$ 1,50/km sobre a base de R$ 360,00. |
| Cenário de atraso de 2 h | Esperava R$ 144,00 | Esperado corrigido para R$ 168,00 | Atraso de 2–3 h cobra 20% da diária por hora: 2 × R$ 24,00. |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
