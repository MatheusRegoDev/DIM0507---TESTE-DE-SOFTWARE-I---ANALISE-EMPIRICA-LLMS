# Relatório da atividade com LLMs

Substituam os campos entre colchetes. Preservem os títulos, os nomes dos perfis e as colunas. Usem `ND` para dado indisponível, com justificativa, e `0` para contagem efetivamente igual a zero.

## Identificação e ambiente

- Integrantes: Geraldo Lucas, Marcelo José e Matheus Rodrigues
- artifactId: GeraldoLucas-MarceloJose-MatheusRodrigues
- Java: 17 (Eclipse Temurin OpenJDK 17)
- Maven: 3.9.x
- Sistema operacional: Ubuntu 24.04 LTS (ambiente padronizado via container Docker `maven:3.9-eclipse-temurin-17`)

## Reprodução das consultas por API

- Configuração oficial: Groq Free, `openai/gpt-oss-120b`
- Python: 3.12.x
- Plano congelado: [manifesto](plano-llm/manifesto.json)
- Ordem, tentativas e metadados: [log da API](evidencias/eventos.jsonl)
- Comando utilizado: `python3 scripts/gerar_testes_llm.py gerar`
- Instruções de acesso, validação e reprodução: [guia do projeto](docs/consulta-llm.md)
- Incidentes e desvios observados: a resposta de `aluguel-sem-codigo` foi truncada pela API (`motivo_termino: length`, teto de 4.096 tokens); o último método foi completado com ajuste mínimo de integração. A IA também gerou oráculos incorretos em quatro suítes de aluguel, o que interrompia o `verify` antes de JaCoCo, PIT e tsDetect. Os casos foram corrigidos contra a especificação, sem alterar as respostas brutas em `tentativas/001/resposta.txt`. As suítes geradas usavam `@Nested`; as classes internas foram promovidas ao nível da suíte para que o tsDetect contasse os métodos, preservando os mesmos casos e asserções.

## Análises anteriores às consultas

Preencham os arquivos abaixo antes da geração. Registrem as classes de equivalência, os valores-limite, as tabelas de decisão e as obrigações de cobertura aplicáveis. Justifiquem critérios dispensados quando necessário. Os casos concretos e seus oráculos serão projetados pela LLM e discutidos após a geração.

- [Aluguel](analises/aluguel.md)
- [Pôquer](analises/poquer.md)
- [Acadêmico](analises/academico.md)

### Revisão posterior das análises com apoio de LLM

A redução de redundância de `analises/aluguel.md` foi feita com o modelo **Anthropic Sonnet 5.5**. O mesmo trabalho foi produzido para `poquer.md` e `academico.md`; nesta árvore, porém, o `aluguel.md` já está atualizado, enquanto os outros dois ainda correspondem à versão anterior. O prompt usado foi:

> Quero que analise os arquivos que estão na pasta analises e faça ajustes e redução de redundância nas tabelas de casos de testes dos arquivos academico.md, aluguel.md e poquer.md com base nas suas respectivas especificações., mas faça resumidamente e deixe o texto mais humano possível

Ajustes realizados na revisão:

- **Tabelas**: pipes `||` dentro de expressões de código foram trocados por “ou” em linguagem natural, pois o Markdown os interpretava como separadores de coluna e truncava as obrigações de cobertura. O cabeçalho da tabela de decisão do acadêmico recebeu o pipe inicial, e o aluguel ganhou a linha em branco antes de `#### Tabela de decisão`.
- **Texto de demonstração**: a frase sobre “pedido fictício” foi removida das orientações, e os campos entre colchetes de pôquer e acadêmico foram preenchidos.
- **Redundâncias**: fronteiras que repetiam classes ou regras foram retiradas. As classes caíram de 32 para 27 no aluguel, de 25 para 18 no acadêmico e de 23 para 16 no pôquer. As tabelas de decisão passaram de 22 para 13 regras no aluguel, de 18 para 15 no pôquer e de 15 para 12 no acadêmico. Na caixa-branca, linhas que cobriam a mesma decisão foram fundidas e foram acrescentadas obrigações de cobertura de condições: inverter uma condição por vez em PRATA e OURO e fazer cada nota ser a menor em APRN.
- **Observações registradas**: no aluguel, o total nunca passa de duas casas antes do `setScale`, então o arredondamento não é observável e os mutantes correspondentes tendem a ser equivalentes; no pôquer, cartas do mesmo naipe têm valores distintos, então não existe mão com naipes iguais e valores repetidos, e foi incluído o caso de `valoresOrdenados.size() < 5`; no acadêmico, a frequência é validada antes das notas e foi incluído o caso da nota 2,95, que arredonda para 3,0 antes da condição de menor nota.

