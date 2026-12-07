# Relatório da atividade com LLMs

Substituam os campos entre colchetes. Preservem os títulos, os nomes dos perfis e as colunas. Usem `ND` para dado indisponível, com justificativa, e `0` para contagem efetivamente igual a zero.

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
- Incidentes e desvios observados: todos os 12 perfis foram gerados a partir do plano congelado com estado final `ok` (`motivo_termino: stop`, sem truncamentos nem erros `HTTP 413`). Em `aluguel-sem-analise` e `poquer-completa` houve 1 ocorrência de `HTTP 429` na tentativa 1, resolvida automaticamente pelo script na tentativa 2 com espera baseada em `Retry-After`. Na integração das suítes, a IA gerou nomes de classe/pacote divergentes, pequenos erros de compilação (`Executive`, espaço em identificador e `total.roundingMode()` em `aluguel-completa`; `total.roundingMode()` em `aluguel-sem-especificacao`; redeclaração de variáveis locais em `poquer-completa`, `poquer-sem-codigo` e `poquer-sem-especificacao`; `ValorCarta.JOVEM` em `poquer-sem-especificacao`), uso de `List.of(..., null)` em `poquer-sem-analise` e oráculos incorretos em `aluguel-completa` (3), `aluguel-sem-codigo` (5), `aluguel-sem-analise` (1) e `poquer-sem-especificacao` (1). Todas as suítes de `academico` compilaram e passaram sem nenhum erro de oráculo. Os ajustes mínimos estão registrados em cada `evidencias/<perfil>/registro.md`, preservando intactas as respostas brutas em `tentativas/NNN/resposta.txt`. Nas suítes geradas com `@Nested` ou `switch` expression com setas, os métodos foram promovidos ao nível da classe e o `switch` convertido para o formato tradicional para viabilizar a medição do tsDetect, mantendo intactos todos os casos e asserções.

## Análises anteriores às consultas

Preencham os arquivos abaixo antes da geração. Registrem as classes de equivalência, os valores-limite, as tabelas de decisão e as obrigações de cobertura aplicáveis. Justifiquem critérios dispensados quando necessário. Os casos concretos e seus oráculos serão projetados pela LLM e discutidos após a geração.

- [Aluguel](analises/aluguel.md)
- [Pôquer](analises/poquer.md)
- [Acadêmico](analises/academico.md)

### Problema na geração via API Groq e ajustes realizados antes do congelamento final

Em uma tentativa anterior de geração oficial (`python3 scripts/gerar_testes_llm.py gerar`), após gerar os quatro perfis de `aluguel` (com truncamento por limite de tokens em `aluguel-sem-especificacao`), a solicitação do perfil `poquer-completa` falhou com **`HTTP 413` (`rate_limit_exceeded` / `Request too large`)**: a API Groq Free impõe teto de **8.000 tokens por minuto (TPM)** para o modelo `openai/gpt-oss-120b`, mas a requisição somou **8.867 tokens** (~4.771 tokens de prompt para `poquer-completa.md` com 18.805 bytes + 4.096 de `max_completion_tokens`). Além do tamanho excessivo das tabelas originais (`analises/poquer.md` com 14.711 bytes e `analises/aluguel.md` com 12.029 bytes), foram identificados defeitos pontuais nas análises anteriores: um pipe `||` não escapado em `analises/poquer.md` (linha 96) que truncava a obrigação de cobertura de `naipes.size() != 5`, inconsistências na tabela de decisão de `analises/academico.md` (ausência do `|` inicial no cabeçalho e intervalos incorretos `<= 7,0` e `<= 3,0` nas regras R5–R7) e textos residuais de orientação fictícia.

Para resolver o bloqueio sem alterar nenhum parâmetro do script nem violar o protocolo de congelamento:

