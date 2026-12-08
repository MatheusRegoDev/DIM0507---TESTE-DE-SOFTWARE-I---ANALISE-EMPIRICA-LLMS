# Relatório da atividade com LLMs

Relatório consolidado do estudo empírico de geração de testes unitários JUnit 5 com LLM (Groq Free / `openai/gpt-oss-120b`) sob quatro condições experimentais nos domínios de aluguel de carros, mão de pôquer e consolidação acadêmica. Todos os títulos, perfis e colunas do modelo oficial foram preservados; `0` indica contagem efetivamente nula e `ND` indica dado não aplicável ou indisponível, com justificativa.

## Identificação e ambiente

- Integrantes: Geraldo Lucas, Marcelo José e Matheus Rodrigues
- artifactId: GeraldoLucas-MarceloJose-MatheusRodrigues
- Java: OpenJDK 21.0.13.1 (compilação configurada para `--release 17` no `pom.xml`; container Docker do projeto padronizado em `maven:3.9-eclipse-temurin-17`)
- Maven: 3.9.x (via Maven Wrapper `./mvnw`)
- Sistema operacional: Ubuntu Linux x86_64 (kernel 7.0.0-44-generic)

## Reprodução das consultas por API

- Configuração oficial: Groq Free, `openai/gpt-oss-120b`
- Python: 3.14.4
- Plano congelado: [manifesto](plano-llm/manifesto.json)
- Ordem, tentativas e metadados: [log da API](evidencias/eventos.jsonl)
- Comando utilizado: `python3 scripts/gerar_testes_llm.py gerar`
- Instruções de acesso, validação e reprodução: [guia do projeto](docs/consulta-llm.md)
- Incidentes e desvios observados:
  - **1ª tentativa (bloqueada por cota da API):** antes do congelamento final, o tamanho das análises iniciais excedeu o teto de 8.000 TPM da Groq Free (`HTTP 413` em `poquer-completa` com 8.867 tokens e truncamento em `aluguel-sem-especificacao`). As análises foram condensadas, corrigidas e recongeladas (detalhes na seção seguinte).
  - **Execução oficial final (plano recongelado):** todos os 12 perfis concluíram com estado `ok` (`motivo_termino: stop`), sem truncamentos nem `HTTP 413`, variando entre **2.763** e **7.447 tokens totais** por chamada (tabela abaixo). Houve apenas 1 `HTTP 429` transitório na tentativa 1 de `aluguel-sem-analise` e de `poquer-completa`, recuperado automaticamente pelo script na tentativa 2 via `Retry-After`.
  - **Ajustes mínimos de compilação e oráculos na integração:** houve ajustes pontuais de compilação/API em 7 perfis e **10 correções de oráculo** contra a especificação distribuídas em 4 perfis (`aluguel-completa`: 3; `aluguel-sem-codigo`: 5; `aluguel-sem-analise`: 1; `poquer-sem-especificacao`: 1), enquanto todas as 4 suítes de `academico` compilaram e passaram com **0 erros**. O detalhamento caso a caso está na tabela de ajustes abaixo e em cada `evidencias/<perfil>/registro.md` (com as respostas brutas intactas em `tentativas/NNN/resposta.txt`).
  - **Compatibilidade com o tsDetect:** nas suítes com `@Nested` ou `switch` expression com setas (`->`), removemos as classes internas `@Nested` (movendo seus métodos de teste para o nível principal da suíte) e convertemos o `switch` ao formato tradicional, mantendo intactos todos os casos e asserções.

### Consumo real e estabilidade das chamadas na API (`evidencias/eventos.jsonl`)

| Perfil | Tentativas | HTTP | Tokens de entrada | Tokens de saída | Total de tokens | Estado final |
|---|---:|---|---:|---:|---:|---|
| aluguel-completa | 1 | 200 | 4.071 | 3.262 | 7.333 | `ok` (`stop`) |
| aluguel-sem-codigo | 1 | 200 | 2.751 | 3.670 | 6.421 | `ok` (`stop`) |
| aluguel-sem-especificacao | 1 | 200 | 3.628 | 3.819 | 7.447 | `ok` (`stop`) |
| aluguel-sem-analise | 2 | 429 → 200 | 2.086 | 3.108 | 5.194 | `ok` (`stop`) |
| poquer-completa | 2 | 429 → 200 | 3.545 | 2.889 | 6.434 | `ok` (`stop`) |
| poquer-sem-codigo | 1 | 200 | 2.545 | 2.692 | 5.237 | `ok` (`stop`) |
| poquer-sem-especificacao | 1 | 200 | 3.197 | 3.040 | 6.237 | `ok` (`stop`) |
| poquer-sem-analise | 1 | 200 | 1.652 | 2.421 | 4.073 | `ok` (`stop`) |
| academico-completa | 1 | 200 | 3.060 | 2.924 | 5.984 | `ok` (`stop`) |
| academico-sem-codigo | 1 | 200 | 2.532 | 2.793 | 5.325 | `ok` (`stop`) |
| academico-sem-especificacao | 1 | 200 | 2.726 | 2.249 | 4.975 | `ok` (`stop`) |
| academico-sem-analise | 1 | 200 | 1.110 | 1.653 | 2.763 | `ok` (`stop`) |

### Detalhamento real dos erros de compilação e oráculos corrigidos na integração

*(Além da renomeação padrão de pacote/classe para o nome esperado pelo perfil Maven e da remoção de `@Nested` para o tsDetect, todos os demais ajustes de código e oráculo estão listados integralmente abaixo.)*

