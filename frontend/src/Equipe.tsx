import {useState,type FormEvent} from 'react'
import {api} from './data'
export default function Equipe(){
 const [aviso,set]=useState(''),[ocupado,busy]=useState(false)
 async function enviar(e:FormEvent<HTMLFormElement>){
   e.preventDefault();const form=e.currentTarget;busy(true)
   try{await api('operadores','POST',Object.fromEntries(new FormData(form)));form.reset();set('Operador cadastrado.')}
   catch(e){set((e as Error).message)}finally{busy(false)}
 }
 if(sessionStorage.getItem('perfil')==='OPERADOR')return null
 return <form onSubmit={enviar}><h2>Cadastrar operador</h2><p>O operador poderá consultar suas fazendas e registrar entradas e saídas de estoque.</p><label>Nome<input name="nome" required maxLength={150}/></label><label>E-mail<input type="email" name="email" required/></label><label>Senha inicial<input type="password" name="senha" autoComplete="new-password" minLength={10} maxLength={72} required/></label><button disabled={ocupado}>Cadastrar operador</button><p role="status">{aviso}</p></form>
}
