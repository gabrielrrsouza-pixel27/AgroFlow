package com.agroflow.seguranca;
import jakarta.persistence.*;
@Entity
public class Usuario {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    String nome;
    String email;
    String senhaHash;
    String perfil;
    boolean ativo;
    Long produtorId;
    String titular() { return String.valueOf(produtorId==null ? id : produtorId); }
    protected Usuario() {}
    Usuario(String nome,String email,String hash) {
        this.nome=nome; this.email=email; senhaHash=hash; perfil="PRODUTOR"; ativo=true;
    }
}
