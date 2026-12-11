# Diagramas UML

## Componentes e integrações

```mermaid
flowchart LR
    UI["Frontend React"] -->|HTTPS / JSON · JWT| API["API Spring MVC"]
    API --> AUTH["Spring Security · JWT"]
    API --> DOM["GestãoService · regras"]
    DOM --> SQL["PostgreSQL · Flyway"]
    PY["Analytics Python"] -->|REST autenticada| API
    CSV["Arquivo CSV"] --> IMPORT["Importer C17"]
```

## Sequência: registrar uma fazenda

```mermaid
sequenceDiagram
    actor Produtor
    participant UI as Frontend
    participant SEC as Spring Security
    participant API as GestaoController
    participant SVC as GestaoService
    participant DB as PostgreSQL
    Produtor->>UI: Preenche fazenda
    UI->>API: POST /api/v1/fazendas + JWT
    SEC->>SEC: Valida assinatura, expiração e titular
    SEC->>API: Authentication autenticada
    API->>SVC: DTO validado + titular + campos
    SVC->>DB: Transação, bloqueia titular e verifica regras
    DB-->>SVC: Registro persistido
    SVC-->>UI: Fazenda criada (201)
    UI-->>Produtor: Atualiza tabela e indicadores
```

## Sequência: saída concorrente de estoque

```mermaid
sequenceDiagram
    participant A as Solicitação A
    participant B as Solicitação B
    participant S as GestaoService
    participant DB as PostgreSQL
    par Duas solicitações concorrentes
        A->>S: POST /api/v1/estoque/saida
        B->>S: POST /api/v1/estoque/saida
    end
    S->>DB: Bloqueia a linha do titular (FOR UPDATE)
    S->>DB: Lê saldo e valida quantidade
    S->>DB: Atualiza insumo e insere histórico na transação
    DB-->>A: Uma operação confirma
    S->>DB: Segunda solicitação lê saldo atualizado
    DB-->>B: Recusa se o saldo não for suficiente
```

A sequência representa o comportamento coberto pelo script integrado: duas saídas sobre o mesmo saldo não podem criar saldo negativo. A ordem real de conclusão depende do agendamento das transações.
