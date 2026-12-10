# Arquitetura e plano de habilidades

## Ponto de partida

Hoje, `AreaAgricola` calcula as áreas e verifica as condições de ocupação em `operacaoPermitida()`. O `Main`, no pacote `com.agroflow`, cria a área do exemplo e usa o resultado no seu `if/else` para exibir a mensagem correspondente. O código está organizado no padrão Java `backend/src/main/java`, com o domínio em `com.agroflow.model`. Os dados ficam em memória durante a execução.

## Arquitetura proposta

O backend será um monólito modular em Java com Spring Boot. A interface e a ferramenta de análise consultarão a API do backend. O importador terá execução independente.

```mermaid
flowchart TB
    Web["Interface web · React e TypeScript"] -->|HTTPS / REST| Controller
    Python["Python · análise e relatórios"] -->|Consumo da API| Controller
    subgraph Backend["Backend principal · Java e Spring Boot"]
        Controller --> Service --> Repository
    end
    Repository --> Banco[(PostgreSQL)]
    Arquivos["Arquivos agrícolas"] --> C["Ferramenta em C · processamento e validação"]
```

A estrutura atual contém apenas o ponto de entrada `com.agroflow.Main` e o modelo `com.agroflow.model.AreaAgricola`. Os pacotes `controller`, `service`, `repository`, `dto`, `config`, `exception` e `security` serão introduzidos somente quando a aplicação ganhar essas responsabilidades.

No estágio planejado, o controller receberá as requisições HTTP, o service aplicará as regras de negócio e o repository fará o acesso ao PostgreSQL. Essa divisão manterá a regra de área disponível reutilizável quando houver uma API. Python cuidará dos relatórios e C da validação de arquivos.

## Habilidades e aplicação no AgroFlow

| Habilidade | Aplicação | Situação nesta etapa |
| --- | --- | --- |
| Java | Desenvolver o backend | Em uso no exercício de áreas |
| Spring Boot | Construir a aplicação web principal | Planejada |
| Python | Analisar dados agrícolas e gerar relatórios | Planejada |
| C | Processar e validar arquivos agrícolas | Planejada |
| PostgreSQL | Armazenar dados e consultar registros | Planejada |
| SQL | Consultar tabelas, relacionar registros e calcular indicadores | Planejada |
| APIs REST | Conectar a interface e a análise de dados ao backend | Planejada |
| Orientação a objetos | Modelar entidades, interfaces e regras de negócio | Iniciada com o record que representa a área agrícola |
| Git | Versionar código e documentação | Histórico de commits na branch `main` |
| GitHub | Hospedar o repositório, acompanhar issues e revisar pull requests | Repositório público criado. Issues e pull requests previstos |
| Docker | Preparar ambientes de desenvolvimento e produção | Planejada |
| Suporte técnico | Diagnosticar erros, consultar logs e investigar incidentes | Planejada |
| Engenharia de Software | Descrever requisitos, arquitetura e critérios de qualidade | Iniciada com a regra de área e seus cenários |
| Resolução de problemas | Investigar comportamentos e implementar correções | Praticada na verificação dos limites de área |
| Organização | Manter documentação, planejar backlog e sprints | Estrutura e documentação iniciadas; backlog e sprints previstos |
| Comunicação | Explicar decisões e apresentar o projeto tecnicamente | Iniciada com o README e o histórico |

SOLID e Clean Code serão introduzidos conforme surgirem novas responsabilidades. Os cenários documentados da regra de área servirão de base para testes automatizados. Segurança, CI/CD e cloud computing entrarão gradualmente com a evolução da API e da entrega da aplicação.
