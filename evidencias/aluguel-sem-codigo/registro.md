# Registro de execução

- Perfil: aluguel-sem-codigo
- Consulta e tentativas: [metadados](tentativas/001/metadados.json) e [resposta bruta](tentativas/001/resposta.txt)
- Estado final da geração: `ok` (`motivo_termino: stop`)
- Ocorrências e decisões do grupo: a suíte foi gerada no pacote `br.com.aluguelcarros.test` como `CalculadoraCustoLocacaoTest` com `@Nested` e continha cinco oráculos incorretos (dois ignorando o desconto de 5% em 3–4 diárias e três cobrando 20% fixos de atraso em vez de 20% por hora). Os oráculos foram corrigidos contra a especificação e a estrutura foi ajustada para o tsDetect.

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
| `SuiteSemCodigo` (pacote e classe) | `package br.com.aluguelcarros.test;` e `class CalculadoraCustoLocacaoTest` | Alterado para `package br.com.aluguelcarros;` e `class SuiteSemCodigo` | O perfil Maven `aluguel-sem-codigo` executa `br/com/aluguelcarros/SuiteSemCodigo.java`. |
| `ouroQuatroDiariasNaoAplicaFidelidade` | Esperava `720.00` (0% de duração) | Corrigido para `684.00` | 4 diárias pertencem à faixa 3–6 e recebem 5% de desconto por duração (`720 × 0,95 = 684,00`). |
| `seguroCompleto` | Esperava `975.00` para 3 diárias SUV + seguro completo | Corrigido para `933.00` | 3 diárias SUV recebem 5% de desconto (`798,00`), mais seguro `135,00 = 933,00`. |
| `atrasoDuasHorasVintePorCento` e `atrasoTresHorasVintePorCento` | Esperavam `144.00` em ambos os casos (20% fixos) | Corrigidos para `168.00` (2 h) e `192.00` (3 h) | A especificação cobra 20% da diária bruta **por hora** em atrasos de 2–3 h (`2 × 24 = 48` e `3 × 24 = 72`). |
| `exemploCompleto` | Esperava `2380.40` somando apenas `56.00` de atraso para 3 h | Corrigido para `2492.40` | Atraso de 3 h em SUV (R$ 280) cobra `3 × 20% × 280 = 168,00` (`1814,40 + 360 + 150 + 168 = 2492,40`). |
| Estrutura da suíte | Classes `@Nested` | Métodos promovidos ao nível da classe | Ajuste de integração para o parser do tsDetect, que não conta métodos de classes internas. Casos e asserções preservados. |
