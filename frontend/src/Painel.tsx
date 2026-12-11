import {useState} from 'react'
import {useQuery} from '@tanstack/react-query'
import {AreaChart,Area,ResponsiveContainer,Tooltip,XAxis,YAxis,CartesianGrid,BarChart,Bar} from 'recharts'
import {MapPin,Layers,Leaf,Wallet} from 'lucide-react'
import {api,opcoes,formatar,rotulos,indicadoresDashboard,type Linha} from './data'
interface Resumo {totais:Linha;fazendas:Linha[];despesas:Linha[];culturas:Linha[]}
export default function Painel({relatorio=false}:{relatorio?:boolean}){
 const [fazenda,filtrar]=useState('0'),[inicio,de]=useState(''),[fim,ate]=useState('')
 const propriedades=useQuery({queryKey:['opcoes','fazendas'],queryFn:()=>opcoes('fazendas')})
 const q=new URLSearchParams({fazenda});if(inicio)q.set('inicio',inicio);if(fim)q.set('fim',fim)
 const r=useQuery({queryKey:['painel',q.toString()],queryFn:()=>api<Resumo>('dashboard?'+q)})
 const dados=r.data
 return <><header><div><small>GESTÃO AGRÍCOLA</small><h1>{relatorio?'Relatórios de produção':'Visão geral'}</h1></div></header>
 <div className="filtros"><label>Propriedade<select value={fazenda} onChange={e=>filtrar(e.target.value)}><option value="0">Todas as fazendas</option>{propriedades.data?.map(f=><option key={f.id} value={String(f.id)}>{f.nome}</option>)}</select></label><label>De<input type="date" value={inicio} onChange={e=>de(e.target.value)}/></label><label>Até<input type="date" value={fim} onChange={e=>ate(e.target.value)}/></label></div>
 {r.error?<p role="alert">{r.error.message}</p>:!dados?<p>Carregando indicadores…</p>:<>
 {!relatorio&&<div className="hero"><div><MapPin size={20}/><h2>{fazenda==='0'?'Panorama das propriedades':dados.fazendas[0]?.nome}</h2><p>{formatar(dados.totais.area_utilizada)} ha utilizados de {formatar(dados.totais.area_total)} ha cadastrados</p></div></div>}
 <div className="cards">{(relatorio?Object.keys(dados.totais):indicadoresDashboard).map((k,i)=>{const Icon=[MapPin,Layers,Leaf,Wallet][i%4];return <section key={k}><Icon size={18}/><small>{rotulos[k]??k}</small><strong>{formatar(dados.totais[k])}</strong></section>})}</div>
 <div className="graficos"><section><h2>Histórico de despesas</h2>{dados.despesas.length?<ResponsiveContainer width="100%" height={230}><AreaChart data={dados.despesas}><CartesianGrid vertical={false} strokeDasharray="3 4"/><XAxis dataKey="mes"/><YAxis width={65}/><Tooltip/><Area dataKey="valor" name="Despesas (R$)" stroke="#16714b" fill="#b3dfbc"/></AreaChart></ResponsiveContainer>:<p>Cadastre uma despesa para acompanhar os custos por mês.</p>}</section><section><h2>Safras por cultura</h2>{dados.culturas.length?<ResponsiveContainer width="100%" height={230}><BarChart data={dados.culturas}><XAxis dataKey="cultura"/><YAxis allowDecimals={false}/><Tooltip/><Bar dataKey="safras" fill="#368461"/></BarChart></ResponsiveContainer>:<p>As culturas aparecerão após o cadastro das safras.</p>}</section></div>
 <section><h2>Produção por fazenda</h2>{dados.fazendas.length?<div className="rolagem"><table><thead><tr><th>Fazenda</th><th>Área (ha)</th><th>Produção (kg)</th><th>Produtividade (kg/ha)</th><th>Despesas (R$)</th></tr></thead><tbody>{dados.fazendas.map(f=><tr key={f.id}>{['nome','area_total','producao_kg','produtividade','custo'].map(k=><td key={k}>{formatar(f[k])}</td>)}</tr>)}</tbody></table></div>:<p>Cadastre sua primeira fazenda para começar.</p>}</section></>}</>
}