A montagem foi conferida com `python3 scripts/gerar_testes_llm.py preparar --plano /tmp/opencode/plano-check`: os 12 prompts foram gerados sem erro. O plano oficial em `plano-llm/` não foi sobrescrito; antes de um novo congelamento, é preciso rodar `preparar` sobre as análises revisadas. As suítes já geradas e medidas nesta entrega vieram do plano congelado anterior em `plano-llm/`; a revisão de `analises/aluguel.md` é posterior e não foi usada para gerar novas respostas.

## Execuções e evidências

| Perfil | Comando executado | Resultado da execução e justificativa, se necessário | Registro |
|---|---|---|---|
| aluguel-completa | `./mvnw -Paluguel-completa,medir,tsdetect verify > evidencias/aluguel-completa/execucao.log 2>&1` | BUILD SUCCESS: 30 testes, 0 falhas, 0 erros, 0 ignorados. Corrigido 1 oráculo gerado pela IA no atraso de 4 h. | [registro](evidencias/aluguel-completa/registro.md) |
| aluguel-sem-codigo | `./mvnw -Paluguel-sem-codigo,medir,tsdetect verify > evidencias/aluguel-sem-codigo/execucao.log 2>&1` | BUILD SUCCESS: 26 testes, 0 falhas, 0 erros, 0 ignorados. Resposta da IA truncada; último método completado e 1 oráculo corrigido. | [registro](evidencias/aluguel-sem-codigo/registro.md) |
| aluguel-sem-especificacao | `./mvnw -Paluguel-sem-especificacao,medir,tsdetect verify > evidencias/aluguel-sem-especificacao/execucao.log 2>&1` | BUILD SUCCESS: 35 testes, 0 falhas, 0 erros, 0 ignorados. Corrigido 1 oráculo gerado pela IA na fidelidade com 4 diárias. | [registro](evidencias/aluguel-sem-especificacao/registro.md) |
| aluguel-sem-analise | `./mvnw -Paluguel-sem-analise,medir,tsdetect verify > evidencias/aluguel-sem-analise/execucao.log 2>&1` | BUILD SUCCESS: 19 testes, 0 falhas, 0 erros, 0 ignorados. Corrigidos o nome da classe e 4 oráculos gerados pela IA. | [registro](evidencias/aluguel-sem-analise/registro.md) |
| poquer-completa | [comando] | [resultado] | [registro](evidencias/poquer-completa/registro.md) |
| poquer-sem-codigo | [comando] | [resultado] | [registro](evidencias/poquer-sem-codigo/registro.md) |
| poquer-sem-especificacao | [comando] | [resultado] | [registro](evidencias/poquer-sem-especificacao/registro.md) |
| poquer-sem-analise | [comando] | [resultado] | [registro](evidencias/poquer-sem-analise/registro.md) |
| academico-completa | [comando] | [resultado] | [registro](evidencias/academico-completa/registro.md) |
| academico-sem-codigo | [comando] | [resultado] | [registro](evidencias/academico-sem-codigo/registro.md) |
| academico-sem-especificacao | [comando] | [resultado] | [registro](evidencias/academico-sem-especificacao/registro.md) |
| academico-sem-analise | [comando] | [resultado] | [registro](evidencias/academico-sem-analise/registro.md) |

### Remoção de `@Nested` na integração com o tsDetect

As suítes geradas pela IA organizavam os casos em classes `@Nested`. O adaptador do tsDetect conta apenas os métodos declarados diretamente na classe de topo (`typeDeclaration.getMethods()`), de modo que `NumberOfMethods` saía `0` e a medição abortava com “Arquivo sem testes reconhecidos pelo tsDetect”. O parser da ferramenta também não aceitava `switch` expression com setas. Por isso, os métodos foram promovidos ao nível da suíte e os `switch` foram convertidos para a forma tradicional.

A remoção de `@Nested` foi apenas um ajuste de integração para a medição: nenhum caso, asserção ou expectativa foi removido ou alterado nessa etapa. A quantidade de testes do Surefire permaneceu a mesma (30, 26, 35 e 19, respectivamente), e a estrutura original de cada resposta da IA continua preservada em `evidencias/*/tentativas/001/resposta.txt`.

