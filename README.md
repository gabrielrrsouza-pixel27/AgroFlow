# AgroFlow

Projeto de estudo de gestão agrícola com Java como tecnologia principal. A primeira funcionalidade responde a uma pergunta: os dois talhões cabem na área da propriedade?

## Executar a primeira versão

Com um JDK instalado (versão usada na verificação: 21), abra o PowerShell na raiz do projeto e execute:

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -encoding UTF-8 -d out backend/src/AreaAgricola.java backend/src/Main.java
java -cp out Main
```

O exemplo de [Main.java](backend/src/Main.java) usa uma área total de 500 e dois talhões de 200 e 156. A saída esperada é:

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
| `backend/` | Cálculo e verificação de áreas agrícolas | Aplicação Java de console executável |
| `analytics/` | Análise de dados e relatórios agrícolas em Python | Planejado |
| `importer/` | Processamento e validação de arquivos agrícolas em C | Planejado |
| `frontend/` | Interface web em React e TypeScript | Planejado |
| `docs/` | Histórico técnico, arquitetura e habilidades | Documentação disponível |

## Documentação

- [Histórico de desenvolvimento e cenários verificados](docs/historico.md)
- [Arquitetura proposta e plano de habilidades](docs/arquitetura.md)

O histórico de commits começa com o registro da primeira versão de console na branch `main`. Use `git log --oneline` para consultar os commits e `git status` para conferir alterações locais.
