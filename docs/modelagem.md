# Modelagem de dados

O esquema PostgreSQL é criado e versionado pelas migrations Flyway `V1__gestao_agricola.sql` e `V2__equipe.sql`. O banco usa identidade para chaves primárias, `numeric(18,4)` para áreas, quantidades e valores, constraints para limites locais e chaves estrangeiras para preservar integridade.

## Relacionamentos

```mermaid
erDiagram
    USUARIO ||--o{ FAZENDA : administra
    USUARIO ||--o{ USUARIO : vincula_operador
    USUARIO ||--o{ ESTOQUE : registra
    FAZENDA ||--o{ TALHAO : possui
    FAZENDA ||--o{ INSUMO : armazena
    TALHAO ||--o{ SAFRA : recebe
    SAFRA ||--o{ DESPESA : acumula
    SAFRA ||--o{ COLHEITA : produz
    INSUMO ||--o{ ESTOQUE : movimenta
```

As tabelas de domínio carregam `dono`, que identifica o produtor responsável. Os relacionamentos entre fazenda, talhão, safra, despesa, colheita e insumo usam chaves compostas com `dono`; assim, mesmo uma requisição manipulada não pode criar vínculo entre dados de produtores diferentes. `usuario.produtor_id` liga um operador ao produtor responsável. `estoque.responsavel_id` identifica a conta que registrou a movimentação.

## Tabelas

| Tabela | Campos principais | Restrições e observações |
| --- | --- | --- |
| `usuario` | `nome`, `email`, `senha_hash`, `perfil`, `ativo`, `produtor_id` | E-mail único; perfis `ADMIN`, `PRODUTOR` e `OPERADOR`; hash BCrypt; regra de vínculo dos operadores. |
| `fazendas` | `dono`, `nome`, `cidade`, `estado`, `area_total` | Área maior que zero; `criado_em` e `atualizado_em`; par único `(dono,id)` para FKs compostas. |
| `talhoes` | `dono`, `nome`, `area_hectares`, `tipo_solo`, `fazenda_id`, `status` | Área maior que zero; fazenda do mesmo titular; índice do vínculo. |
| `safras` | `dono`, `cultura`, `temporada`, datas, `status`, `talhao_id` | Talhão do mesmo titular; índice do vínculo. Regras cronológicas são validadas no serviço. |
| `insumos` | `dono`, `nome`, `categoria`, `unidade_medida`, `quantidade_estoque`, `estoque_minimo`, `custo_unitario`, `fazenda_id` | Estoque e estoque mínimo não negativos; fazenda do mesmo titular; índice do vínculo. |
| `despesas` | `dono`, `descricao`, `categoria`, `valor`, `data`, `safra_id` | Valor maior que zero; safra do mesmo titular; índice do vínculo. |
| `colheitas` | `dono`, `safra_id`, `quantidade_produzida`, `area_colhida`, `data_colheita`, `unidade_medida` | Quantidade e área positivas; unidade inicial `kg`; safra do mesmo titular; índice do vínculo. |
| `estoque` | `dono`, `insumo_id`, `tipo`, `quantidade`, `data`, `observacao`, `responsavel_id` | Tipo `entrada` ou `saida`; quantidade positiva; insumo e responsável vinculados; índice por insumo. Histórico append-only pela API. |

## Integridade e limites

Constraints SQL protegem unicidade de e-mail, valores positivos/não negativos e integridade referencial. Os vínculos entre tabelas também são verificados no serviço, que fornece mensagens de domínio e valida limites que dependem de agregações, como soma de talhões por fazenda e área acumulada de colheitas.

As mutações são transacionais. Para impedir que duas requisições concorrentes ultrapassem simultaneamente um limite calculado, o serviço bloqueia a linha do usuário titular antes de ler e alterar os valores relacionados. A operação de estoque atualiza o saldo e inclui a movimentação na mesma transação.

## Fora do esquema atual

Ainda não existem tabelas para custos detalhados por categoria de insumo, previsão meteorológica, mapas geográficos, auditoria completa de alterações ou conversões entre unidades. `AreaAgricola` continua como record do exercício inicial; não é uma tabela persistida. O controle das áreas da fazenda usa `fazendas.area_total` e `talhoes.area_hectares`.