## Métricas por perfil

Em testes executados, registrem o total do Surefire e informem falhas, erros e ignorados nas colunas próprias. Em exclusões, contem os testes removidos antes da execução. Para linhas e ramos, usem o contador da classe principal no XML JaCoCo. Para mutação, contem apenas `KILLED` como mortos e incluam todos os mutantes reportados no denominador. Em outros estados, discriminem os nomes e as contagens.

| Perfil | Testes no Surefire | Falhas | Erros | Ignorados | Exclusões | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | SURVIVED | NO_COVERAGE | TIMED_OUT | Outros estados |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| aluguel-completa | 30 | 0 | 0 | 0 | 0 | 54/54 | 45/48 | 36/40 | 4 | 0 | 0 | nenhum |
| aluguel-sem-codigo | 26 | 0 | 0 | 0 | 0 | 54/54 | 47/48 | 38/40 | 2 | 0 | 0 | nenhum |
| aluguel-sem-especificacao | 35 | 0 | 0 | 0 | 0 | 54/54 | 47/48 | 38/40 | 2 | 0 | 0 | nenhum |
| aluguel-sem-analise | 19 | 0 | 0 | 0 | 0 | 54/54 | 46/48 | 30/40 | 10 | 0 | 0 | nenhum |
| poquer-completa | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| poquer-sem-codigo | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| poquer-sem-especificacao | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| poquer-sem-analise | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| academico-completa | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| academico-sem-codigo | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| academico-sem-especificacao | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |
| academico-sem-analise | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] | [valor] |

## Test smells por perfil

Usem o `summary.json` do tsDetect para registrar os métodos reconhecidos e as contagens. Listem os tipos com ocorrência positiva e indiquem a evidência. Se a medição estiver indisponível, usem `ND` e expliquem o motivo.

| Perfil | Métodos reconhecidos | Total de ocorrências | Tipos e contagens | Evidência ou justificativa de ND |
|---|---|---|---|---|
| aluguel-completa | 28 | 31 | Conditional Test Logic 1; Exception Catching Throwing 1; Lazy Test 28; Magic Number Test 1 | [summary.json](evidencias/aluguel-completa/tsdetect/summary.json) |
| aluguel-sem-codigo | 26 | 52 | Conditional Test Logic 6; Lazy Test 26; Magic Number Test 20 | [summary.json](evidencias/aluguel-sem-codigo/tsdetect/summary.json) |
| aluguel-sem-especificacao | 35 | 37 | Assertion Roulette 1; Lazy Test 35; Magic Number Test 1 | [summary.json](evidencias/aluguel-sem-especificacao/tsdetect/summary.json) |
| aluguel-sem-analise | 9 | 16 | Assertion Roulette 6; Lazy Test 9; Magic Number Test 1 | [summary.json](evidencias/aluguel-sem-analise/tsdetect/summary.json) |
| poquer-completa | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| poquer-sem-codigo | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| poquer-sem-especificacao | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| poquer-sem-analise | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| academico-completa | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| academico-sem-codigo | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| academico-sem-especificacao | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |
| academico-sem-analise | [valor] | [valor] | [tipos e contagens] | [link ou motivo] |

## Comparação entre condições

Calculem Completa menos cada ablação a partir das frações e arredondem apenas o resultado. Justifiquem `ND` quando a comparação estiver indisponível.

| Funcionalidade | Comparação | Δ linhas (pp) | Δ ramos (pp) | Δ mutação (pp) | Justificativa para ND |
|---|---|---|---|---|---|
| aluguel | Completa − Sem código | 0,0 | -4,2 | -5,0 | não se aplica |
| aluguel | Completa − Sem especificação | 0,0 | -4,2 | -5,0 | não se aplica |
| aluguel | Completa − Sem análise | 0,0 | -2,1 | +15,0 | não se aplica |
| poquer | Completa − Sem código | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| poquer | Completa − Sem especificação | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| poquer | Completa − Sem análise | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| academico | Completa − Sem código | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| academico | Completa − Sem especificação | [valor] | [valor] | [valor] | [motivo ou não se aplica] |
| academico | Completa − Sem análise | [valor] | [valor] | [valor] | [motivo ou não se aplica] |

## Referência externa com EvoSuite

