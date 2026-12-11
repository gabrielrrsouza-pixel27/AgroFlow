import {test} from 'node:test'
import assert from 'node:assert/strict'
import {snake,formatar,indicadoresDashboard} from '../src/data.ts'
test('associa o formulário às colunas da API',()=>assert.equal(snake('quantidadeProduzida'),'quantidade_produzida'))
test('distingue zero e ausência de produção',()=>{assert.equal(formatar(null),'—');assert.equal(formatar(0),'0')})
test('mantém visíveis os indicadores do dashboard da API',()=>assert.deepEqual(indicadoresDashboard,['propriedades','area_total','area_utilizada','area_disponivel','safras_ativas','custo_total','producao_kg','area_colhida','produtividade','custo_hectare','custo_kg','estoque_baixo']))