1. **Revisão e condensação das três análises (`analises/`)**: removemos redundâncias textuais preservando integralmente classes de equivalência, valores-limite, regras de decisão e obrigações caixa-branca. Os prompts completos caíram de 18,4 KB para **13,7 KB** (`aluguel-completa.md`), de 18,8 KB para **11,7 KB** (`poquer-completa.md`) e para **9,2 KB** (`academico-completa.md`), garantindo que todas as requisições ficassem abaixo do limite de 8.000 TPM mesmo somadas aos 4.096 tokens de saída.
2. **Correção estrutural das tabelas**: substituímos `||` por linguagem natural ("ou") nas células Markdown, corrigimos a tabela de decisão de `academico.md` e explicitamos os curto-circuitos de tamanho em `Mao` e o uso de listas compatíveis com `null` (`Arrays.asList`).
3. **Recongelamento e validação**: recriamos `plano-llm/` do zero com `python3 scripts/gerar_testes_llm.py preparar` e confirmamos a integridade com `python3 scripts/gerar_testes_llm.py verificar` (`Configuração e 12 prompts conferidos.`), mantendo correspondência exata (1:1) entre `analises/`, `plano-llm/analises/` e `evidencias/plano.json`.
4. **Nova execução completa em `evidencias/`**: rodamos `python3 scripts/gerar_testes_llm.py gerar` sobre o novo plano congelado, obtendo **12/12 perfis com estado `ok` (`motivo_termino: stop`)**, sem nenhum `HTTP 413` e sem nenhum truncamento (apenas dois `HTTP 429` transitórios recuperados automaticamente pelo script).

## Execuções e evidências

