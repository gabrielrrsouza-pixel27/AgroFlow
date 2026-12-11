export const indicadoresDashboard = ['propriedades','area_total','area_utilizada','area_disponivel','safras_ativas','custo_total','producao_kg','area_colhida','produtividade','custo_hectare','custo_kg','estoque_baixo'] as const

export const campos:Record<string,string[]> = {
  "fazendas": [
    "nome",
    "cidade",
    "estado",
    "areaTotal"
  ],
  "talhoes": [
    "nome",
    "areaHectares",
    "tipoSolo",
    "fazendaId",
    "status"
  ],
  "safras": [
    "cultura",
    "temporada",
    "dataPlantio",
    "previsaoColheita",
    "dataColheita",
    "status",
    "talhaoId"
  ],
  "insumos": [
    "nome",
    "categoria",
    "unidadeMedida",
    "estoqueMinimo",
    "custoUnitario",
    "fazendaId"
  ],
  "despesas": [
    "descricao",
    "categoria",
    "valor",
    "data",
    "safraId"
  ],
  "colheitas": [
    "safraId",
    "quantidadeProduzida",
    "areaColhida",
    "dataColheita"
  ],
  "estoque": [
    "insumoId",
    "tipo",
    "quantidade",
    "observacao"
  ]
}
export const nomes:Record<string,string>={dashboard:'Visão geral',fazendas:'Fazendas',talhoes:'Talhões',safras:'Safras',insumos:'Insumos',estoque:'Estoque',despesas:'Despesas',colheitas:'Colheitas',relatorios:'Relatórios',perfil:'Perfil',configuracoes:'Configurações'}
export const rotulos:Record<string,string>={id:'Código',nome:'Nome',cidade:'Município',estado:'UF',areaTotal:'Área total (ha)',areaHectares:'Área (ha)',tipoSolo:'Tipo de solo',fazendaId:'Fazenda',status:'Situação',cultura:'Cultura',temporada:'Temporada',dataPlantio:'Plantio',previsaoColheita:'Colheita prevista',dataColheita:'Data de colheita',talhaoId:'Talhão',categoria:'Categoria',unidadeMedida:'Unidade',estoqueMinimo:'Estoque mínimo',custoUnitario:'Custo unitário (R$)',descricao:'Descrição',valor:'Valor (R$)',data:'Data',safraId:'Safra',quantidadeProduzida:'Produção (kg)',areaColhida:'Área colhida (ha)',insumoId:'Insumo',tipo:'Operação',quantidade:'Quantidade',observacao:'Observação',quantidadeEstoque:'Saldo',propriedades:'Fazendas',area_total:'Área total (ha)',area_utilizada:'Área utilizada (ha)',area_disponivel:'Área disponível (ha)',safras_ativas:'Safras ativas',custo_total:'Despesas (R$)',producao_kg:'Produção (kg)',area_colhida:'Área colhida (ha)',estoque_baixo:'Insumos abaixo do mínimo',custo_hectare:'Custo por hectare (R$/ha)',produtividade:'Produtividade (kg/ha)',custo_kg:'Custo por kg (R$)'}
export const relacoes:Record<string,string>={fazendaId:'fazendas',safraId:'safras',insumoId:'insumos',talhaoId:'talhoes'}
export const numeros=new Set(['areaTotal','areaHectares','estoqueMinimo','custoUnitario','valor','quantidadeProduzida','areaColhida','quantidade'])
export const snake=(v:string)=>v.replace(/[A-Z]/g,c=>'_'+c.toLowerCase())
export type Linha=Record<string,string|number|null>
export async function api<T>(rota:string,metodo='GET',dados?:unknown):Promise<T>{
  const token=sessionStorage.getItem('token')
  const r=await fetch('/api/v1/'+rota,{method:metodo,headers:{'Content-Type':'application/json',...(token?{Authorization:'Bearer '+token}:{})},body:dados===undefined?undefined:JSON.stringify(dados)})
  if(!r.ok){
    if(r.status===401 && token){sessionStorage.removeItem('token'); location.assign('/login')}
    const erro=await r.json().catch(()=>({}))
    throw new Error(erro.detail || (r.status===403?'Seu perfil não permite esta operação.':'Não foi possível concluir a solicitação.'))
  }
  return r.status===204?undefined as T:await r.json()
}
export async function opcoes(modulo:string){
  const resultado:Linha[]=[]
  for(let pagina=0;;pagina++){
    const itens=await api<Linha[]>(modulo+'?tamanho=200&pagina='+pagina)
    resultado.push(...itens)
    if(itens.length<200)return resultado
  }
}
export const formatar=(v:unknown)=>v==null?'—':typeof v==='number'?v.toLocaleString('pt-BR',{maximumFractionDigits:4}):String(v)