| Perfil | Tipo | Método JUnit | O que a IA gerou | Ajuste aplicado | Motivo / regra da especificação |
|---|---|---|---|---|---|
| aluguel-completa | Compilação | `atrasoNegativoThrowsIAE` | Tipo `Executive` | Corrigido para `Executable` | Erro de digitação na interface funcional do JUnit 5. |
| aluguel-completa | Compilação | `desconto15PorcentoA partirDe15Diarias` | Espaço no identificador | `desconto15PorcentoAPartirDe15Diarias` | Sintaxe inválida em nome de método Java. |
| aluguel-completa | Compilação | `escalaSempre2Casas` | `total.roundingMode()` | Linha removida (mantido `total.scale()`) | `BigDecimal` não possui método `roundingMode()`. |
| aluguel-completa | Oráculo | `dentroDaFranquiaSemCusto` | `360.00` (3 diárias econ.) | Corrigido para `342.00` | Faixa 3–6 diárias aplica 5% de desconto (`360 × 0,95`). |
| aluguel-completa | Oráculo | `seguroCompletoValorCorreto` | `975.00` (3 diárias SUV + seguro) | Corrigido para `933.00` | 5% de duração (`840 × 0,95 = 798`) + seguro `135 = 933,00`. |
| aluguel-completa | Oráculo | `atrasoMuitoAltoCobraUmaDiariaInteiraMesmoComDescontos` | `660.00` (5 diárias econ., aplicou 10%) | Corrigido para `690.00` | 5 diárias recebem 5% (`570`) + 1 diária de atraso (`120`) = `690,00`. |
| aluguel-sem-codigo | Oráculo | `ouroQuatroDiariasNaoAplicaFidelidade` | `720.00` (4 diárias, 0% duração) | Corrigido para `684.00` | 4 diárias recebem 5% de duração (`720 × 0,95 = 684,00`). |
| aluguel-sem-codigo | Oráculo | `seguroCompleto` | `975.00` (3 diárias SUV + seguro) | Corrigido para `933.00` | 5% de duração (`798`) + seguro (`135`) = `933,00`. |
| aluguel-sem-codigo | Oráculo | `atrasoDuasHorasVintePorCento` | `144.00` (20% fixo) | Corrigido para `168.00` | Atraso 2–3 h cobra 20% **por hora** (`120 + 2 × 24 = 168,00`). |
| aluguel-sem-codigo | Oráculo | `atrasoTresHorasVintePorCento` | `144.00` (20% fixo) | Corrigido para `192.00` | Atraso 3 h cobra `3 × 20% × 120 = 72` (`120 + 72 = 192,00`). |
| aluguel-sem-codigo | Oráculo | `exemploCompleto` | `2380.40` (atraso 3 h = `56.00`) | Corrigido para `2492.40` | Atraso 3 h em SUV = `3 × 20% × 280 = 168,00` (`1814,40 + 360 + 150 + 168`). |
| aluguel-sem-especificacao | Compilação | `escalaEArredondamento` | `total.roundingMode()` | Linha removida | `BigDecimal` não possui método `roundingMode()`. |
| aluguel-sem-analise | Oráculo | `calculaValorDiariasComDescontoDuracao` | `"6, SUV, 1512.00"` (aplicou 10%) | Corrigido para `1596.00` | 6 diárias pertencem à faixa 3–6 (5%: `6 × 280 × 0,95 = 1596,00`). |
| poquer-completa | Compilação | `tamanhoInvalido` | Redeclaração de `cinco` e `quatro` | Renomeados para `cincoValores` / `quatroNaipes` | Variáveis duplicadas no mesmo escopo Java. |
| poquer-sem-codigo | Compilação | `deveLancarIllegalArgumentExceptionQuandoTamanhoDiferenteDeCinco` | Redeclaração de `cinco` e `quatro` | Renomeados para `cincoValores` / `quatroNaipes` | Variáveis duplicadas no mesmo escopo Java. |
| poquer-sem-especificacao | Compilação | `tamanhoInvalido` | Redeclaração de `cinco` | Renomeada para `cincoValores` | Variável duplicada no mesmo escopo Java. |
| poquer-sem-especificacao | Compilação | `umPar` | `ValorCarta.JOVEM` (inexistente) | Removida linha morta antes de `ValorCarta.VALETE` | Enum inexistente; a própria IA já corrigia na linha seguinte. |
| poquer-sem-especificacao | Oráculo | `copiaDefensiva` | `UM_PAR` para `A–2–3–4–5` de `COPAS` | Corrigido para `SEQUENCIA_DO_MESMO_NAIPE` | 5 cartas consecutivas (`A–2–3–4–5`) do mesmo naipe formam sequência do mesmo naipe. |
| poquer-sem-analise | Execução | `elementoNulo` | `List.of(..., null, ...)` | Substituído por `Arrays.asList(...)` | `List.of` lança `NullPointerException` antes de invocar `new Mao(...)`. |

## Análises anteriores às consultas

As análises caixa-preta (classes de equivalência, valores-limite e tabelas de decisão) e caixa-branca (obrigações de cobertura de decisões, ramos e curto-circuitos) das três funcionalidades foram elaboradas antes do congelamento do plano e estão registradas nos arquivos abaixo:

- [Aluguel](analises/aluguel.md)
- [Pôquer](analises/poquer.md)
- [Acadêmico](analises/academico.md)

### Problema na geração via API Groq e ajustes realizados antes do congelamento final

- **Bloqueio por cota (`HTTP 413`):** antes do congelamento final, a primeira tentativa de geração (`python3 scripts/gerar_testes_llm.py gerar`) produziu os quatro perfis de `aluguel` (com truncamento por limite de tokens em `aluguel-sem-especificacao`) e falhou em `poquer-completa` com **`HTTP 413` (`rate_limit_exceeded` / `Request too large`)**. A Groq Free limita o modelo `openai/gpt-oss-120b` a **8.000 tokens por minuto (TPM)**, mas a requisição somou **8.867 tokens** (~4.771 de entrada para `poquer-completa.md` com 18.805 bytes + 4.096 de `max_completion_tokens`).
- **Defeitos encontrados nas análises anteriores:** além do tamanho excessivo (`analises/poquer.md` com 14.711 bytes e `analises/aluguel.md` com 12.029 bytes), havia um pipe `||` não escapado em `analises/poquer.md` (linha 96) que truncava a obrigação de cobertura de `naipes.size() != 5`, inconsistências na tabela de decisão de `analises/academico.md` (falta do `|` inicial no cabeçalho e limites incorretos `<= 7,0` e `<= 3,0` nas regras R5–R7) e textos residuais de orientação fictícia.

**Soluções aplicadas (sem alterar parâmetros do script nem violar o protocolo):**

