# Histórico de desenvolvimento

## Do primeiro exercício à versão atual

1. **Organização do projeto.** Foram criadas as pastas `backend/`, `analytics/`, `importer/`, `frontend/` e `docs/`. O módulo Java que estava em `main/` passou para `backend/`. As referências de módulos do IntelliJ foram ajustadas. O projeto ganhou um README e um `.gitignore` para configurações locais da IDE, saídas de compilação e dependências.
2. **Primeiro exercício em Java.** O autor do projeto definiu a área total e as áreas de dois talhões, somou as áreas utilizadas, calculou o saldo e escreveu um `if/else` para decidir se a operação era permitida. O programa também exibia as três áreas no console.
3. **Refatoração.** Os valores e os cálculos passaram para o record [AreaAgricola](../backend/src/AreaAgricola.java). Durante a refatoração, a condição foi movida para um método e a escolha da mensagem passou a usar um operador ternário.
4. **Decisão do autor.** A verificação explícita com `if/else` voltou para [Main.java](../backend/src/Main.java), junto às mensagens de aprovação e recusa. O record continua responsável pela soma dos talhões e pelo cálculo do saldo.
5. **Versionamento.** O repositório Git local foi iniciado na branch `main`. O primeiro registro reúne o código e a documentação desta etapa. Os passos anteriores foram reconstruídos a partir do desenvolvimento acompanhado.
6. **Portfólio no GitHub.** O projeto ganhou uma capa ilustrada, atalhos de navegação e uma tabela de exemplos no README. O autor escolheu visibilidade pública para o [repositório AgroFlow](https://github.com/gabrielrrsouza-pixel27/AgroFlow).

## Regra implementada

Todas as áreas usam a mesma unidade. A área utilizada é a soma dos dois talhões. A área disponível é o total menos a área utilizada. Para entrar no `if`, a área total e cada talhão precisam ser positivos, e o saldo precisa ser maior ou igual a zero. Assim, ocupar toda a propriedade é permitido. Após exibir a decisão, o programa imprime os valores calculados, inclusive quando há excesso.

## Verificação executada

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