| Perfil | Comando executado | Resultado da execução e justificativa, se necessário | Registro |
|---|---|---|---|
| aluguel-completa | `./mvnw -o -Paluguel-completa,medir,tsdetect verify > evidencias/aluguel-completa/execucao.log 2>&1` | BUILD SUCCESS: 28 testes, 0 falhas, 0 erros, 0 ignorados. Ajustes de nome/compilação, 3 oráculos corrigidos e promoção de `@Nested`. | [registro](evidencias/aluguel-completa/registro.md) |
| aluguel-sem-codigo | `./mvnw -o -Paluguel-sem-codigo,medir,tsdetect verify > evidencias/aluguel-sem-codigo/execucao.log 2>&1` | BUILD SUCCESS: 29 testes, 0 falhas, 0 erros, 0 ignorados. Ajustes de pacote/classe, 5 oráculos corrigidos e promoção de `@Nested`. | [registro](evidencias/aluguel-sem-codigo/registro.md) |
| aluguel-sem-especificacao | `./mvnw -o -Paluguel-sem-especificacao,medir,tsdetect verify > evidencias/aluguel-sem-especificacao/execucao.log 2>&1` | BUILD SUCCESS: 35 testes, 0 falhas, 0 erros, 0 ignorados. Renomeada a classe, removida chamada inexistente `roundingMode()` e ajustado `switch` para o tsDetect. | [registro](evidencias/aluguel-sem-especificacao/registro.md) |
| aluguel-sem-analise | `./mvnw -o -Paluguel-sem-analise,medir,tsdetect verify > evidencias/aluguel-sem-analise/execucao.log 2>&1` | BUILD SUCCESS: 29 testes, 0 falhas, 0 erros, 0 ignorados. Gerada na tentativa 2 após HTTP 429; renomeada a classe, 1 oráculo corrigido e promoção de `@Nested`. | [registro](evidencias/aluguel-sem-analise/registro.md) |
| poquer-completa | `./mvnw -o -Ppoquer-completa,medir,tsdetect verify > evidencias/poquer-completa/execucao.log 2>&1` | BUILD SUCCESS: 18 testes, 0 falhas, 0 erros, 0 ignorados. Gerada na tentativa 2 após HTTP 429; renomeada a classe, variáveis redeclaradas ajustadas e promoção de `@Nested`. | [registro](evidencias/poquer-completa/registro.md) |
| poquer-sem-codigo | `./mvnw -o -Ppoquer-sem-codigo,medir,tsdetect verify > evidencias/poquer-sem-codigo/execucao.log 2>&1` | BUILD SUCCESS: 19 testes, 0 falhas, 0 erros, 0 ignorados. Ajustes de pacote/classe, variáveis redeclaradas ajustadas e promoção de `@Nested`. | [registro](evidencias/poquer-sem-codigo/registro.md) |
| poquer-sem-especificacao | `./mvnw -o -Ppoquer-sem-especificacao,medir,tsdetect verify > evidencias/poquer-sem-especificacao/execucao.log 2>&1` | BUILD SUCCESS: 18 testes, 0 falhas, 0 erros, 0 ignorados. Renomeada a classe, ajustes de compilação (`cinco`, `ValorCarta.JOVEM`), 1 oráculo corrigido e promoção de `@Nested`. | [registro](evidencias/poquer-sem-especificacao/registro.md) |
| poquer-sem-analise | `./mvnw -o -Ppoquer-sem-analise,medir,tsdetect verify > evidencias/poquer-sem-analise/execucao.log 2>&1` | BUILD SUCCESS: 17 testes, 0 falhas, 0 erros, 0 ignorados. Renomeada a classe, `List.of(..., null)` trocado por `Arrays.asList` e promoção de `@Nested`. | [registro](evidencias/poquer-sem-analise/registro.md) |
| academico-completa | `./mvnw -o -Pacademico-completa,medir,tsdetect verify > evidencias/academico-completa/execucao.log 2>&1` | BUILD SUCCESS: 26 testes, 0 falhas, 0 erros, 0 ignorados. Apenas renomeação da classe para `SuiteCompleta`. | [registro](evidencias/academico-completa/registro.md) |
| academico-sem-codigo | `./mvnw -o -Pacademico-sem-codigo,medir,tsdetect verify > evidencias/academico-sem-codigo/execucao.log 2>&1` | BUILD SUCCESS: 29 testes, 0 falhas, 0 erros, 0 ignorados. Ajustes de pacote/classe e promoção de `@Nested`. | [registro](evidencias/academico-sem-codigo/registro.md) |
| academico-sem-especificacao | `./mvnw -o -Pacademico-sem-especificacao,medir,tsdetect verify > evidencias/academico-sem-especificacao/execucao.log 2>&1` | BUILD SUCCESS: 28 testes, 0 falhas, 0 erros, 0 ignorados. Renomeada a classe e promoção de `@Nested`. | [registro](evidencias/academico-sem-especificacao/registro.md) |
| academico-sem-analise | `./mvnw -o -Pacademico-sem-analise,medir,tsdetect verify > evidencias/academico-sem-analise/execucao.log 2>&1` | BUILD SUCCESS: 16 testes, 0 falhas, 0 erros, 0 ignorados. Renomeada a classe e promoção de `@Nested`. | [registro](evidencias/academico-sem-analise/registro.md) |

### Remoção de `@Nested` na integração com o tsDetect

Várias suítes geradas pela IA organizavam os casos em classes `@Nested`. O adaptador do tsDetect conta apenas os métodos declarados diretamente na classe de topo (`typeDeclaration.getMethods()`), de modo que `NumberOfMethods` saía `0` e a medição abortava com “Arquivo sem testes reconhecidos pelo tsDetect”. O parser da ferramenta também não aceitava `switch` expression com setas. Por isso, aplicou-se a mesma política de integração em todas as condições: promoção dos métodos ao nível da suíte e conversão de `switch` com setas para `switch` tradicional, sem remover nem alterar nenhum caso ou asserção. As respostas brutas originais seguem preservadas em `evidencias/<perfil>/tentativas/NNN/resposta.txt`.

## Métricas por perfil

Em testes executados, registrem o total do Surefire e informem falhas, erros e ignorados nas colunas próprias. Em exclusões, contem os testes removidos antes da execução. Para linhas e ramos, usem o contador da classe principal no XML JaCoCo. Para mutação, contem apenas `KILLED` como mortos e incluam todos os mutantes reportados no denominador. Em outros estados, discriminem os nomes e as contagens.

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