1. **Condensação das três análises (`analises/`):** removemos redundâncias preservando integralmente classes de equivalência, valores-limite, tabelas de decisão e obrigações caixa-branca. Os prompts completos caíram de 18,4 KB para **13,7 KB** (`aluguel-completa.md`), de 18,8 KB para **11,7 KB** (`poquer-completa.md`) e para **9,2 KB** (`academico-completa.md`), ficando confortavelmente abaixo de 8.000 TPM.
2. **Correção estrutural das tabelas:** substituímos `||` por "ou" nas células Markdown, corrigimos a tabela de decisão de `academico.md` e explicitamos os curto-circuitos de tamanho em `Mao` e o uso de listas compatíveis com `null` (`Arrays.asList`).
3. **Recongelamento íntegro:** recriamos `plano-llm/` do zero com `python3 scripts/gerar_testes_llm.py preparar` e validamos com `python3 scripts/gerar_testes_llm.py verificar` (`Configuração e 12 prompts conferidos.`), mantendo correspondência 1:1 entre `analises/`, `plano-llm/analises/` e `evidencias/plano.json`.
4. **Reexecução oficial limpa em `evidencias/`:** executamos `python3 scripts/gerar_testes_llm.py gerar` sobre o novo plano, obtendo **12/12 perfis `ok` (`motivo_termino: stop`)**, sem `HTTP 413` e sem truncamentos (apenas dois `HTTP 429` transitórios recuperados automaticamente).

## Execuções e evidências

| Perfil | Comando executado | Resultado da execução e justificativa, se necessário | Registro |
|---|---|---|---|
| aluguel-completa | `./mvnw -o -Paluguel-completa,medir,tsdetect verify > evidencias/aluguel-completa/execucao.log 2>&1` | BUILD SUCCESS: 28 testes, 0 falhas, 0 erros, 0 ignorados. Ajustes de nome/compilação, 3 oráculos corrigidos e remoção de `@Nested`. | [registro](evidencias/aluguel-completa/registro.md) |
| aluguel-sem-codigo | `./mvnw -o -Paluguel-sem-codigo,medir,tsdetect verify > evidencias/aluguel-sem-codigo/execucao.log 2>&1` | BUILD SUCCESS: 29 testes, 0 falhas, 0 erros, 0 ignorados. Ajustes de pacote/classe, 5 oráculos corrigidos e remoção de `@Nested`. | [registro](evidencias/aluguel-sem-codigo/registro.md) |
| aluguel-sem-especificacao | `./mvnw -o -Paluguel-sem-especificacao,medir,tsdetect verify > evidencias/aluguel-sem-especificacao/execucao.log 2>&1` | BUILD SUCCESS: 35 testes, 0 falhas, 0 erros, 0 ignorados. Renomeada a classe, removida chamada inexistente `roundingMode()` e ajustado `switch` para o tsDetect. | [registro](evidencias/aluguel-sem-especificacao/registro.md) |
| aluguel-sem-analise | `./mvnw -o -Paluguel-sem-analise,medir,tsdetect verify > evidencias/aluguel-sem-analise/execucao.log 2>&1` | BUILD SUCCESS: 29 testes, 0 falhas, 0 erros, 0 ignorados. Gerada na tentativa 2 após HTTP 429; renomeada a classe, 1 oráculo corrigido e remoção de `@Nested`. | [registro](evidencias/aluguel-sem-analise/registro.md) |
| poquer-completa | `./mvnw -o -Ppoquer-completa,medir,tsdetect verify > evidencias/poquer-completa/execucao.log 2>&1` | BUILD SUCCESS: 18 testes, 0 falhas, 0 erros, 0 ignorados. Gerada na tentativa 2 após HTTP 429; renomeada a classe, variáveis redeclaradas ajustadas e remoção de `@Nested`. | [registro](evidencias/poquer-completa/registro.md) |
| poquer-sem-codigo | `./mvnw -o -Ppoquer-sem-codigo,medir,tsdetect verify > evidencias/poquer-sem-codigo/execucao.log 2>&1` | BUILD SUCCESS: 19 testes, 0 falhas, 0 erros, 0 ignorados. Ajustes de pacote/classe, variáveis redeclaradas ajustadas e remoção de `@Nested`. | [registro](evidencias/poquer-sem-codigo/registro.md) |
| poquer-sem-especificacao | `./mvnw -o -Ppoquer-sem-especificacao,medir,tsdetect verify > evidencias/poquer-sem-especificacao/execucao.log 2>&1` | BUILD SUCCESS: 18 testes, 0 falhas, 0 erros, 0 ignorados. Renomeada a classe, ajustes de compilação (`cinco`, `ValorCarta.JOVEM`), 1 oráculo corrigido e remoção de `@Nested`. | [registro](evidencias/poquer-sem-especificacao/registro.md) |
| poquer-sem-analise | `./mvnw -o -Ppoquer-sem-analise,medir,tsdetect verify > evidencias/poquer-sem-analise/execucao.log 2>&1` | BUILD SUCCESS: 17 testes, 0 falhas, 0 erros, 0 ignorados. Renomeada a classe, `List.of(..., null)` trocado por `Arrays.asList` e remoção de `@Nested`. | [registro](evidencias/poquer-sem-analise/registro.md) |
| academico-completa | `./mvnw -o -Pacademico-completa,medir,tsdetect verify > evidencias/academico-completa/execucao.log 2>&1` | BUILD SUCCESS: 26 testes, 0 falhas, 0 erros, 0 ignorados. Apenas renomeação da classe para `SuiteCompleta`. | [registro](evidencias/academico-completa/registro.md) |
| academico-sem-codigo | `./mvnw -o -Pacademico-sem-codigo,medir,tsdetect verify > evidencias/academico-sem-codigo/execucao.log 2>&1` | BUILD SUCCESS: 29 testes, 0 falhas, 0 erros, 0 ignorados. Ajustes de pacote/classe e remoção de `@Nested`. | [registro](evidencias/academico-sem-codigo/registro.md) |
| academico-sem-especificacao | `./mvnw -o -Pacademico-sem-especificacao,medir,tsdetect verify > evidencias/academico-sem-especificacao/execucao.log 2>&1` | BUILD SUCCESS: 28 testes, 0 falhas, 0 erros, 0 ignorados. Renomeada a classe e remoção de `@Nested`. | [registro](evidencias/academico-sem-especificacao/registro.md) |
| academico-sem-analise | `./mvnw -o -Pacademico-sem-analise,medir,tsdetect verify > evidencias/academico-sem-analise/execucao.log 2>&1` | BUILD SUCCESS: 16 testes, 0 falhas, 0 erros, 0 ignorados. Renomeada a classe e remoção de `@Nested`. | [registro](evidencias/academico-sem-analise/registro.md) |

