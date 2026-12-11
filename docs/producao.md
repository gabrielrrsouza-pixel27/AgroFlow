# Instalação e produção

## Ambiente local

Na raiz, execute `python scripts/configurar.py` e `docker compose up --build -d --wait`. O primeiro comando cria chaves aleatórias no arquivo local `.env`. A aplicação abre em http://localhost:8088 e a API em `/api/v1`. O PostgreSQL grava os dados no volume `dados`. Use `docker compose stop` para pausar e `docker compose start` para retomar. Para configurar manualmente, copie `.env.example` para `.env`, informe uma senha de banco e uma chave JWT com ao menos 32 bytes aleatórios em Base64.

## Publicação em um servidor com Docker

A configuração de produção usa um servidor Linux com volume persistente, domínio próprio e proxy Caddy. O custo depende da máquina e do armazenamento contratados. Para uma demonstração temporária, a Render oferece planos gratuitos com limites de uso e persistência. Consulte as condições antes de escolher um plano. [Planos gratuitos da Render](https://render.com/docs/free)

1. Instale Docker Engine com Compose no servidor, copie o repositório e aponte o registro DNS do domínio para o endereço da máquina. Libere TCP 80 e 443.
2. Execute `python3 scripts/configurar.py`. Acrescente a variável `AGROFLOW_DOMINIO` com o nome DNS ao arquivo `.env` e restrinja o acesso com `chmod 600 .env`.
3. Execute `docker compose -f docker-compose.yml -f compose.producao.yml up --build -d --wait`. O Caddy solicita o certificado HTTPS. O navegador e a API usam a mesma origem. O PostgreSQL fica na rede interna.
4. Acesse `https://SEU_DOMINIO/actuator/health`, cadastre uma conta e confira um fluxo de fazenda, talhão e safra. Execute `docker compose logs --tail 100 backend` para consultar eventos da aplicação. O Flyway aplica as migrations durante a inicialização.
5. Registre o commit e os identificadores das imagens validadas antes de promover uma versão.

## Backup e retorno de versão

Em um shell Linux, faça um backup antes de cada atualização com `docker compose exec -T db pg_dump -U agroflow -Fc agroflow > agroflow.dump`. Mantenha uma cópia fora da máquina e restrinja sua leitura. Valide a restauração em outro banco vazio com `pg_restore --exit-on-error --no-owner -d agroflow_teste agroflow.dump` usando as credenciais desse banco. Preserve também o segredo JWT e a configuração do servidor em armazenamento protegido.

Para voltar a uma versão, publique o commit anterior em outro diretório, conecte-o a uma cópia compatível do banco e valide a saúde e o login antes de direcionar tráfego. Uma migration incompatível requer restaurar o backup em outro volume. Preserve os registros gravados desde o backup e reconcilie-os antes da troca.