Usem o `summary.json` do tsDetect para registrar os métodos reconhecidos e as contagens. Listem os tipos com ocorrência positiva e indiquem a evidência. Se a medição estiver indisponível, usem `ND` e expliquem o motivo.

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

## Comparação entre condições

Calculem Completa menos cada ablação a partir das frações e arredondem apenas o resultado. Justifiquem `ND` quando a comparação estiver indisponível.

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

## Referência externa com EvoSuite

| Funcionalidade | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | Evidência ou motivo de ND | Comparação com a LLM |
|---|---|---|---|---|---|
| aluguel | ND | ND | ND | Referência externa do EvoSuite não fornecida/removida na versão atualizada do `README.md`. | ND |
| poquer | ND | ND | ND | Referência externa do EvoSuite não fornecida/removida na versão atualizada do `README.md`. | ND |
| academico | ND | ND | ND | Referência externa do EvoSuite não fornecida/removida na versão atualizada do `README.md`. | ND |

## Discussão

Para cada funcionalidade, citem IDs dos casos, métodos JUnit ou trechos das evidências. Comparem as quatro suítes lado a lado e expliquem as diferenças e o efeito da análise do grupo. Expliquem os test smells mais relevantes com exemplos das suítes. Identifiquem regras omitidas, redundâncias ou oráculos fracos quando observados e indiquem como revisariam os testes.