### Remoção de `@Nested` na integração com o tsDetect

- **Limitação da ferramenta:** o adaptador do tsDetect contabiliza apenas métodos declarados diretamente na classe de topo (`typeDeclaration.getMethods()`), fazendo suítes organizadas com `@Nested` retornarem `NumberOfMethods = 0` e falharem com *"Arquivo sem testes reconhecidos pelo tsDetect"*. O parser também não aceita `switch` expression com setas (`->`).
- **Política uniforme aplicada:** em todas as condições afetadas, removemos as classes internas `@Nested` (movendo seus métodos de teste para o nível principal da suíte) e convertemos `switch` com setas para `switch` tradicional, sem remover nem alterar nenhum caso ou asserção. As respostas brutas originais seguem intactas em `evidencias/<perfil>/tentativas/NNN/resposta.txt`.

## Métricas por perfil

Métricas coletadas na execução offline das doze suítes: totais do Surefire (sem exclusões prévias), cobertura de linhas e ramos da classe principal segundo o XML do JaCoCo e pontuação de mutação do PIT considerando estritamente `KILLED` sobre o total de mutantes reportados.

| Perfil | Testes no Surefire | Falhas | Erros | Ignorados | Exclusões | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | SURVIVED | NO_COVERAGE | TIMED_OUT | Outros estados |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| aluguel-completa | 28 | 0 | 0 | 0 | 0 | 54/54 | 46/48 | 35/40 | 5 | 0 | 0 | nenhum |
| aluguel-sem-codigo | 29 | 0 | 0 | 0 | 0 | 54/54 | 47/48 | 36/40 | 4 | 0 | 0 | nenhum |
| aluguel-sem-especificacao | 35 | 0 | 0 | 0 | 0 | 54/54 | 48/48 | 36/40 | 4 | 0 | 0 | nenhum |
| aluguel-sem-analise | 29 | 0 | 0 | 0 | 0 | 54/54 | 45/48 | 36/40 | 4 | 0 | 0 | nenhum |
| poquer-completa | 18 | 0 | 0 | 0 | 0 | 45/45 | 46/46 | 36/36 | 0 | 0 | 0 | nenhum |
| poquer-sem-codigo | 19 | 0 | 0 | 0 | 0 | 45/45 | 46/46 | 36/36 | 0 | 0 | 0 | nenhum |
| poquer-sem-especificacao | 18 | 0 | 0 | 0 | 0 | 45/45 | 46/46 | 36/36 | 0 | 0 | 0 | nenhum |
| poquer-sem-analise | 17 | 0 | 0 | 0 | 0 | 45/45 | 46/46 | 36/36 | 0 | 0 | 0 | nenhum |
| academico-completa | 26 | 0 | 0 | 0 | 0 | 22/23 | 22/22 | 26/27 | 1 | 0 | 0 | nenhum |
| academico-sem-codigo | 29 | 0 | 0 | 0 | 0 | 22/23 | 22/22 | 26/27 | 1 | 0 | 0 | nenhum |
| academico-sem-especificacao | 28 | 0 | 0 | 0 | 0 | 22/23 | 22/22 | 27/27 | 0 | 0 | 0 | nenhum |
| academico-sem-analise | 16 | 0 | 0 | 0 | 0 | 22/23 | 21/22 | 17/27 | 10 | 0 | 0 | nenhum |

## Test smells por perfil

Contagens de métodos reconhecidos e ocorrências positivas extraídas do `summary.json` gerado pelo tsDetect para cada perfil:

| Perfil | Métodos reconhecidos | Total de ocorrências | Tipos e contagens | Evidência ou justificativa de ND |
|---|---|---|---|---|
| aluguel-completa | 28 | 29 | Lazy Test 28; Magic Number Test 1 | [summary.json](evidencias/aluguel-completa/tsdetect/summary.json) |
| aluguel-sem-codigo | 29 | 52 | Lazy Test 29; Magic Number Test 23 | [summary.json](evidencias/aluguel-sem-codigo/tsdetect/summary.json) |
| aluguel-sem-especificacao | 29 | 33 | Assertion Roulette 1; Conditional Test Logic 1; Lazy Test 29; Magic Number Test 2 | [summary.json](evidencias/aluguel-sem-especificacao/tsdetect/summary.json) |
| aluguel-sem-analise | 22 | 23 | Lazy Test 22; Magic Number Test 1 | [summary.json](evidencias/aluguel-sem-analise/tsdetect/summary.json) |
| poquer-completa | 18 | 17 | Assertion Roulette 2; Conditional Test Logic 1; Eager Test 1; Lazy Test 13 | [summary.json](evidencias/poquer-completa/tsdetect/summary.json) |
| poquer-sem-codigo | 19 | 13 | Assertion Roulette 1; Lazy Test 12 | [summary.json](evidencias/poquer-sem-codigo/tsdetect/summary.json) |
| poquer-sem-especificacao | 18 | 6 | Assertion Roulette 2; Eager Test 1; Lazy Test 3 | [summary.json](evidencias/poquer-sem-especificacao/tsdetect/summary.json) |
| poquer-sem-analise | 17 | 15 | Assertion Roulette 3; Lazy Test 12 | [summary.json](evidencias/poquer-sem-analise/tsdetect/summary.json) |
| academico-completa | 21 | 25 | Assertion Roulette 1; Eager Test 1; Lazy Test 23 | [summary.json](evidencias/academico-completa/tsdetect/summary.json) |
| academico-sem-codigo | 29 | 0 | nenhum | [summary.json](evidencias/academico-sem-codigo/tsdetect/summary.json) |
| academico-sem-especificacao | 23 | 23 | Lazy Test 23 | [summary.json](evidencias/academico-sem-especificacao/tsdetect/summary.json) |
| academico-sem-analise | 11 | 28 | Assertion Roulette 6; IgnoredTest 11; Lazy Test 11 | [summary.json](evidencias/academico-sem-analise/tsdetect/summary.json) |

