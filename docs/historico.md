# Histórico de desenvolvimento

## Do primeiro exercício à versão atual

1. **Organização do projeto.** Foram criadas as pastas `backend/`, `analytics/`, `importer/`, `frontend/` e `docs/`. O módulo Java que estava em `main/` passou para `backend/`. As referências de módulos do IntelliJ foram ajustadas. O projeto ganhou um README e um `.gitignore` para configurações locais da IDE, saídas de compilação e dependências.
2. **Primeiro exercício em Java.** O autor do projeto definiu a área total e as áreas de dois talhões, somou as áreas utilizadas, calculou o saldo e escreveu um `if/else` para decidir se a operação era permitida. O programa também exibia as três áreas no console.
3. **Refatoração.** Os valores e os cálculos passaram para o record [AreaAgricola](../backend/src/AreaAgricola.java). Durante a refatoração, a condição foi movida para um método e a escolha da mensagem passou a usar um operador ternário.
4. **Decisão do autor.** A verificação explícita com `if/else` voltou para [Main.java](../backend/src/Main.java), junto às mensagens de aprovação e recusa. O record continua responsável pela soma dos talhões e pelo cálculo do saldo.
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

Os comandos para reproduzir o exercício estão no [README](../README.md#executar-a-primeira-versão).

## Encapsulamento da regra de ocupação

As quatro comparações que estavam no `Main` passaram para `AreaAgricola.operacaoPermitida()`. O método retorna um booleano e o `if/else` do autor escolhe a mensagem no console. O exemplo original foi executado e os seis cenários da tabela acima foram conferidos diretamente no novo método.
