<h1 align="center"><img src="docs/assets/agroflow.svg" alt="AgroFlow — Gestão de áreas agrícolas" width="100%"></h1>

<p align="center">
  <a href="#mvp-atual">Conhecer o MVP</a> ·
  <a href="#executar-localmente">Executar</a> ·
  <a href="#estrutura">Explorar o projeto</a> ·
  <a href="docs/arquitetura.md">Ver arquitetura</a> ·
  <a href="docs/historico.md">Consultar histórico</a>
</p>

**Dois talhões cabem na mesma propriedade?** O AgroFlow começou com essa pergunta e evoluiu para um MVP de gestão agrícola com API Java, banco PostgreSQL e interface web. O sistema permite registrar fazendas, talhões, safras, insumos, despesas e colheitas, acompanhando áreas, estoque e indicadores por produtor.

| Área da propriedade | Talhão A | Talhão B | Área disponível | Decisão |
| ---: | ---: | ---: | ---: | --- |
| 500 | 200 | 156 | 144 | Permitida |
| 500 | 200 | 300 | 0 | Permitida |
| 500 | 200 | 301 | −1 | Recusada |

## MVP atual

O painel apresenta área total, utilizada e disponível, safras ativas e despesas, com filtros por fazenda e período. Relatórios incluem custos, produtividade e produção por propriedade. A API valida vínculos e limites de área, registra movimentações de estoque e separa os dados por produtor. Cadastro e login usam senhas com BCrypt e tokens JWT.

O frontend tem páginas de acesso, dashboard, cadastros, estoque, relatórios, perfil e configurações. O módulo Python consulta a API e exporta CSV e gráfico; o importador em C17 separa linhas válidas e inválidas de um CSV de fazendas.

Este é um MVP de portfólio, não uma implantação em produção. Mapa interativo, dados meteorológicos e hospedagem pública ainda não estão disponíveis. A composição de produção está documentada, mas não foi publicada nem validada em um domínio.

## Tecnologias que o projeto demonstrará

A ênfase planejada de cada competência corresponde ao papel que ela terá no desenvolvimento; não é uma avaliação do domínio atual.

| Competência | Aplicação prevista no AgroFlow |
| --- | --- |
| Java e Spring Boot | Construir o backend que recebe consultas e registra alterações nas fazendas. |
| PostgreSQL e SQL | Relacionar fazendas, talhões e safras e consultar a área ocupada por propriedade. |
| Orientação a objetos | Manter as regras de ocupação junto aos dados da área agrícola, como no modelo Java atual. |
| APIs REST e segurança | Disponibilizar os dados ao painel e controlar quem pode consultar ou editar cada propriedade. |
| React e TypeScript | Construir os cartões, filtros e gráficos que apresentam os dados da fazenda. |
| Git e GitHub | Registrar a evolução do projeto e revisar mudanças no código e na documentação. |
| Docker e DevOps | Executar os serviços em contêineres e automatizar a verificação e a entrega de versões. |
| Testes automatizados | Conferir os limites da regra de ocupação, incluindo o saldo zero e o excesso de área. |
| Python | Analisar os dados agrícolas e gerar relatórios por safra. |
| Linguagem C | Ler arquivos agrícolas e validar seus registros antes da importação. |

## Executar localmente

Requisitos: Docker Desktop com Docker Compose e Python 3. Na raiz do projeto, abra o PowerShell e execute:

```powershell
python scripts/configurar.py
docker compose up --build -d --wait
```

O script cria `.env` com segredos aleatórios e não altera um arquivo que já exista. A interface abre em [http://localhost:8088](http://localhost:8088), a documentação OpenAPI em [http://localhost:8088/swagger-ui/index.html](http://localhost:8088/swagger-ui/index.html) e a saúde do backend em [http://localhost:8088/actuator/health](http://localhost:8088/actuator/health). Crie sua conta pela tela inicial. O PostgreSQL persiste os dados no volume `dados`.

Para parar os serviços sem apagar o banco:

```powershell
docker compose down
```

O exercício original de áreas continua disponível em [Main.java](backend/src/main/java/com/agroflow/Main.java) e [AreaAgricola.java](backend/src/main/java/com/agroflow/model/AreaAgricola.java); a aplicação web inicia em [AgroFlowApplication.java](backend/src/main/java/com/agroflow/AgroFlowApplication.java).

## Verificações

Com as ferramentas correspondentes instaladas, os comandos usados pelo workflow são:

```powershell
mvn -B -f backend/pom.xml verify
Push-Location frontend; npm ci; npm test; npm run build; Pop-Location
python -m pip install -r analytics/requirements.txt
python -m unittest discover -s analytics -v
python -m unittest discover -s importer -v
```

Com os serviços locais ativos, `python scripts/testar_api.py` exercita cadastro, isolamento entre contas, limites de área, safras, colheitas, despesas e saídas concorrentes de estoque. O teste cria registros descartáveis no banco local.

## Estrutura

| Pasta | Responsabilidade | Estágio |
| --- | --- | --- |
| [backend/](backend/) | API REST, autenticação, regras de negócio, migrations e PostgreSQL | MVP implementado |
| [frontend/](frontend/) | Interface React responsiva conectada à API | MVP implementado |
| [analytics/](analytics/) | Indicadores e exportação CSV/gráficos usando a API | Implementação inicial |
| [importer/](importer/) | Validação de CSV de fazendas em C17 | Implementação inicial |
| [docs/](docs/) | Arquitetura, histórico, instalação, estudo e portfólio | Em atualização contínua |
| [.github/workflows/](.github/workflows/) | Build, testes e verificação integrada | Workflow configurado |

## Documentação

- [Histórico de desenvolvimento e cenários verificados](docs/historico.md)
- [Índice de versões, arquivos alterados e diferenças de código](docs/versoes.md)
- [Arquitetura implementada e plano de habilidades](docs/arquitetura.md)
- [Requisitos funcionais e não funcionais](docs/requisitos.md)
- [Decisões arquiteturais](docs/decisoes-arquiteturais.md)
- [Diagramas UML e fluxos](docs/diagramas.md)
- [Regras de negócio e cobertura](docs/regras-de-negocio.md)
- [Modelagem relacional e migrations](docs/modelagem.md)
- [Guia de estudos](docs/GUIA-DE-ESTUDOS.md)
- [Instalação e produção](docs/producao.md)
- [Materiais para portfólio](docs/portfolio.md)

## Licença

Distribuído sob a [licença MIT](LICENSE).

O índice de versões é atualizado pelo workflow do GitHub. Não há demonstração pública ou serviço contratado; a aplicação é executada localmente com Docker Compose.
