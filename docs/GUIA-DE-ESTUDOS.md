# Guia de estudos do AgroFlow

## Siga uma operação

1. Execute o exemplo de console e varie as áreas conforme o README. O record calcula o saldo e o `if/else` de `Main` escolhe a mensagem.
2. Cadastre uma fazenda de 100 ha na interface. Em `Gestao.tsx`, acompanhe o envio para `POST /api/v1/fazendas`. O formulário envia `areaTotal`. A tabela exibe `area_total`, nome usado pelo PostgreSQL.
3. Leia o DTO `Dados.Fazenda`, o controller e o método `salvar` no serviço. Crie um talhão de 100 ha. Ao tentar adicionar 0,01 ha, observe o erro 422 e confira que o saldo continua zero.
4. Leia a primeira migration em `backend/src/main/resources/db/migration`. Localize a chave composta que impede associar um talhão à fazenda de outro produtor.
5. Siga uma saída de estoque da tela até o bloqueio SQL. Rode o teste integrado. Duas saídas simultâneas disputam o mesmo saldo e somente uma pode concluí-lo.
6. Abra o relatório com uma conta recém-criada. Compare a resposta JSON com os cartões. Um denominador zero gera um indicador indefinido. Cadastre uma colheita e confira como o indicador muda.

## Tecnologias em contexto

O login combina o repositório JPA, BCrypt e um JWT com expiração. A API usa Spring MVC para validar DTOs e SQL parametrizado para as agregações e gravações transacionais. A interface em React e TypeScript usa TanStack Query para sincronizar listas e indicadores após cada operação. O módulo Python consome a mesma API e o validador C trabalha sobre arquivos locais. O Compose reúne os serviços. O workflow de verificação registra as compilações e os testes a cada push ou pull request.

## Perguntas de entrevista

- Por que a soma dos talhões requer um bloqueio além de uma constraint de área positiva?
- Por que somar toda a produção e dividir pela área colhida produz uma média diferente da média simples das produtividades?
- O que acontece com um token válido se a conta for desativada?
- Por que a exclusão de uma fazenda com talhões retorna conflito?
- Como provar que uma saída recusada preserva o saldo e o histórico de estoque?

## Exercícios

Implemente um teste de duas inclusões simultâneas no último hectare livre. Acrescente um filtro de cultura e acompanhe o campo nas três camadas. Antes de alterar uma regra, registre no histórico um caso que diferencie os dois comportamentos.
