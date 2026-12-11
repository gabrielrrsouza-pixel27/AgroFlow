# Decisões arquiteturais

As decisões abaixo registram escolhas do MVP. Reavalie-as se surgirem novos requisitos; não tratá-las como decisões imutáveis.

## ADR-001: monólito modular

**Decisão:** manter uma API Spring Boot única, separada em pacotes de gestão e segurança, com os módulos auxiliares Python e C executados como ferramentas independentes.

**Motivo:** o escopo atual é pequeno e os fluxos agrícolas compartilham persistência e transações. Um monólito reduz custo de desenvolvimento e operação; microsserviços adicionariam rede e deploys independentes sem necessidade comprovada.

**Consequência:** módulos Java compartilham processo e banco. Interfaces REST internas ainda não são necessárias. Python consome a API; o importer trabalha com arquivos locais.

## ADR-002: PostgreSQL com Flyway e SQL parametrizado

**Decisão:** usar PostgreSQL, migrations Flyway e `NamedParameterJdbcTemplate` para as operações do domínio agrícola. Spring Data JPA é usado para a entidade de usuário.

**Motivo:** SQL explícito torna visíveis os limites, agregações e bloqueios concorrentes; Flyway permite reproduzir e validar o esquema. O repositório de usuários aproveita as abstrações JPA já integradas ao Spring.

**Consequência:** a persistência atual combina JDBC e JPA. O esquema é a fonte de verdade; Hibernate valida, mas não gera tabelas. A aplicação não possui uma entidade JPA por tabela agrícola.

## ADR-003: isolamento de dados pelo titular

**Decisão:** cada linha agrícola carrega `dono`; as FKs entre registros incluem o titular. O titular vem da conta no JWT validado, e não de campos enviados pelo cliente.

**Motivo:** impedir que identificadores de outro produtor sejam usados para consultar ou associar registros alheios.

**Consequência:** operações de domínio precisam filtrar pelo dono. A linha do usuário titular é bloqueada em transações críticas, serializando alterações do mesmo produtor. Isso é simples e seguro para o MVP, mas limita throughput por produtor.

## ADR-004: JWT e senha BCrypt

**Decisão:** autenticação stateless com tokens JWT HS256 de curta duração e hashes de senha BCrypt. O segredo é carregado de variável de ambiente.

**Motivo:** atende aos clientes web e Python sem sessão compartilhada no servidor e evita persistir senha recuperável.

**Consequência:** tokens são invalidados se a conta for desativada ou seus dados de identidade/perfil mudarem. O MVP ainda precisa de mecanismo operacional para criar o primeiro administrador e rotacionar tokens.

## ADR-005: Docker Compose como ambiente local

**Decisão:** executar PostgreSQL, backend e frontend com Compose, builds multi-stage e health checks.

**Motivo:** padronizar o ambiente sem exigir instalação local de Node, Maven ou PostgreSQL e facilitar a reprodução por recrutadores e colegas.

**Consequência:** o Compose local é validado. A composição com Caddy documenta uma opção de produção, mas não substitui deploy, domínio, monitoramento ou backup verificados.