- aluguel: todas as quatro suítes concluíram com `motivo_termino: stop` (sem truncamentos), mas três delas exigiram correção de oráculos contra a especificação. Em `aluguel-completa`, além de pequenos erros de compilação (`Executive`, espaço no nome do método `desconto15PorcentoA partirDe15Diarias` e chamada inexistente `total.roundingMode()`), três oráculos erraram o desconto de duração de 5% em 3–6 diárias (`dentroDaFranquiaSemCusto`: `360.00 → 342.00`; `seguroCompletoValorCorreto`: `975.00 → 933.00`; `atrasoMuitoAltoCobraUmaDiariaInteiraMesmoComDescontos`: `660.00 → 690.00`). Em `aluguel-sem-codigo` ocorreram cinco erros de oráculo (dois ignorando o desconto de 5% em 3–4 diárias e três aplicando 20% fixos de atraso em vez de 20% **por hora** em `atrasoDuasHorasVintePorCento`, `atrasoTresHorasVintePorCento` e `exemploCompleto`), mostrando que a ausência do código-fonte dificultou interpretar corretamente a fórmula multiplicativa de atraso. Em `aluguel-sem-especificacao` não houve nenhum erro de oráculo (apenas `total.roundingMode()` e conversão do `switch`), e em `aluguel-sem-analise` houve 1 erro no `@CsvSource` (`"6, SUV, 1512.00"` → `1596.00`, aplicando 10% em vez de 5%).
- aluguel (métricas): todas as suítes cobriram 54/54 linhas (100%). Em ramos, `aluguel-sem-especificacao` atingiu 48/48 (100%), `aluguel-sem-codigo` 47/48, `aluguel-completa` 46/48 e `aluguel-sem-analise` 45/48. Na comparação principal (`Completa − Sem análise`), a análise do grupo trouxe ganho de **+2,1 pp em ramos** (pois `SuiteSemAnalise` deixou descobertos 3 ramos de curto-circuito nas regras de fidelidade `PRATA` e `OURO`, linhas 83 e 87), mas ficou **-2,5 pp em mutação** (35/40 contra 36/40) porque `SuiteSemAnalise.calculaValorDiariasComDescontoDuracao` testou as fronteiras exatas `6` e `14` de duração (matando as linhas 64 e 68), enquanto `SuiteCompleta` usou valores internos (`5` e `10`) e deixou sobreviver esses dois mutantes de contorno. Em todas as quatro suítes sobreviveram os mutantes `ConditionalsBoundaryMutator` das linhas 103, 110 e 114 (fronteiras exatas de excedente de quilometragem: `0`, `100` e `300` km — pois as suítes usaram `250`, `201`, `350`, `401` ou `500` km sem testar simultaneamente `excedente == 100` e `excedente == 300`). Para melhorar, acrescentaríamos testes exatos para excedentes `0`, `100`, `101`, `300` e `301` km e fronteiras `2/3`, `6/7`, `14/15` de duração e `4/5`/`6/7` de fidelidade.
- aluguel (test smells): todas as suítes apresentaram `Lazy Test` em 100% dos métodos reconhecidos (28, 29, 29 e 22), padrão esperado quando todos os testes exercitam o único método público `calcularCustoLocacao`. O principal destaque foi `aluguel-sem-codigo` com **23 `Magic Number Test`** (contra 1 em `Completa` e `Sem análise` e 2 em `Sem especificação`), porque o helper `bd(double)` recebe literais numéricos diretamente nas asserções (`assertEquals(bd(120.00), total)`), enquanto as outras suítes usaram `new BigDecimal("...")` ou `bd("...")`. `aluguel-sem-especificacao` também teve 1 `Conditional Test Logic` (`switch` em `custoSeguro`) e 1 `Assertion Roulette` (`escalaEArredondamento`, com duas asserções sem mensagem).
- poquer: após a revisão de `analises/poquer.md` (que corrigiu a linha truncada pelo pipe `||` e explicitou o uso de `Arrays.asList` para testar elementos nulos), as três condições com análise (`poquer-completa`, `poquer-sem-codigo` e `poquer-sem-especificacao`) geraram automaticamente testes válidos com `Arrays.asList(..., null)` e exercitaram ambos os lados de `valores.size() != 5 || naipes.size() != 5`, além de testes de cópia defensiva (`copiaDefensiva`). Em contraste, `poquer-sem-analise` voltou a cair no erro clássico de usar `List.of(..., null)` em `elementoNulo` (lançando NPE antes do construtor `Mao`). Os ajustes de compilação nas condições com análise foram pontuais: redeclaração das variáveis locais `cinco`/`quatro` em `tamanhoInvalido` (`Completa`, `Sem código`, `Sem especificação`), remoção de `ValorCarta.JOVEM` em `poquer-sem-especificacao.umPar` e correção de 1 oráculo em `poquer-sem-especificacao.copiaDefensiva` (`UM_PAR` → `SEQUENCIA_DO_MESMO_NAIPE`).
- poquer (métricas): todas as quatro condições atingiram o teto absoluto do domínio: **45/45 linhas (100%)**, **46/46 ramos (100%)** e **36/36 mutantes mortos (100%, 0 sobreviventes)**, com deltas de `0,0 pp` em todas as comparações. Mesmo empatando nas métricas estruturais, a inspeção qualitativa mostra contribuição clara da análise do grupo: `poquer-completa` e `poquer-sem-especificacao` incluíram explicitamente testes de cópia defensiva (`copiaDefensiva`) e invariância à reordenação (`reordenacaoMantemClassificacao`), ausentes em `poquer-sem-analise`. Como ponto de melhoria, em `poquer-completa.reordenacaoMantemClassificacao` e `poquer-sem-especificacao.reordenacaoMantemClassificacao` a IA usou `Collections.shuffle` (não determinístico) e mãos com todos os naipes iguais (`PAUS` / `COPAS`), o que enfraquece a verificação do pareamento `(valor, naipe)` — revisaríamos usando permutações determinísticas com naipes mistos, como em `poquer-sem-codigo.ordemDosParesMantemClassificacao`, além de incluir casos explícitos de passagem circular `K–A` (`Q–K–A–2–3`).
- poquer (test smells): `poquer-sem-especificacao` foi a suíte mais limpa em smells (6 ocorrências em 18 métodos: 3 `Lazy Test`, 2 `Assertion Roulette`, 1 `Eager Test`) porque delegou a maioria das verificações ao método auxiliar `assertClassificacao(...)`. `poquer-completa` teve 17 ocorrências (13 `Lazy Test`, 2 `Assertion Roulette`, 1 `Eager Test` em `reordenacaoMantemClassificacao` e 1 `Conditional Test Logic` pelo laço `for` de embaralhamento). `poquer-sem-codigo` teve 13 ocorrências (12 `Lazy Test`, 1 `Assertion Roulette` em `deveLancarIllegalArgumentExceptionQuandoTamanhoDiferenteDeCinco`) e `poquer-sem-analise` teve 15 (12 `Lazy Test`, 3 `Assertion Roulette` por agrupar dois `assertThrows` em `listaNula`, `elementoNulo` e `tamanhoInvalido`). Separar validações agrupadas em métodos individuais e eliminar o laço `for` com `shuffle` removeria quase todos os smells não triviais.
- academico: todas as quatro suítes compilaram e passaram integralmente sem **nenhum** erro de oráculo nem erro de sintaxe, exigindo apenas renomeação da classe/pacote e promoção de `@Nested` (em `academico-completa` não houve nem `@Nested`).
- academico (métricas): todas as suítes ficaram em 22/23 linhas (95,7%) porque a linha 7 corresponde ao construtor implícito da classe utilitária `ConsolidacaoParcial`, que possui apenas métodos estáticos. Esta funcionalidade exibiu o impacto mais expressivo da análise do grupo em todo o experimento: na comparação principal (`Completa − Sem análise`), a análise produziu **+4,5 pp em ramos** (22/22 contra 21/22) e **+33,3 pp em mutação** (26/27 contra 17/27!). Sem a análise, `SuiteSemAnalise` não exercitou o ramo `media >= 5 && menorNota < 3` (linha 44, 1 ramo perdido) e deixou sobreviver **10 mutantes de fronteira** (`ConditionalsBoundaryMutator` nas linhas 24, 34, 35, 37, 40, 44 e 52), pois utilizou apenas valores centrais (`2.0`, `3.2`, `4.5`, `7.5`, frequências `60`, `70`, `80`, `90`) sem testar nenhuma fronteira exata (`0`, `100`, `74`, `75`, `0.0`, `10.0`, `3.0`, `5.0`, `7.0`). Já `academico-completa` e `academico-sem-codigo` mataram 26/27 mutantes (96,3%), deixando sobreviver apenas a fronteira `frequencia == 75` com `media >= 3` na linha 37; `academico-sem-especificacao` alcançou **27/27 mutantes mortos (100%, +3,7 pp sobre a Completa)** ao incluir `limiteFrequenciaSetentaCinco` com `(5f, 5f, 5f, 75)`. Como melhoria em `academico-completa`, acrescentaríamos um teste com `frequencia == 75` e `media >= 3` (matando a linha 37), um caso real de `APR` com nota `< 3,0` (em `aprMesmoComNotaBaixa`, a IA usou `(9,0; 9,0; 5,0)`, cujo menor valor é `5,0` e não `< 3,0`!) e variação da menor nota nas posições `nota2` e `nota3`.
- academico (test smells): `academico-sem-codigo` registrou **0 ocorrências** em 29 métodos reconhecidos, pois encapsulou as chamadas à produção no helper `consolidar(...)` com uma única asserção por teste. `academico-sem-especificacao` teve apenas `Lazy Test` (23 ocorrências em 23 métodos reconhecidos). `academico-completa` registrou 25 ocorrências em 21 métodos (23 `Lazy Test`, 1 `Assertion Roulette` e 1 `Eager Test` em `notaInvalida`, que executa 3 `assertThrows` para `nota1`, `nota2` e `nota3` no mesmo método). Já `academico-sem-analise` teve 28 ocorrências em apenas 11 métodos reconhecidos: 11 `Lazy Test`, 6 `Assertion Roulette` (os testes de `SituacoesAcademicas` fazem múltiplas asserções repetindo o cálculo de `mediaArredondada(...)` do próprio teste, caracterizando oráculos redundantes acoplados à lógica reimplementada) e 11 `IgnoredTest` (falso positivo do detector legado do tsDetect para métodos JUnit 5 com prefixo `test...` combinados a `@DisplayName`, já que o Surefire executou os 16 testes com 0 ignorados). Para revisão, removeríamos as asserções redundantes sobre o helper `mediaArredondada` em `SuiteSemAnalise` e separaríamos as verificações de `notaInvalida` por posição em `SuiteCompleta`.

