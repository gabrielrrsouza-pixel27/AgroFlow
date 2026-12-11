# AgroFlow

Aplicação de gestão agrícola para organizar fazendas, talhões, safras, despesas, colheitas e estoque. Produtores e operadores podem acompanhar as operações por uma API autenticada e uma interface web.

> MVP de portfólio executado localmente. Não há implantação pública.

## Funcionalidades disponíveis

- Cadastro e login com senha armazenada com BCrypt e autenticação por JWT.
- Cadastro e gestão de fazendas, talhões, safras, insumos, despesas e colheitas.
- Validação de área disponível, vínculos entre registros e titularidade dos dados.
- Movimentação de estoque com histórico e bloqueio de saldo negativo.
- Painel e relatórios de despesas, produção, custos e produtividade.
- Módulo Python que consulta a API e exporta produção para CSV e gráfico PNG; importador em C17 que valida arquivos CSV.

## Exemplo de uso da API

Crie uma conta em `POST /api/v1/auth/register` (ou pela tela inicial) e use o token retornado para cadastrar uma fazenda:

```http
POST /api/v1/fazendas HTTP/1.1
Host: localhost:8088
Authorization: Bearer <JWT retornado por /api/v1/auth/register>
Content-Type: application/json

{"nome":"Aurora","cidade":"Rio Verde","estado":"GO","areaTotal":500}
```

Resposta `201 Created` (valores ilustrativos):

```json
{
  "id": 1,
  "dono": 1,
  "nome": "Aurora",
  "cidade": "Rio Verde",
  "estado": "GO",
  "area_total": 500.0000,
  "criado_em": "2026-12-11T10:00:00Z",
  "atualizado_em": "2026-12-11T10:00:00Z"
}
```

## Decisão de implementação

As alterações de um mesmo produtor são serializadas antes da leitura de saldos. Em [`GestaoService`](backend/src/main/java/com/agroflow/gestao/GestaoService.java), o método `bloquear` usa `SELECT ... FOR UPDATE`, e as operações de gravação são transacionais. Assim, duas movimentações simultâneas não validam o estoque contra o mesmo saldo antigo. O comentário no próprio código registra essa regra.

## Executar localmente

Para subir a aplicação, tenha Docker Desktop com Docker Compose e Python 3 instalados. Na raiz do repositório, abra o PowerShell:

```powershell
python scripts/configurar.py
docker compose up --build -d --wait
```

O script cria `.env` com valores aleatórios para `POSTGRES_PASSWORD` e `JWT_SECRET`, além de `WEB_PORT=8088`; ele não sobrescreve um `.env` existente. Os nomes e valores de exemplo estão em [`.env.example`](.env.example).

- Interface: [http://localhost:8088](http://localhost:8088)
- OpenAPI: [http://localhost:8088/swagger-ui/index.html](http://localhost:8088/swagger-ui/index.html)
- Saúde da API: [http://localhost:8088/actuator/health](http://localhost:8088/actuator/health)

Para parar os serviços sem apagar o volume do banco:

```powershell
docker compose down
```

## Testes e verificações

O backend usa Java 21 e Maven; o teste de persistência inicia PostgreSQL 17 com Testcontainers, portanto o Docker precisa estar ativo. O frontend usa Node.js 22 e npm; os testes do importador exigem um compilador C17, como GCC. O workflow também executa os testes Python e o fluxo da API.

Na raiz do repositório:

```powershell
mvn -B -f backend/pom.xml verify

Push-Location frontend
npm ci
npm test
npm run build
Pop-Location

python -m pip install -r analytics/requirements.txt
python -m unittest discover -s analytics -v
python -m unittest discover -s importer -v
```

Com os serviços iniciados, `python scripts/testar_api.py` exercita cadastro, isolamento entre contas, limites de área, safras, colheitas, despesas e movimentações concorrentes de estoque. O teste cria registros descartáveis no banco local.

## Tecnologias

Java 21, Spring Boot 3.5.12, PostgreSQL 17, Flyway, Spring Security, JWT, React, TypeScript, Docker Compose, Python e C17.

## Próximos passos documentados

O escopo público ainda não inclui mapa interativo, dados meteorológicos ou hospedagem pública. A composição de produção está preparada em [`compose.producao.yml`](compose.producao.yml), mas não foi publicada nem validada em um domínio.

Mais detalhes: [arquitetura](docs/arquitetura.md), [histórico](docs/historico.md), [regras de negócio](docs/regras-de-negocio.md) e [instalação e produção](docs/producao.md). O exercício original de áreas continua em [`Main.java`](backend/src/main/java/com/agroflow/Main.java) e [`AreaAgricola.java`](backend/src/main/java/com/agroflow/model/AreaAgricola.java).

## Licença

Distribuído sob a [licença MIT](LICENSE).