### Como interpretar as colunas e os tipos de Test Smells

- **`Métodos reconhecidos`:** quantidade de métodos de teste declarados diretamente na classe analisada estaticamente pelo tsDetect. Pode ser menor que `Testes no Surefire` quando há métodos `@ParameterizedTest`, pois o Surefire conta cada execução do `@CsvSource` enquanto o tsDetect conta apenas o método declarado (ex.: `academico-completa` executou 26 testes no Surefire em 21 métodos declarados).
- **`Total de ocorrências`:** soma de todas as detecções positivas entre os 21 tipos de test smells monitorados pelo tsDetect. Pode superar o número de métodos porque um mesmo método pode acumular mais de um smell (ex.: `aluguel-sem-codigo` soma `29 Lazy Test + 23 Magic Number Test = 52 ocorrências` em 29 métodos).
- **Tipos observados nas doze suítes:**
  - **`Lazy Test`:** vários métodos de teste invocam o mesmo método de produção (comum nas três classes analisadas por exporem um único ponto de entrada público, tornando-o pouco discriminante isoladamente).
  - **`Magic Number Test`:** uso de literais numéricos diretamente nas asserções sem constante ou explicação (destaque em `aluguel-sem-codigo` com 23 ocorrências via `bd(double)`).
  - **`Assertion Roulette`:** múltiplas asserções no mesmo método sem mensagem descritiva, dificultando identificar qual falhou.
  - **`Conditional Test Logic`:** presença de estruturas condicionais ou laços (`if`, `switch`, `for`) dentro do código de teste.
  - **`Eager Test`:** um único método de teste verifica múltiplos comportamentos ou chamadas independentes em conjunto.
  - **`IgnoredTest`:** teste marcado como ignorado/desabilitado — as 11 ocorrências em `academico-sem-analise` constituem falso positivo do detector legado do tsDetect para métodos JUnit 5 com prefixo `test...` combinados a `@DisplayName` (o Surefire executou 16/16 com 0 ignorados).

## Comparação entre condições

Diferenças em pontos percentuais (`Completa` menos cada condição de ablação), calculadas a partir das frações exatas com arredondamento apenas no resultado final:

| Funcionalidade | Comparação | Δ linhas (pp) | Δ ramos (pp) | Δ mutação (pp) | Justificativa para ND |
|---|---|---|---|---|---|
| aluguel | Completa − Sem código | 0,0 | -2,1 | -2,5 | não se aplica |
| aluguel | Completa − Sem especificação | 0,0 | -4,2 | -2,5 | não se aplica |
| aluguel | Completa − Sem análise | 0,0 | +2,1 | -2,5 | não se aplica |
| poquer | Completa − Sem código | 0,0 | 0,0 | 0,0 | não se aplica |
| poquer | Completa − Sem especificação | 0,0 | 0,0 | 0,0 | não se aplica |
| poquer | Completa − Sem análise | 0,0 | 0,0 | 0,0 | não se aplica |
| academico | Completa − Sem código | 0,0 | 0,0 | 0,0 | não se aplica |
| academico | Completa − Sem especificação | 0,0 | 0,0 | -3,7 | não se aplica |
| academico | Completa − Sem análise | 0,0 | +4,5 | +33,3 | não se aplica |

### Como interpretar os deltas (`pp`) e principais destaques

- **Sinal positivo (`+`):** a condição `Completa` superou a ablação — ou seja, **remover aquele bloco piorou a suíte**.
  - Maior destaque do experimento: em `academico`, `Completa − Sem análise` resultou em **`+4,5 pp` em ramos** (`22/22` vs. `21/22`) e **`+33,3 pp` em mutação** (`26/27` vs. `17/27`), comprovando o impacto direto da análise de valor-limite do grupo.
  - Em `aluguel`, `Completa − Sem análise` também trouxe ganho de **`+2,1 pp` em ramos** (`46/48` vs. `45/48`), pois sem análise a IA perdeu 3 ramos de curto-circuito em fidelidade (`PRATA`/`OURO`).
- **Sinal negativo (`−`):** a ablação superou a `Completa` naquela métrica.
  - `Sem especificação` venceu `Completa` em `aluguel` (`−4,2 pp` em ramos: `48/48` vs. `46/48`; `−2,5 pp` em mutação: `36/40` vs. `35/40`) e em `academico` (`−3,7 pp` em mutação: `27/27` vs. `26/27`), porque o prompt mais enxuto (Código + Análise, sem redundância textual da especificação) levou a LLM a cobrir mais fronteiras exatas (`L64` em aluguel e `L37` em acadêmico).
  - Em `aluguel`, `Sem análise` superou `Completa` em 1 mutante (`−2,5 pp`: `36/40` vs. `35/40`) unicamente por ter testado as fronteiras `6` e `14` via `@CsvSource`, embora tenha perdido em ramos (`+2,1 pp` para `Completa`).
- **Zero (`0,0`):** empate exato entre as condições — ocorreu em **linhas** nos três domínios (todas as 12 suítes atingiram o teto executável: `54/54`, `45/45` e `22/23`) e em **todas as métricas de `poquer`** (saturação em 100%, onde o diferencial da análise aparece apenas qualitativamente, na `Discussão`).
- **Comparação principal (`Completa − Sem análise`):** isola o ganho exclusivo do trabalho de engenharia de testes feito pelo grupo, mantendo idênticos o código-fonte e a especificação oficial.

## Discussão

Análise qualitativa e quantitativa por funcionalidade, comparando as quatro suítes lado a lado, o efeito da análise do grupo, os test smells observados, os mutantes sobreviventes e as melhorias propostas.

### Aluguel de carros (`CalculadoraCustoLocacao`)

