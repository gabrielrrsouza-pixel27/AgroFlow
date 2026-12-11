# Histórico de desenvolvimento

## Do primeiro exercício à versão atual

1. **Organização do projeto.** Foram criadas as pastas `backend/`, `analytics/`, `importer/`, `frontend/` e `docs/`. O módulo Java que estava em `main/` passou para `backend/`. As referências de módulos do IntelliJ foram ajustadas. O projeto ganhou um README e um `.gitignore` para configurações locais da IDE, saídas de compilação e dependências.
2. **Primeiro exercício em Java.** O autor do projeto definiu a área total e as áreas de dois talhões, somou as áreas utilizadas, calculou o saldo e escreveu um `if/else` para decidir se a operação era permitida. O programa também exibia as três áreas no console.
3. **Refatoração.** Os valores e os cálculos passaram para o record [AreaAgricola](../backend/src/main/java/com/agroflow/model/AreaAgricola.java). Durante a refatoração, a condição foi movida para um método e a escolha da mensagem passou a usar um operador ternário.
4. **Decisão do autor.** A verificação explícita com `if/else` voltou para [Main.java](../backend/src/main/java/com/agroflow/Main.java), junto às mensagens de aprovação e recusa. O record continua responsável pela soma dos talhões e pelo cálculo do saldo.
5. **Versionamento.** O repositório Git local foi iniciado na branch `main`. O primeiro registro reúne o código e a documentação desta etapa. Os passos anteriores foram reconstruídos a partir do desenvolvimento acompanhado.
6. **Portfólio no GitHub.** O projeto ganhou uma capa ilustrada, atalhos de navegação e uma tabela de exemplos no README. O autor escolheu visibilidade pública para o [repositório AgroFlow](https://github.com/gabrielrrsouza-pixel27/AgroFlow).

## Organização em pacotes Java

O backend foi movido para o layout padrão `backend/src/main/java/com/agroflow`. Antes desta reorganização, o módulo Java ainda estava em `backend/src/Java` e o pacote não correspondia à hierarquia das pastas. `AreaAgricola` passou para `com.agroflow.model` e `Main` passou a importar o modelo pelo pacote `com.agroflow`. O esqueleto vazio `Fazenda` foi removido, pois não possuía responsabilidade definida nem código implementado.

A reorganização preservou o `if/else` do autor em `Main`, a regra de ocupação no record `AreaAgricola` e os cálculos de área utilizados e disponíveis. O projeto foi compilado com Java 21 e a saída original foi confirmada novamente. Os próximos pacotes planejados são `controller`, `service`, `repository`, `dto`, `config`, `exception` e `security`, sem criar código antecipadamente para cada responsabilidade.

## Linha do tempo das versões

Os três primeiros commits são de 10 de dezembro de 2026. As etapas de aprendizado anteriores ao primeiro commit estão descritas acima.

| Registro | Mudança | Como conferir |
| --- | --- | --- |
| Primeira versão executável | O programa soma dois talhões, calcula o saldo e usa o `if/else` escrito pelo autor para aprovar ou recusar a ocupação. Inclui seis cenários verificados. | [Código e documentação da primeira versão](https://github.com/gabrielrrsouza-pixel27/AgroFlow/tree/ce7f36ba2ab34e98e4d59261762973c200b3040e) |
| Apresentação do portfólio | O README ganhou capa, navegação por pastas e exemplos de ocupação parcial, exata e excessiva. | [Alterações de apresentação](https://github.com/gabrielrrsouza-pixel27/AgroFlow/commit/8906da38ebea599204d1250cd159d6376d48daa6) |
| Publicação no GitHub | O histórico passou a identificar o repositório público. O plano de habilidades passou a registrar o uso de Git e GitHub. | [Alterações de documentação](https://github.com/gabrielrrsouza-pixel27/AgroFlow/commit/9443b1cc251e03cd1d5297e3dc195a4f799c0ab9) |

O [índice automático de versões](versoes.md) reúne as mudanças publicadas desde o primeiro commit, lista os arquivos afetados e permite abrir o diff no GitHub. Uma publicação com vários commits gera uma entrada para cada um. Commits que só atualizam o próprio índice são omitidos.

## Regra da primeira versão

Todas as áreas usam a mesma unidade. A área utilizada é a soma dos dois talhões. A área disponível é o total menos a área utilizada. Para entrar no `if`, a área total e cada talhão precisam ser positivos, e o saldo precisa ser maior ou igual a zero. Assim, ocupar toda a propriedade é permitido. Após exibir a decisão, o programa imprime os valores calculados, inclusive quando há excesso.

## Verificação da primeira versão

O exemplo do repositório foi compilado e executado com OpenJDK 21.0.13. Para conferir ambos os ramos do `if/else`, também foram compiladas cópias temporárias de `Main.java` variando apenas os três argumentos do construtor. A mensagem e os três valores impressos foram conferidos em cada execução.

| Caso | Área total | Talhão A | Talhão B | Utilizada | Disponível | Decisão observada |
| --- | ---: | ---: | ---: | ---: | ---: | --- |
| Exemplo original | 500 | 200 | 156 | 356 | 144 | Permitida |
| Ocupação exata | 500 | 200 | 300 | 500 | 0 | Permitida |
| Excesso de área | 500 | 200 | 301 | 501 | −1 | Recusada |
| Talhão A zerado | 500 | 0 | 156 | 156 | 344 | Recusada |
| Talhão B negativo | 500 | 200 | −1 | 199 | 301 | Recusada |
| Área total zerada | 0 | 200 | 156 | 356 | −356 | Recusada |

Os comandos para reproduzir o exercício estão no [README](../README.md#executar-localmente).

## Encapsulamento da regra de ocupação

As quatro comparações que estavam no `Main` passaram para `AreaAgricola.operacaoPermitida()`. O método retorna um booleano e o `if/else` do autor escolhe a mensagem no console. O exemplo original foi executado e os seis cenários da tabela acima foram conferidos diretamente no novo método.

## MVP integrado

**Comportamento anterior:** a documentação e o README ainda apresentavam o AgroFlow como um exercício Java executado somente no console, embora a pasta de trabalho já contivesse uma implementação integrada de backend, frontend e módulos auxiliares.

**O que mudou:** o README e a arquitetura passaram a descrever o estado real do MVP. Foram acrescentados requisitos funcionais e não funcionais, decisões arquiteturais, diagramas UML, regras de negócio, modelagem do PostgreSQL e licença MIT. O dashboard passou de quatro para doze indicadores reais já fornecidos pela API, com teste de contrato no frontend. O frontend separa o pacote de gráficos dos demais vendors para reduzir o maior bundle JavaScript de 781 kB para 449 kB; o chunk de gráficos ficou com 315 kB. O exercício original e o `if/else` foram preservados.

**Verificações executadas:** `docker compose up --build -d --wait` construiu as imagens e marcou PostgreSQL, backend e frontend como saudáveis. `mvn verify` passou, incluindo seis cenários de `AreaAgricolaTest` e `PersistenciaTest` com PostgreSQL 17/Testcontainers; no Docker Desktop, foi necessário usar `TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal` e desativar Ryuk somente para a execução local. `python scripts/testar_api.py` passou no fluxo integrado de autenticação, isolamento entre contas, áreas, safras, despesas, colheitas, concorrência de estoque e indicadores. Os testes do frontend passaram em 3 casos e o build TypeScript/Vite foi concluído; o teste de contrato confirma os 12 indicadores do dashboard. O teste Python passou em 1 caso. O importer foi compilado com GCC 14 e warnings estritos; a execução separou corretamente a fazenda válida da linha inválida do CSV de exemplo. Na interface, cadastro de conta e fazenda foram exercitados no navegador; o painel mostrou todos os indicadores com dados persistidos e a visualização móvel não apresentou rolagem horizontal. A sintaxe do Compose de produção também foi validada com domínio reservado.

**Pendências de verificação e produto:** os testes automatizados de UI ainda são pequenos e não substituem uma suíte de navegador. A máquina não tinha Maven/npm no PATH, Pandas instalado ou GCC Windows funcional; as verificações correspondentes foram executadas em contêineres Linux. O workflow remoto ainda não foi executado no GitHub. A sintaxe do Compose de produção foi validada localmente com o domínio reservado `agroflow.example.org`, mas nenhum servidor foi provisionado e o projeto não possui URL pública. Mapa interativo, integração meteorológica e provisionamento do primeiro administrador continuam fora do MVP.

## Revisão de portfólio e documentação (11 de dezembro de 2026)

**Comportamento anterior:** o README do AgroFlow apresentava o MVP e os comandos gerais, mas não mostrava uma requisição autenticada com resposta nem apontava uma decisão técnica no código. O README do perfil ainda não resumia a formação, a busca por uma primeira vaga de backend ou o estágio atual dos projetos.

**O que mudou:** a proposta do README do perfil prioriza AgroFlow, com Jarvis como projeto secundário explicitamente identificado como fundação. O README do AgroFlow agora descreve o fluxo disponível, mostra o cadastro autenticado de uma fazenda, explica o bloqueio por produtor em `GestaoService` e organiza configuração, execução e testes. Não foram alterados código, credenciais ou configurações de acesso.

**Como foi conferido:** as informações foram comparadas com os arquivos públicos de controllers, serviços, DTOs, migrations, testes, `pom.xml`, Docker Compose, `.env.example` e workflow. Os links relativos do README foram conferidos no checkout local. A busca pública do perfil não encontrou um repositório ImobFlow acessível; portanto ele não foi descrito como funcionalidade verificada.

**Verificações executadas:** os links relativos do README e `git diff --check` nos arquivos de documentação passaram. Em contêiner Node.js 22, `npm ci`, `npm test` (3 testes) e `npm run build` passaram; o Vite exibiu avisos de diretivas `use client` ignoradas e concluiu o build. A suíte Maven executou os 6 casos de `AreaAgricolaTest`, mas `PersistenciaTest` não conseguiu iniciar porque o contêiner Maven não tinha acesso ao socket Docker. `python -m unittest discover -s analytics -v` não importou por falta de `pandas`; `python -m unittest discover -s importer -v` não compilou porque o `collect2.exe` da instalação GCC local não foi encontrado.

**Verificações pendentes:** `python scripts/testar_api.py` não foi executado porque a composição local e o banco já estavam ativos; o teste cria registros no banco. O workflow remoto e o fluxo HTTP completo continuam sem nova execução nesta revisão.
