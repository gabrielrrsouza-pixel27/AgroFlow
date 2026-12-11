# Requisitos do AgroFlow

## Funcionais

| ID | Requisito | Situação do MVP |
| --- | --- | --- |
| RF-01 | Criar conta de produtor e autenticar por e-mail e senha. | Implementado com BCrypt e JWT. |
| RF-02 | Cadastrar, consultar, editar e excluir fazendas, respeitando seus vínculos. | Implementado pela API e interface. |
| RF-03 | Cadastrar talhões associados a fazendas e limitar a área ocupada. | Implementado e validado no serviço. |
| RF-04 | Gerenciar safras por talhão, com datas e estados. | Implementado com validação cronológica. |
| RF-05 | Gerenciar insumos e consultar estoque mínimo. | Implementado; saldo alterado por movimentação. |
| RF-06 | Registrar entradas e saídas auditáveis de estoque. | Implementado; operação transacional e concorrência testada. |
| RF-07 | Registrar despesas e colheitas vinculadas a safras ativas. | Implementado com validação de valores, datas e áreas. |
| RF-08 | Consultar indicadores e relatórios por fazenda e período. | Implementado com área, custos, produção, produtividade e estoque baixo. |
| RF-09 | Separar os dados de cada produtor e permitir operador da equipe. | Implementado para consulta e movimentação de estoque pelo operador. |
| RF-10 | Exportar indicadores autorizados em CSV e gráfico. | Implementação inicial em Python. |
| RF-11 | Validar CSV de fazendas e gerar arquivos de válidos e erros. | Implementação inicial em C17. |
| RF-12 | Apresentar interface adaptável em português brasileiro. | Implementado para os fluxos do MVP. |
| RF-13 | Oferecer mapa interativo, dados meteorológicos e relatórios avançados. | Não implementado; depende de coordenadas, provedor e escopo adicional. |

## Não funcionais

| ID | Requisito | Como é atendido / limite |
| --- | --- | --- |
| RNF-01 | Executar com versões compatíveis da stack. | Backend Java 21 e Spring Boot 3.5; frontend Node 22; PostgreSQL 17. |
| RNF-02 | Preservar dados entre reinícios locais. | Volume nomeado do PostgreSQL no Docker Compose. |
| RNF-03 | Versionar alterações de esquema. | Migrations Flyway V1 e V2; Hibernate em modo `validate`. |
| RNF-04 | Não armazenar senha em texto puro. | BCrypt; a API nunca retorna o hash. |
| RNF-05 | Autenticar rotas privadas e isolar produtores. | JWT assinado e titular resolvido pela conta persistida; FKs compostas. |
| RNF-06 | Evitar SQL injection. | Valores de consultas são parametrizados; nomes de tabela vêm de lista permitida. |
| RNF-07 | Manter saldo e histórico consistentes sob concorrência. | Transação, bloqueio da linha do produtor e registro da movimentação. |
| RNF-08 | Validar dados antes da persistência. | Bean Validation nos DTOs, regras de serviço e constraints SQL. |
| RNF-09 | Permitir verificação automatizada. | JUnit, Testcontainers, Node test, unittest e script integrado de API; workflow GitHub Actions configurado. |
| RNF-10 | Entregar ambiente local reproduzível. | Dockerfiles multi-stage e Compose com health checks. |
| RNF-11 | Não expor credenciais no repositório. | `.env` ignorado; configuração local gerada aleatoriamente; `.env.example` usa nomes sem valores reais. |
| RNF-12 | Disponibilizar interface móvel e acessível para fluxos comuns. | Layout responsivo, rótulos, estados vazios e erros; ampliar testes automatizados de navegador. |
| RNF-13 | Estar preparado para produção. | Compose com Caddy e instruções de backup; deployment público ainda não executado nem certificado. |

## Fora do MVP

O MVP não inclui mapas georreferenciados, integração meteorológica, provisionamento seguro do primeiro administrador, conversões de unidades, upload CSV pela API, suíte completa de testes visuais, backups automáticos gerenciados ou domínio de produção. Essas lacunas não devem ser apresentadas como funcionalidades prontas.