- **Compilação e oráculos:** todas as quatro suítes encerraram com `motivo_termino: stop`, mas três exigiram correção de oráculos contra a especificação:
  - `aluguel-completa`: ajustes de compilação (`Executive`, espaço em `desconto15PorcentoA partirDe15Diarias` e chamada inexistente `total.roundingMode()`) e **3 oráculos** errando o desconto de 5% em 3–6 diárias (`dentroDaFranquiaSemCusto`: `360.00 → 342.00`; `seguroCompletoValorCorreto`: `975.00 → 933.00`; `atrasoMuitoAltoCobraUmaDiariaInteiraMesmoComDescontos`: `660.00 → 690.00`).
  - `aluguel-sem-codigo`: **5 erros de oráculo** — dois omitindo o desconto de 5% em 3–4 diárias e três aplicando 20% fixos de atraso em vez de 20% **por hora** (`atrasoDuasHorasVintePorCento`, `atrasoTresHorasVintePorCento` e `exemploCompleto`), evidenciando que a falta do código-fonte dificultou desambiguar a fórmula multiplicativa de atraso.
  - `aluguel-sem-especificacao`: **0 erros de oráculo** (apenas remoção de `total.roundingMode()` e conversão do `switch`).
  - `aluguel-sem-analise`: **1 erro de oráculo** no `@CsvSource` (`"6, SUV, 1512.00"` → `1596.00`, aplicando 10% em vez de 5%).
- **Métricas e efeito da análise (`Completa − Sem análise`):**
  - Todas cobriram **54/54 linhas (100%)**. Em ramos: `Sem especificação` **48/48 (100%)**, `Sem código` **47/48**, `Completa` **46/48** e `Sem análise` **45/48**.
  - A análise do grupo gerou **+2,1 pp em ramos** (`SuiteSemAnalise` perdeu 3 ramos de curto-circuito em fidelidade `PRATA`/`OURO`, linhas 83 e 87), mas **−2,5 pp em mutação** (`35/40` vs. `36/40`) porque `SuiteSemAnalise.calculaValorDiariasComDescontoDuracao` testou as fronteiras exatas `6` e `14` (matando `L64` e `L68`), enquanto `SuiteCompleta` usou valores internos (`5` e `10`).
- **Mutantes sobreviventes (equivalente vs. matáveis):** todos são `ConditionalsBoundaryMutator`, com uma distinção decisiva:
  - **1 mutante equivalente (impossível de matar):** na **linha 103** (`if (quilometrosExcedentes <= 0)` → `< 0`), quando `quilometrosExcedentes == 0`, o original atribui `BigDecimal.ZERO`, enquanto o mutante entra no `else` (`0 <= 100`) e calcula `0 × 0,80 = 0,00`, retornando exatamente o mesmo valor e escala após `setScale(2, RoundingMode.HALF_UP)` para qualquer entrada. Isso explica por que sobreviveu nas 4 suítes e fixa o **teto matável real em 39/40 (97,5%)**.
  - **5 mutantes não equivalentes (matáveis):** `L110` (`<= 100`) e `L114` (`<= 300`) sobreviveram nas 4 suítes porque nenhuma testou excedentes exatos de `100` e `300` km (usaram `201`, `250`, `350`, `401`, `500` km); `L64` (`<= 6`) sobreviveu só em `Completa`; `L68` (`<= 14`) sobreviveu em `Completa`, `Sem código` e `Sem especificação`; e `L83` (`PRATA && numeroDiarias >= 7`) sobreviveu só em `Sem análise`.
- **Test smells:** `Lazy Test` ocorreu em 100% dos métodos reconhecidos (esperado por haver um único método público `calcularCustoLocacao`). O principal desvio foi `aluguel-sem-codigo` com **23 `Magic Number Test`** (vs. 1–2 nas demais) pelo helper `bd(double)` receber literais numéricos nas asserções (`assertEquals(bd(120.00), total)`). `aluguel-sem-especificacao` também teve 1 `Conditional Test Logic` (`switch` em `custoSeguro`) e 1 `Assertion Roulette` (`escalaEArredondamento`).
- **Melhorias propostas:** adicionar testes exatos nos limites matáveis de excedente (`100` e `300` km), duração (`6` e `14` diárias) e fidelidade (`PRATA` com `7` diárias), atingindo o teto real de **39/40**, e substituir `bd(double)` por `BigDecimal` com strings ou constantes nomeadas.

### Mão de pôquer (`Mao`)

- **Compilação, oráculos e efeito da análise:**
  - Após corrigir o pipe `||` e explicitar `Arrays.asList` em `analises/poquer.md`, as três condições com análise (`Completa`, `Sem código` e `Sem especificação`) geraram automaticamente testes válidos com `Arrays.asList(..., null)` e cobriram ambos os lados de `valores.size() != 5 || naipes.size() != 5`.
  - Em contraste, `poquer-sem-analise` repetiu o erro clássico de usar `List.of(..., null)` em `elementoNulo` (lançando `NullPointerException` antes de `new Mao(...)`).
  - Os ajustes nas condições com análise foram pontuais: redeclaração das variáveis `cinco`/`quatro` em `tamanhoInvalido` (`Completa`, `Sem código`, `Sem especificação`), remoção de `ValorCarta.JOVEM` em `poquer-sem-especificacao.umPar` e correção de **1 oráculo** em `poquer-sem-especificacao.copiaDefensiva` (`UM_PAR` → `SEQUENCIA_DO_MESMO_NAIPE`).
- **Métricas e contribuição qualitativa:**
  - Todas as quatro condições saturaram no teto absoluto: **45/45 linhas (100%)**, **46/46 ramos (100%)** e **36/36 mutantes mortos (100%, 0 sobreviventes)**, com deltas de `0,0 pp`.
  - Mesmo com empate numérico, apenas as suítes com análise incluíram explicitamente testes de **cópia defensiva** (`copiaDefensiva`) e **invariância à reordenação** (`reordenacaoMantemClassificacao`), ausentes em `poquer-sem-analise`.
