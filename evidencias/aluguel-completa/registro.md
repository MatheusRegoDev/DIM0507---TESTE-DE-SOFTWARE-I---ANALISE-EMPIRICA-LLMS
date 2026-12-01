# Registro de execução

- Perfil: aluguel-completa
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte gerada pela IA tinha um oráculo incorreto no atraso de 4 h e usava `@Nested` e `switch` com setas, que o tsDetect não reconhece. Os casos foram corrigidos contra a especificação e a estrutura foi ajustada para a medição.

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
| `SuiteCompleta.Atraso.atraso4HorasCobraUmaDiaria` | Esperava R$ 120,00 | Esperado corrigido para R$ 240,00 | Atraso de 4 h ou mais cobra uma diária sem desconto, além da diária contratada. |
| Estrutura da suíte | Classes `@Nested` e `switch` com setas | Métodos promovidos ao nível da classe e `switch` convertido para a forma tradicional | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas nem aceita `switch` expression. Casos e asserções preservados. |
