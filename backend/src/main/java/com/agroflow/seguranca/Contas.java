package com.agroflow.seguranca;
import java.time.*;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/api/v1")
public class Contas {
    private final Usuarios usuarios;
    private final JwtEncoder encoder;
    private final BCryptPasswordEncoder senhas;
    public Contas(Usuarios usuarios,JwtEncoder encoder,BCryptPasswordEncoder senhas) {
        this.usuarios=usuarios; this.encoder=encoder; this.senhas=senhas;
    }
    public record Cadastro(@NotBlank @Size(max=150) String nome,@NotBlank @Email @Size(max=254) String email,@NotNull @Size(min=10,max=72) String senha) {}
    public record Login(@NotBlank @Email String email,@NotBlank @Size(max=72) String senha) {}
    public record Sessao(String token,String nome,String perfil) {}
    public record Perfil(String nome,String email,String perfil) {}
    private Sessao sessao(Usuario u) {
        Instant agora=Instant.now();
        var claims=JwtClaimsSet.builder().issuer("agroflow").subject(u.id.toString()).issuedAt(agora)
            .expiresAt(agora.plusSeconds(3600)).claim("perfil",u.perfil).claim("titular",u.titular()).build();
        var header=JwsHeader.with(MacAlgorithm.HS256).build();
        return new Sessao(encoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue(),u.nome,u.perfil);
    }
    @PostMapping("/auth/register") @ResponseStatus(HttpStatus.CREATED)
    public Sessao cadastrar(@Valid @RequestBody Cadastro dados) {
        if(dados.senha().getBytes(StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Senha excede 72 bytes.");
        return sessao(usuarios.saveAndFlush(new Usuario(dados.nome().strip(),dados.email().strip().toLowerCase(Locale.ROOT),senhas.encode(dados.senha()))));
    }
    @PostMapping("/auth/login")
    public Sessao entrar(@Valid @RequestBody Login dados) {
        var erro=new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Credenciais inválidas.");
        var u=usuarios.findByEmailAndAtivoTrue(dados.email().strip().toLowerCase(Locale.ROOT)).orElseThrow(()->erro);
        if(dados.senha().getBytes(StandardCharsets.UTF_8).length>72 || !senhas.matches(dados.senha(),u.senhaHash)) throw erro;
        return sessao(u);
    }
    @GetMapping("/perfil")
    public Perfil perfil(Authentication auth) {
        var u=usuarios.findById(Long.parseLong(auth.getName())).orElseThrow();
        return new Perfil(u.nome,u.email,u.perfil);
    }
    @PostMapping("/operadores") @ResponseStatus(HttpStatus.CREATED)
    public Perfil criarOperador(@Valid @RequestBody Cadastro dados,Authentication auth) {
        if(dados.senha().getBytes(StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Senha excede 72 bytes.");
        var u=new Usuario(dados.nome().strip(),dados.email().strip().toLowerCase(Locale.ROOT),senhas.encode(dados.senha()));
        u.perfil="OPERADOR";
        u.produtorId=Long.parseLong(auth.getName());
        usuarios.saveAndFlush(u);
        return new Perfil(u.nome,u.email,u.perfil);
    }
}