- **Test smells:** `poquer-sem-especificacao` foi a mais limpa (**6 ocorrências** em 18 métodos: 3 `Lazy Test`, 2 `Assertion Roulette`, 1 `Eager Test`), por delegar verificações ao helper `assertClassificacao(...)`. As demais somaram 17 (`Completa`, incluindo 1 `Conditional Test Logic` no laço `for` com `shuffle`), 13 (`Sem código`) e 15 (`Sem análise`, com 3 `Assertion Roulette` por agrupar dois `assertThrows` em `listaNula`, `elementoNulo` e `tamanhoInvalido`).
- **Melhorias propostas:** trocar `Collections.shuffle` (não determinístico e com todos os naipes iguais em `Completa` e `Sem especificação`) por permutações determinísticas com naipes mistos (como em `poquer-sem-codigo.ordemDosParesMantemClassificacao`), incluir passagem circular `K–A` (`Q–K–A–2–3`) e separar validações agrupadas em métodos individuais.

### Consolidação acadêmica (`ConsolidacaoParcial`)

- **Compilação e oráculos:** todas as quatro suítes compilaram e passaram com **0 erros de sintaxe e 0 erros de oráculo**, exigindo apenas renomeação de classe/pacote e remoção de `@Nested` (ausente em `academico-completa`).
- **Métricas e efeito da análise (`Completa − Sem análise`):**
  - Todas ficaram em **22/23 linhas (95,7%)** — a linha 7 é o construtor padrão implícito de `ConsolidacaoParcial` (classe com método apenas `static`), logo `22/23` é o teto executável real.
  - Foi o maior ganho do experimento: **+4,5 pp em ramos** (`22/22` vs. `21/22`) e **+33,3 pp em mutação** (`26/27` vs. `17/27`). Sem a análise, `SuiteSemAnalise` perdeu o ramo `media >= 5 && menorNota < 3` (linha 44) por usar apenas valores centrais (`2.0`, `3.2`, `4.5`, `7.5`; frequências `60`, `70`, `80`, `90`).
- **Mutantes sobreviventes (nenhum equivalente):**
  - `academico-sem-especificacao` matou **27/27 (100%, +3,7 pp sobre a Completa)** ao incluir `limiteFrequenciaSetentaCinco` com `(5f, 5f, 5f, 75)`, comprovando empiricamente que **não existem mutantes equivalentes em `ConsolidacaoParcial`**.
  - Em `Completa` e `Sem código` (`26/27`), sobreviveu apenas `L37` (`frequencia < 75` com `media >= 3`).
  - Em `Sem análise` (`17/27`), sobreviveram **10 mutantes `ConditionalsBoundaryMutator`** (`L24` ×2, `L34`, `L35`, `L37`, `L40`, `L44` ×2, `L52` ×2), por ausência total de testes de valor-limite (`0`, `100`, `74`, `75`, `0.0`, `10.0`, `3.0`, `5.0`, `7.0`).
- **Test smells:**
  - `academico-sem-codigo`: **0 smells** em 29 métodos (helper `consolidar(...)` com asserção única por método).
  - `academico-sem-especificacao`: 23 `Lazy Test` em 23 métodos; `academico-completa`: 25 smells em 21 métodos (23 `Lazy Test`, 1 `Assertion Roulette`, 1 `Eager Test` em `notaInvalida` por testar 3 `assertThrows` juntos).
  - `academico-sem-analise`: **28 smells** em 11 métodos — 11 `Lazy Test`, **6 `Assertion Roulette`** (reimplementação redundante de `mediaArredondada(...)` dentro do teste) e **11 `IgnoredTest`** (falso positivo do detector legado do tsDetect para métodos JUnit 5 com prefixo `test...` + `@DisplayName`; o Surefire executou 16/16 com 0 ignorados).
- **Melhorias propostas:** em `academico-completa`, incluir teste exato de `frequencia == 75` com `media >= 3` (mata `L37`), corrigir o oráculo fraco de `aprMesmoComNotaBaixa` (que usou `(9,0; 9,0; 5,0)` em vez de uma nota realmente `< 3,0`), variar a menor nota em `nota2`/`nota3` e separar `notaInvalida` por posição; em `SuiteSemAnalise`, remover as asserções redundantes sobre `mediaArredondada`.

### Auditoria completa dos mutantes sobreviventes (XMLs do PIT)

Em todos os 12 perfis, **100% dos mutantes sobreviventes** pertencem ao operador `ConditionalsBoundaryMutator` (`<`↔`<=`, `>`↔`>=`). A tabela abaixo lista todos os mutantes sobreviventes distintos encontrados nos arquivos `evidencias/*/pit/mutations.xml` (`poquer` teve **0 sobreviventes** nas 4 condições):

