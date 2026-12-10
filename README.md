<h1 align="center"><img src="docs/assets/agroflow.svg" alt="AgroFlow — Gestão de áreas agrícolas" width="100%"></h1>

<p align="center">
  <a href="#executar-a-primeira-versão">Executar</a> ·
  <a href="#estrutura">Explorar o projeto</a> ·
  <a href="docs/arquitetura.md">Ver arquitetura</a> ·
  <a href="docs/historico.md">Consultar histórico</a>
</p>

**Dois talhões cabem na mesma propriedade?** O AgroFlow começou com essa pergunta. A primeira versão, escrita em Java, soma as áreas dos talhões, calcula o espaço disponível e informa se a ocupação é permitida.

| Área da propriedade | Talhão A | Talhão B | Área disponível | Decisão |
| ---: | ---: | ---: | ---: | --- |
| 500 | 200 | 156 | 144 | Permitida |
| 500 | 200 | 300 | 0 | Permitida |
| 500 | 200 | 301 | −1 | Recusada |

## Executar a primeira versão

Com um JDK instalado (versão usada na verificação: 21), abra o PowerShell na raiz do projeto e execute:

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -encoding UTF-8 -d out backend/src/main/java/com/agroflow/Main.java backend/src/main/java/com/agroflow/model/AreaAgricola.java
java -cp out com.agroflow.Main
```

O exemplo de [Main.java](backend/src/main/java/com/agroflow/Main.java) usa uma área total de 500 e dois talhões de 200 e 156. A saída esperada é:

```text
A operação é permitida.
Área total: 500.0
Área utilizada: 356.0
Área disponível: 144.0
```

Para experimentar o outro ramo do `if/else`, troque o terceiro argumento de `new AreaAgricola(500.0, 200.0, 156.0)` por `301.0` e compile novamente. Os talhões somarão 501, o saldo será −1 e o programa exibirá “A operação não é permitida.”

## Estrutura

| Pasta | Responsabilidade | Estágio |
| --- | --- | --- |
| [backend/src/main/java/com/agroflow/](backend/src/main/java/com/agroflow/) | Ponto de entrada da aplicação Java | Implementado |
| [backend/src/main/java/com/agroflow/model/](backend/src/main/java/com/agroflow/model/) | Objetos e regras do domínio agrícola | Implementado no exercício atual |
| [analytics/](analytics/) | Análise de dados e relatórios agrícolas em Python | Planejado |
| [importer/](importer/) | Processamento e validação de arquivos agrícolas em C | Planejado |
| [frontend/](frontend/) | Interface web em React e TypeScript | Planejado |
| [docs/](docs/) | Histórico técnico, arquitetura e habilidades | Documentação disponível |

## Documentação

- [Histórico de desenvolvimento e cenários verificados](docs/historico.md)
- [Índice de versões, arquivos alterados e diferenças de código](docs/versoes.md)
- [Arquitetura proposta e plano de habilidades](docs/arquitetura.md)

O índice é gerado a partir da primeira versão e atualizado no GitHub a cada envio à `main`. Ao fazer commit, descreva a mudança em uma frase que você gostaria de encontrar no histórico. Cada entrada usa essa frase e abre a comparação linha a linha. Use `git status` para conferir o que ainda está no seu computador.
