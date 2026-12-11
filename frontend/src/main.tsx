import {useState,type FormEvent} from 'react'
import {createRoot} from 'react-dom/client'
import {BrowserRouter,Routes,Route,Link,NavLink,Navigate,useNavigate,useParams} from 'react-router-dom'
import {QueryClient,QueryClientProvider,useQuery} from '@tanstack/react-query'
import {Sprout,LayoutDashboard,MapPin,Layers,Leaf,Package,ArrowLeftRight,Wallet,Wheat,ChartColumn,User,Settings,LogOut,Menu} from 'lucide-react'
import Gestao from './Gestao'
import Painel from './Painel'
import Equipe from './Equipe'
import {api,campos,nomes} from './data'
import '@fontsource/inter/latin-400.css'
import '@fontsource/inter/latin-600.css'
import './style.css'
const cache=new QueryClient({defaultOptions:{queries:{retry:1}}})
const logo=<span className="logo"><Sprout/> AgroFlow</span>
function Inicio(){return <main className="entrada"><div>{logo}<small>GESTÃO AGRÍCOLA</small><h1>Sua fazenda,<br/>do plantio à colheita.</h1><p>Acompanhe as áreas, a produção e os custos de cada safra em um só lugar.</p><Link className="botao" to="/cadastro">Cadastrar propriedade</Link> <Link to="/login">Entrar na conta</Link></div></main>}
function Conta({cadastro=false}:{cadastro?:boolean}){
 const nav=useNavigate(),[erro,err]=useState(''),[ocupado,busy]=useState(false)
 async function enviar(e:FormEvent<HTMLFormElement>){e.preventDefault();busy(true);err('')
 try{const sessao=await api<{token:string;perfil:string}>('auth/'+(cadastro?'register':'login'),'POST',Object.fromEntries(new FormData(e.currentTarget)))
 sessionStorage.setItem('token',sessao.token);sessionStorage.setItem('perfil',sessao.perfil);cache.clear();nav('/app/dashboard')}
 catch(e){err((e as Error).message)}finally{busy(false)}}
 return <main className="conta"><form onSubmit={enviar}><Link to="/">{logo}</Link><h1>{cadastro?'Crie sua conta':'Entre na sua conta'}</h1>{cadastro&&<label>Nome<input name="nome" autoComplete="name" required maxLength={150}/></label>}<label>E-mail<input name="email" type="email" required autoComplete="email"/></label><label>Senha<input name="senha" type="password" required minLength={cadastro?10:1} maxLength={72} autoComplete={cadastro?'new-password':'current-password'}/></label>{cadastro&&<small>Use pelo menos 10 caracteres.</small>}{erro&&<p role="alert">{erro}</p>}<button disabled={ocupado}>{cadastro?'Criar conta':'Entrar'}</button><Link to={cadastro?'/login':'/cadastro'}>{cadastro?'Já tenho conta':'Criar uma conta'}</Link></form></main>
}
function Perfil(){const p=useQuery({queryKey:['perfil'],queryFn:()=>api<{nome:string;email:string;perfil:string}>('perfil')});return <><h1>Perfil</h1><section>{p.data?<><h2>{p.data.nome}</h2><p>{p.data.email}</p><small>{p.data.perfil}</small></>:<p>{p.error?.message??'Carregando perfil…'}</p>}</section><Equipe/></>}
function Config(){const [tema,set]=useState(localStorage.getItem('tema')??'claro');return <><h1>Configurações</h1><section><label>Aparência<select value={tema} onChange={e=>{const t=e.target.value;set(t);document.documentElement.dataset.tema=t;localStorage.setItem('tema',t)}}><option value="claro">Modo claro</option><option value="escuro">Modo escuro</option></select></label></section></>}
function Ausente(){return <main><h1>Página não encontrada</h1><Link to="/">Voltar ao início</Link></main>}
function App(){
 const {modulo='dashboard'}=useParams(),[aberto,menu]=useState(false),nav=useNavigate()
 if(!sessionStorage.getItem('token'))return <Navigate to="/login" replace/>
 if(!nomes[modulo])return <Ausente/>
 const icons=[LayoutDashboard,MapPin,Layers,Leaf,Package,ArrowLeftRight,Wallet,Wheat,ChartColumn,User,Settings]
 return <div className="shell"><aside className={aberto?'visivel':''}>{logo}<nav>{Object.entries(nomes).map(([k,n],i)=>{const Icon=icons[i];return <NavLink key={k} to={'/app/'+k} onClick={()=>menu(false)}><Icon size={18}/>{n}</NavLink>})}</nav><button className="sair" onClick={()=>{sessionStorage.removeItem('token');sessionStorage.removeItem('perfil');cache.clear();nav('/login')}}><LogOut size={16}/>Sair</button></aside><div className="area"><div className="barra"><button aria-label="Alternar navegação" onClick={()=>menu(!aberto)}><Menu size={18}/></button> AgroFlow <span>/</span> {nomes[modulo]}<Link to="/app/perfil" aria-label="Meu perfil"><User size={18}/></Link></div><main>{campos[modulo]?<Gestao key={modulo} modulo={modulo}/>:modulo==='perfil'?<Perfil/>:modulo==='configuracoes'?<Config/>:<Painel relatorio={modulo==='relatorios'}/>}</main></div></div>
}
document.documentElement.dataset.tema=localStorage.getItem('tema')??'claro'
createRoot(document.getElementById('root')!).render(<QueryClientProvider client={cache}><BrowserRouter><Routes><Route path="/" element={<Inicio/>}/><Route path="/login" element={<Conta key="login"/>}/><Route path="/cadastro" element={<Conta key="cadastro" cadastro/>}/><Route path="/app/:modulo" element={<App/>}/><Route path="*" element={<Ausente/>}/></Routes></BrowserRouter></QueryClientProvider>)