| Funcionalidade | Linhas cobertas/total | Ramos cobertos/total | KILLED/total | Evidência ou motivo de ND | Comparação com a LLM |
|---|---|---|---|---|---|
| aluguel | [valor] | [valor] | [valor] | [referência] | [análise] |
| poquer | [valor] | [valor] | [valor] | [referência] | [análise] |
| academico | [valor] | [valor] | [valor] | [referência] | [análise] |

## Discussão

Para cada funcionalidade, citem IDs dos casos, métodos JUnit ou trechos das evidências. Comparem as quatro suítes lado a lado e expliquem as diferenças e o efeito da análise do grupo. Expliquem os test smells mais relevantes com exemplos das suítes. Identifiquem regras omitidas, redundâncias ou oráculos fracos quando observados e indiquem como revisariam os testes.

- aluguel: as quatro suítes geradas pela IA precisaram de correção após a geração; a Sem código veio truncada e as demais tinham oráculos incorretos, o que impedia o `verify` de chegar a JaCoCo, PIT e tsDetect. Os erros foram corrigidos contra a especificação e as respostas brutas foram preservadas em `evidencias/*/tentativas/001/resposta.txt`. Na Completa, `Atraso.atraso4HorasCobraUmaDiaria` esperava R$ 120, mas o valor correto é R$ 240 (diária + uma diária de atraso). Na Sem especificação, `Fidelidade.ouroQuatroDiariasSemFidelidade` esperava R$ 480 e ignorava o desconto de duração de 5% das 3–6 diárias, que leva a R$ 456. Na Sem análise, além do nome da classe (`CalculadoraCustoLocacaoTest` em vez de `SuiteSemAnalise`, o que fazia o Surefire não encontrar testes), quatro casos estavam errados: 15 diárias OURO (R$ 1.275 em vez de R$ 1.377), 250 km em 2 diárias (R$ 460 em vez de R$ 400), 800 km em 2 diárias (R$ 1.060 em vez de R$ 1.260) e atraso de 2 h (R$ 144 em vez de R$ 168). Na Sem código, a resposta foi truncada pela API e o método final foi completado; o caso de seguro básico também ignorava o desconto de duração (R$ 615 em vez de R$ 588).
- aluguel (métricas): a Completa cobriu 54/54 linhas, 45/48 ramos e matou 36/40 mutantes. As ablations Sem código e Sem especificação chegaram a 47/48 ramos e 38/40 mutantes, superando a Completa em 4,2 pp de ramos e 5,0 pp de mutação. A explicação está nos casos concretos: a Completa usou valores internos para quilometragem (250, 350 e 600 km com 2 diárias) e para duração (7 e 15 diárias), deixando sobreviver os mutantes de fronteira das linhas 68, 103, 110 e 114; as suítes Sem código e Sem especificação, juntas, exercitaram as fronteiras exatas de quilometragem (excedentes de 100/101/300/301 km) e de duração (6/7/14/15 diárias), matando mais mutantes. Já a Sem análise ficou em 46/48 ramos e 30/40 mutantes, com 10 mutantes sobreviventes nas linhas 64, 68, 83, 87, 103, 114, 141 e 145; sem o bloco de análise, a IA não cobriu a fronteira dos 3 h de atraso nem todas as combinações das condições de fidelidade PRATA/OURO. Essa é a comparação principal e mostra contribuição positiva da análise: +2,1 pp de ramos e +15,0 pp de mutação para a Completa.
- aluguel (test smells): todas as suítes tiveram Lazy Test em todos os métodos reconhecidos (28, 26, 35 e 9), indicando que vários testes chamam o mesmo método de produção; o indicador é pouco discriminante entre as condições. A Sem código concentrou 20 Magic Number Test e 6 Conditional Test Logic porque calcula os oráculos com fórmulas, laços e constantes numéricas (`0.80`, `1.00`, `1.50`, `25`, `45`); a Sem análise teve 6 Assertion Roulette no teste parametrizado com muitos argumentos; a Completa e a Sem especificação tiveram poucas ocorrências (1 Magic Number Test cada, além de 1 Conditional Test Logic/Exception Catching Throwing na Completa e 1 Assertion Roulette na Sem especificação). A promoção das classes `@Nested` para o nível da suíte foi um ajuste de integração para o tsDetect contar os métodos; casos e asserções foram mantidos.
- poquer: [análise]
- academico: [análise]
