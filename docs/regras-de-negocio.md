# Regras de negócio

Este documento descreve o comportamento implementado no MVP e diferencia regras cobertas por código de capacidades ainda não disponíveis. A API usa `/api/v1`; erros de validação retornam mensagens em português.

## Fazendas e áreas

- A área total da fazenda deve ser maior que zero.
- A área de cada talhão deve ser positiva.
- A soma dos talhões de uma fazenda não pode ultrapassar sua área total.
- Um talhão precisa referenciar uma fazenda do mesmo produtor.
- A API bloqueia alterações críticas enquanto verifica os limites, e o banco reforça os vínculos por chaves estrangeiras compostas.
- A área disponível é `área total - soma das áreas dos talhões`. O saldo zero é permitido.

## Safras, despesas e colheitas

- Uma safra pertence a um talhão do mesmo produtor e possui cultura, temporada, plantio, previsão e estado.
- A previsão e a data efetiva de colheita não podem anteceder o plantio.
- Safras aceitam `ATIVA` ou `ENCERRADA`. Para encerrar, é necessária uma data de colheita que não anteceda o plantio nem uma colheita já registrada.
- Não é permitido editar uma safra já encerrada nem registrar novas despesas ou colheitas nela.
- Despesas exigem valor positivo e safra ativa.
- Colheitas exigem quantidade e área positivas, safra ativa, data a partir do plantio e área acumulada dentro do limite do talhão.
- A quantidade produzida é armazenada em quilogramas no MVP. Conversão entre unidades ainda não está implementada.

## Insumos e estoque

- Um insumo pertence a uma fazenda do mesmo produtor; estoque mínimo e custo unitário não podem ser negativos.
- Entrada e saída exigem quantidade positiva e geram uma linha imutável no histórico de estoque.
- Uma saída superior ao saldo disponível é recusada.
- Alteração do saldo e inserção do histórico ocorrem na mesma transação. As mutações do mesmo produtor são serializadas para impedir que solicitações concorrentes consumam o mesmo saldo.
- O saldo nunca fica negativo e o histórico de movimentações não pode ser removido pela API.

## Acesso e dados

- Cadastro público cria contas `PRODUTOR`; as senhas são armazenadas com BCrypt.
- O acesso às rotas privadas exige token JWT válido, assinado e não expirado.
- O identificador do titular é obtido da conta validada, nunca do corpo enviado pelo cliente. Consultas e vínculos são limitados ao titular autenticado.
- Um produtor pode criar contas `OPERADOR` vinculadas a ele. Operadores podem consultar dados e movimentar estoque, mas não alterar os cadastros gerais.
- O perfil `ADMIN` existe, porém não há fluxo para criar o primeiro administrador nem permissão global entre produtores.
- Restrições de chave estrangeira impedem apagar registros que ainda possuem dependências; a API converte violações de integridade em HTTP 409.

## Indicadores

| Indicador | Cálculo |
| --- | --- |
| Área disponível | Área total das fazendas selecionadas menos área dos talhões cadastrados. |
| Custo por hectare | Despesas no período divididas pela área dos talhões selecionados. |
| Produtividade | Produção colhida no período dividida pela área colhida no período. |
| Custo por kg | Despesas no período divididas pela produção em kg no período. |

As consultas usam `NULLIF` nos denominadores. Quando não há área ou produção, o valor do indicador é indefinido (`null`), em vez de uma divisão por zero.

## Verificações existentes

- `AreaAgricolaTest`: seis casos do `if/else` original, incluindo ocupação exata e excesso.
- `PersistenciaTest`: teste PostgreSQL via Testcontainers para persistência e isolamento por titular; requer acesso ao Docker do processo de testes.
- `scripts/testar_api.py`: fluxo integrado de cadastro, isolamento entre contas, áreas, datas, colheita, despesas, estoque concorrente e indicadores.
- `frontend/tests/dados.mjs`: conversão de nomes para o formato da API e apresentação de zero versus ausência de valor.
- `analytics/test_relatorio.py` e `importer/test_importer.py`: exportação de CSV/gráfico e separação de registros válidos e inválidos.

A API ainda não implementa movimentações de edição ou exclusão do histórico de estoque, conversão de unidades, provisionamento de administradores ou autorização administrativa entre produtores.
