import {useState,type FormEvent} from 'react'
import {useQuery,useQueries,useQueryClient} from '@tanstack/react-query'
import {Plus,Pencil,Trash2,Search} from 'lucide-react'
import {api,campos,rotulos,nomes,numeros,relacoes,snake,opcoes,formatar,type Linha} from './data'

export default function Gestao({modulo}:{modulo:string}){
 const cache=useQueryClient()
 const [pagina,page]=useState(0),[busca,search]=useState(''),[registro,edit]=useState<Linha|null>(null),[remover,del]=useState<Linha|null>(null)
 const [erro,err]=useState(''),[aviso,msg]=useState(''),[ocupado,busy]=useState(false)
 const lista=useQuery({queryKey:[modulo,pagina,busca],queryFn:()=>api<Linha[]>(modulo+'?tamanho=15&pagina='+pagina+'&busca='+encodeURIComponent(busca))})
 const vinculos=campos[modulo].filter(k=>relacoes[k])
 const op=useQueries({queries:vinculos.map(k=>({queryKey:['opcoes',relacoes[k]],queryFn:()=>opcoes(relacoes[k])}))})
 const colunas=campos[modulo].concat(modulo==='insumos'?['quantidadeEstoque']:[])
 function abrir(r:Linha){err('');msg('');edit(r)}
 async function enviar(e:FormEvent<HTMLFormElement>){
  e.preventDefault();if(ocupado)return;busy(true);err('')
  const dados:Record<string,unknown>={}
  const form=new FormData(e.currentTarget)
  for(const k of campos[modulo]){
    const v=form.get(k)
    dados[k]=v===''?null:numeros.has(k)||relacoes[k]?Number(v):v
  }
  try{
   let rota=modulo+(registro?.id?'/'+registro.id:'')
   if(modulo==='estoque'){rota+='/'+dados.tipo;delete dados.tipo}
   await api(rota,registro?.id?'PUT':'POST',dados)
   await cache.invalidateQueries();edit(null);msg('Registro salvo.');page(0)
  }catch(e){err((e as Error).message)}finally{busy(false)}
 }
 async function excluir(){
  busy(true);err('')
  try{await api(modulo+'/'+remover?.id,'DELETE');del(null);page(0);await cache.invalidateQueries();msg('Registro excluído.')}
  catch(e){err((e as Error).message)}finally{busy(false)}
 }
 const operador=sessionStorage.getItem('perfil')==='OPERADOR'
 const escrever=!operador || modulo==='estoque'
 return <><header><div><small>GESTÃO AGRÍCOLA</small><h1>{nomes[modulo]}</h1></div>{escrever&&<button onClick={()=>abrir({})}><Plus size={16}/> {modulo==='estoque'?'Movimentar estoque':'Novo registro'}</button>}</header>
 <section><label className="pesquisa"><Search size={16}/><input aria-label="Buscar registros" placeholder="Buscar registros" value={busca} onChange={e=>{search(e.target.value);page(0)}}/></label>
 {lista.isPending?<p>Carregando registros…</p>:lista.error?<p role="alert">{lista.error.message}</p>:!lista.data?.length?<p>Nenhum registro encontrado.</p>:<div className="rolagem"><table><thead><tr>{colunas.map(k=><th key={k}>{rotulos[k]}</th>)}{escrever&&modulo!=='estoque'&&<th>Ações</th>}</tr></thead><tbody>{lista.data.map(r=><tr key={r.id}>{colunas.map(k=>{const item=op[vinculos.indexOf(k)]?.data?.find(v=>v.id===r[snake(k)]);return <td key={k}>{formatar(item?.nome??item?.cultura??r[snake(k)])}</td>})}{escrever&&modulo!=='estoque'&&<td><button className="icone" aria-label="Editar" onClick={()=>abrir(r)}><Pencil size={15}/></button><button className="icone" aria-label="Excluir" onClick={()=>{err('');del(r)}}><Trash2 size={15}/></button></td>}</tr>)}</tbody></table></div>}
 <footer><button className="leve" disabled={!pagina} onClick={()=>page(pagina-1)}>Anterior</button> Página {pagina+1} <button className="leve" disabled={lista.data?.length!==15} onClick={()=>page(pagina+1)}>Próxima</button></footer></section>{aviso&&<p role="status">{aviso}</p>}
 {registro&&<div className="overlay"><form role="dialog" aria-modal="true" aria-label="Registro" onSubmit={enviar}><h2>{registro.id?'Editar registro':'Novo registro'}</h2>{campos[modulo].map(k=>{
 const comum={name:k,defaultValue:String(registro[snake(k)]??''),required:!(k==='observacao'||k==='dataColheita'&&modulo==='safras')}
 const escolhas=k==='tipo'?['entrada','saida']:k==='status'?(modulo==='safras'?['ATIVA','ENCERRADA']:['ATIVO','INATIVO']):null
 return <label key={k}>{rotulos[k]}{relacoes[k]?<select {...comum}><option value="">Selecione</option>{op[vinculos.indexOf(k)].data?.map(i=><option key={i.id} value={String(i.id)}>#{i.id} · {i.nome??i.cultura}</option>)}</select>:escolhas?<select {...comum}>{escolhas.map(v=><option key={v}>{v}</option>)}</select>:<input {...comum} type={numeros.has(k)?'number':k.startsWith('data')||k==='previsaoColheita'?'date':'text'} step="0.0001" maxLength={k==='estado'?2:150}/>}</label>})}
 {op.some(q=>q.isError)&&<p role="alert">Falha ao carregar os vínculos.</p>}{erro&&<p role="alert">{erro}</p>}<footer><button type="button" className="leve" onClick={()=>edit(null)}>Cancelar</button><button disabled={ocupado}>Salvar</button></footer></form></div>}
 {remover&&<div className="overlay"><section role="dialog" aria-label="Confirmar exclusão"><h2>Excluir o registro #{remover.id}?</h2>{erro&&<p role="alert">{erro}</p>}<footer><button className="leve" onClick={()=>del(null)}>Cancelar</button><button disabled={ocupado} onClick={excluir}>Excluir</button></footer></section></div>}</>
}