### Síntese comparativa entre condições e domínios

- **Qual condição (prompt) se saiu melhor no geral**: considerando as três funcionalidades em conjunto, a condição **`Sem especificação` (Código + Análise)** obteve o melhor resultado agregado: alcançou **100% de ramos nos três domínios** (`48/48` em aluguel, `46/46` em pôquer e `22/22` em acadêmico), liderou em mutação (`36/40`, `36/36` e `27/27`, somando **99/103 = 96,1%** dos mutantes mortos), teve **zero erros de oráculo** em aluguel e acadêmico (apenas 1 em pôquer) e apresentou poucos test smells (`6` em pôquer e apenas `Lazy Test` em acadêmico). Isso ocorre porque o bloco **Análise** já resume as regras de negócio de forma estruturada e objetiva, suprindo a ausência da especificação textual, enquanto o prompt menor reduz ruído e direciona a LLM diretamente para as decisões do código e as fronteiras listadas.
- **Desempenho das demais condições**:
  - **`Completa` (Código + Especificação + Análise)** e **`Sem código` (Especificação + Análise)** tiveram desempenho muito próximo e consistentemente alto (**97/103 = 94,2%** e **98/103 = 95,1%** dos mutantes mortos no total), empatando em pôquer (`100%`) e acadêmico (`22/22` ramos e `26/27` mutantes). Porém, sem acesso ao código-fonte, `aluguel-sem-codigo` concentrou o maior número de erros de oráculo (5) — especialmente por interpretar "20% da diária por hora" como taxa fixa — e de `Magic Number Test` (23), evidenciando que o código ajuda a desambiguar fórmulas aritméticas.
  - **`Sem análise` (Código + Especificação)** foi a condição mais fraca no agregado (**89/103 = 86,4%** dos mutantes mortos e **112/116** ramos), demonstrando a contribuição prática da análise produzida pelo grupo.