| Domínio | Linha e método | Condição original → Mutação | Classificação | Perfis onde sobreviveu | Causa técnica / Entrada exata que mata |
|---|---|---|---|---|---|
| `aluguel` | `L103` (`calcularCustoLocacao`) | `quilometrosExcedentes <= 0` → `< 0` | **Equivalente** (impossível matar) | Todas as 4 suítes (`aluguel-*`) | Quando `excedente == 0`, o original usa `BigDecimal.ZERO`; o mutante cai no `else` (`0 <= 100`) e calcula `0 × 0,80 = 0,00`, retornando exatamente o mesmo valor e escala após `setScale(2, HALF_UP)`. Define o teto real de `aluguel` em **39/40 (97,5%)**. |
| `aluguel` | `L64` (`calcularCustoLocacao`) | `numeroDiarias <= 6` → `< 6` | Matável | `aluguel-completa` | Testar exatamente `numeroDiarias == 6` (original aplica 5%; mutante aplica 10%). Morto nas outras 3 suítes. |
| `aluguel` | `L68` (`calcularCustoLocacao`) | `numeroDiarias <= 14` → `< 14` | Matável | `aluguel-completa`, `sem-codigo`, `sem-especificacao` | Testar exatamente `numeroDiarias == 14` (original aplica 10%; mutante aplica 15%). Morto em `aluguel-sem-analise` via `@CsvSource`. |
| `aluguel` | `L83` (`calcularCustoLocacao`) | `PRATA && numeroDiarias >= 7` → `> 7` | Matável | `aluguel-sem-analise` | Testar cliente `PRATA` com exatamente `7` diárias sem atraso anterior (`SuiteSemAnalise` usou `8`). Morto nas outras 3 suítes. |
| `aluguel` | `L110` (`calcularCustoLocacao`) | `quilometrosExcedentes <= 100` → `< 100` | Matável | Todas as 4 suítes (`aluguel-*`) | Testar excedente exato de `100` km (original cobra R$ 0,80/km; mutante cobra R$ 1,00/km). Nenhuma suíte testou `100` exato. |
| `aluguel` | `L114` (`calcularCustoLocacao`) | `quilometrosExcedentes <= 300` → `< 300` | Matável | Todas as 4 suítes (`aluguel-*`) | Testar excedente exato de `300` km (original cobra R$ 1,00/km; mutante cobra R$ 1,50/km). Nenhuma suíte testou `300` exato. |
| `academico` | `L37` (`consolidarParcialmente`) | `frequencia < 75` (`media >= 3`) → `<= 75` | Matável | `academico-completa`, `sem-codigo`, `sem-analise` | Testar `frequencia == 75` com `media >= 3` (ex.: `(5f, 5f, 5f, 75)` → `APRN`; mutante retorna `REPF`). Morto em `academico-sem-especificacao` (`limiteFrequenciaSetentaCinco`). |
| `academico` | `L24` (×2, `consolidarParcialmente`) | `frequencia < 0 \|\| frequencia > 100` → `<= 0` / `>= 100` | Matável | Apenas `academico-sem-analise` | Testar fronteiras válidas `frequencia == 0` e `frequencia == 100`. Morto nas 3 suítes com análise. |
| `academico` | `L52` (×2, `arredondarNota`) | `nota < 0 \|\| nota > 10` → `<= 0` / `>= 10` | Matável | Apenas `academico-sem-analise` | Testar fronteiras válidas `nota == 0.0` e `nota == 10.0`. Morto nas 3 suítes com análise. |
| `academico` | `L34` e `L35` (`consolidarParcialmente`) | `media < 3` e `freq < 75 ? REMF : REP` → `<= 3` / `<= 75` | Matável | Apenas `academico-sem-analise` | Testar `media == 3.0` e `frequencia == 75` com `media < 3`. Morto nas 3 suítes com análise. |
| `academico` | `L40` e `L44` (×3, `consolidarParcialmente`) | `media >= 7` e `media >= 5 && menorNota >= 3` → `> 7` / `> 5` / `> 3` | Matável | Apenas `academico-sem-analise` | Testar `media == 7.0`, `media == 5.0` e `menorNota == 3.0`. Morto nas 3 suítes com análise. |

### Síntese comparativa entre condições e domínios

| Condição (prompt) | Testes (Surefire) | Linhas (JaCoCo) | Ramos (JaCoCo) | Mutação PIT (`KILLED/total`) | Mutação sobre matáveis (`KILLED/102`) | Sobreviventes (matáveis + equiv.) | Erros de oráculo corrigidos | Total de Test Smells |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| **Sem especificação** (Código + Análise) | 81 | 121/122 (99,2%) | **116/116 (100,0%)** | **99/103 (96,1%)** | **99/102 (97,1%)** | 4 (3 + 1 eq.) | **1** | **62** |
| **Sem código** (Espec. + Análise) | 77 | 121/122 (99,2%) | 115/116 (99,1%) | 98/103 (95,1%) | 98/102 (96,1%) | 5 (4 + 1 eq.) | 5 | 65 |
| **Completa** (Código + Espec. + Análise) | 72 | 121/122 (99,2%) | 114/116 (98,3%) | 97/103 (94,2%) | 97/102 (95,1%) | 6 (5 + 1 eq.) | 3 | 71 |
| **Sem análise** (Código + Espec.) | 62 | 121/122 (99,2%) | 112/116 (96,6%) | 89/103 (86,4%) | 89/102 (87,3%) | 14 (13 + 1 eq.) | 1 | 66 |

- **Qual condição se saiu melhor no geral:** **`Sem especificação` (Código + Análise)** liderou em cobertura de ramos (**100% nos três domínios**), mutação (**99/103 = 96,1%**, ou **97,1%** dos 102 mutantes matáveis), menor taxa de test smells (**62**) e empatou no menor número de erros de oráculo (**1**, apenas em `poquer-sem-especificacao.copiaDefensiva`). O bloco **Análise** encapsula as regras de negócio de forma estruturada e o prompt menor reduz ruído, direcionando a LLM para as fronteiras e decisões do código.
- **Papel de cada bloco nas demais condições:**
  - **`Sem código`** ficou em 2º nas métricas estruturais (**98/103**), mas concentrou **5 erros de oráculo** e **23 `Magic Number Test`** em `aluguel`, provando que remover o código prejudica a interpretação de fórmulas aritméticas compostas (como o atraso de 20% por hora).
  - **`Completa`** ficou em 3º (**97/103**), com comportamento consistente e zero erros em `poquer` e `academico`, perdendo de `Sem especificação` apenas por 2 fronteiras em `aluguel` (`L64` e 2 ramos) e 1 em `academico` (`L37`).
  - **`Sem análise`** ficou em último (**89/103 = 86,4%**, **13 sobreviventes matáveis** contra 3–5 nas condições com análise), demonstrando empiricamente o ganho do trabalho de engenharia de testes feito pelo grupo.
- **Houve padrão entre os três domínios ou o efeito foi relativo?** Houve um **padrão consistente a favor da análise do grupo, porém com magnitude dependente do perfil de cada domínio**:
  - **`academico` (fronteiras numéricas + `HALF_UP`):** impacto drástico — retirar a análise derrubou ramos em **−4,5 pp** e mutação em **−33,3 pp** (10 mutantes matáveis vivos).
  - **`aluguel` (decisões compostas e curto-circuitos):** impacto moderado em ramos (**−2,1 pp** sem análise, perdendo 3 ramos de curto-circuito em `PRATA`/`OURO`), enquanto o uso de `@CsvSource` pela IA compensou nas fronteiras de duração (`L64`/`L68`).
  - **`poquer` (regras clássicas conhecidas pela LLM):** saturação estrutural em **100%** nas 4 condições, mas com padrão qualitativo claro — somente com a análise a LLM evitou `List.of(..., null)` e incluiu testes de cópia defensiva e invariância à reordenação.
