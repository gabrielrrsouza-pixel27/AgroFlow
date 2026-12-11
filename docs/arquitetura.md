# Arquitetura do AgroFlow

## Estado atual

O AgroFlow é um monólito modular para gestão agrícola, executado localmente com Docker Compose. O backend Java 21 expõe uma API REST; PostgreSQL armazena os registros; o frontend React consome a API; Analytics em Python consulta os relatórios autorizados; o importador em C valida arquivos CSV de forma independente.

```mermaid
flowchart LR
    Browser["React · TypeScript"] -->|REST · JWT| API["Spring Boot · MVC"]
    API --> Service["Gestão · validação · transações"]
    Service --> DB[("PostgreSQL · Flyway")]
    Python["Analytics · Python"] -->|REST · JWT| API
    CSV["CSV local"] --> C["Importer · C17"]
```

A interface inicia em `http://localhost:8088`. O Swagger UI fica em `/swagger-ui/index.html` e a verificação de saúde em `/actuator/health`.

## Responsabilidades implementadas

| Módulo | Responsabilidade atual |
| --- | --- |
| `backend/src/main/java/com/agroflow/AgroFlowApplication.java` | Inicializa o Spring Boot. |
| `com.agroflow.gestao` | DTOs validados, endpoints, regras de fazendas/talhões/safras/insumos/despesas/colheitas, movimentação de estoque, consultas do dashboard e erros HTTP. |
| `com.agroflow.seguranca` | Cadastro e login, BCrypt, emissão e validação de JWT, perfis e resolução do titular dos dados. |
| `com.agroflow.model` | Record `AreaAgricola` do exercício original e classe `Fazenda` de domínio. A persistência operacional de fazendas e demais registros está no serviço SQL. |
| `backend/src/main/resources/db/migration` | Esquema PostgreSQL e vínculos entre usuários, fazendas, talhões, safras, despesas, colheitas e estoque. |
| `frontend/src` | Rotas de acesso, painel, cadastros, filtros, perfil, configurações e interface responsiva em português. TanStack Query sincroniza os dados da API. |
| `analytics` | Consulta os relatórios autorizados e exporta produção para CSV e gráfico PNG. |
| `importer/src/importer.c` | Lê CSV delimitado por ponto e vírgula e separa registros válidos e erros. |
| `docker-compose.yml` | Inicia frontend, backend e PostgreSQL com health checks e volume persistente. |

## Persistência e segurança

Flyway controla as migrations. Hibernate valida o esquema (`ddl-auto: validate`); o domínio agrícola usa SQL parametrizado com `NamedParameterJdbcTemplate`, e a conta de usuário usa Spring Data JPA. As mutações de negócio são transacionais. Um bloqueio da linha do produtor serializa operações críticas concorrentes e as chaves estrangeiras compostas impedem vínculos entre titulares diferentes.

As rotas protegidas exigem JWT assinado com HS256. O segredo vem de `JWT_SECRET`; senhas são armazenadas com BCrypt. Cada consulta e alteração usa o titular autenticado. Tokens expirados, contas inativas ou divergências entre as claims e a conta persistida são rejeitados. O cadastro público cria produtores; produtores podem cadastrar operadores. Não há fluxo para provisionar o primeiro perfil `ADMIN`.

## Estrutura relevante

```text
backend/
  pom.xml
  src/main/java/com/agroflow/
    AgroFlowApplication.java
    gestao/
    model/
    seguranca/
  src/main/resources/
    application.yaml
    db/migration/
  src/test/java/com/agroflow/
frontend/
  src/
  tests/
analytics/
importer/
docs/
.github/workflows/verificacao.yml
```

## Regras demonstradas

- Área positiva e soma dos talhões limitada pela área da fazenda.
- Talhões, safras, despesas e colheitas vinculados a registros do mesmo produtor.
- Safras encerradas não recebem novas despesas ou colheitas.
- Datas de colheita respeitam o plantio e a previsão; área colhida não ultrapassa o talhão.
- Saldo de estoque não fica negativo; cada entrada ou saída é registrada na mesma transação.
- Indicadores usam `NULLIF` para proteger divisões por zero.
- Exclusões respeitam os vínculos do banco; o histórico de estoque não pode ser apagado pela API.

## Escopo e próximos passos

A plataforma cobre o fluxo básico de fazendas, talhões, safras, insumos, despesas, colheitas, estoque e relatórios. O dashboard apresenta 12 indicadores calculados a partir da API, além das séries de despesas, distribuição por cultura e produtividade por fazenda. Ainda não há mapa interativo, integração meteorológica, testes automatizados de componentes React, fluxo de provisionamento administrativo nem implantação pública verificada. O arquivo `compose.producao.yml` é uma preparação; não representa serviço publicado ou domínio ativo.

As competências listadas descrevem a ênfase planejada de cada tecnologia no desenvolvimento, não uma avaliação do domínio atual do estudante.

| Competência | Uso planejado ou atual |
| --- | --- |
| Java e Spring Boot | API, autenticação e regras de negócio do MVP. |
| PostgreSQL e SQL | Persistência relacional, migrations e indicadores. |
| Orientação a objetos | Modelos e separação de responsabilidades do domínio. |
| APIs REST e segurança | Integração autenticada entre frontend, backend e Analytics. |
| React e TypeScript | Interface de gestão e dashboard. |
| Git e GitHub | Histórico de mudanças e workflow de integração contínua configurado. |
| Docker e DevOps | Ambiente local reproduzível e automação de verificações. |
| Testes automatizados | Testes de regra, persistência e fluxo de API; ampliar os testes de UI. |
| Python | Consumo da API e geração de relatórios. |
| Linguagem C | Validação de CSV para importação. |

Consulte [Requisitos](requisitos.md), [Decisões arquiteturais](decisoes-arquiteturais.md), [Diagramas UML](diagramas.md), [Regras de negócio](regras-de-negocio.md), [Modelagem de dados](modelagem.md), [Instalação e produção](producao.md), [Guia de estudos](GUIA-DE-ESTUDOS.md) e [Histórico](historico.md) para contratos, comandos, decisões e resultados de verificação.