- **Houve padrão entre os três problemas ou o efeito foi relativo?** O resultado mostrou um **padrão claro para a utilidade da análise, porém relativo à complexidade de fronteiras de cada domínio**:
  - Em **`academico`** (muitas fronteiras numéricas e arredondamento `HALF_UP`), retirar a análise causou queda drástica (**−4,5 pp** em ramos e **−33,3 pp** em mutação, deixando 10 mutantes de contorno vivos).
  - Em **`aluguel`** (várias cadeias de decisão e curto-circuitos compostos em fidelidade), retirar a análise reduziu a cobertura de ramos (**−2,1 pp**, perdendo 3 ramos de curto-circuito em `PRATA`/`OURO`), embora o uso de `@CsvSource` pela IA tenha compensado em mutação de duração.
  - Em **`poquer`** (regras discretas clássicas amplamente conhecidas por LLMs), houve **saturação nas métricas estruturais**: todas as quatro condições empataram em **100% de linhas, ramos e mutação** (`45/45`, `46/46` e `36/36`). Ainda assim, houve um padrão qualitativo consistente entre as três condições que receberam a análise (`Completa`, `Sem código` e `Sem especificação`) frente à `Sem análise`: somente com a análise a LLM usou corretamente `Arrays.asList` para testar elementos nulos sem quebrar antes do construtor e incluiu cenários de cópia defensiva e invariância à reordenação.
