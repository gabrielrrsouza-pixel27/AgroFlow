package com.agroflow.seguranca;

import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.authentication.*;

@Configuration
public class Seguranca {
    @Bean SecretKey chave(@Value("${agroflow.jwt-secret}") String segredo) {
        byte[] bytes=Base64.getDecoder().decode(segredo);
        if(bytes.length<32) throw new IllegalArgumentException("JWT_SECRET requer pelo menos 32 bytes em Base64.");
        return new SecretKeySpec(bytes,"HmacSHA256");
    }
    @Bean JwtEncoder encoder(SecretKey chave) { return new NimbusJwtEncoder(new ImmutableSecret<>(chave)); }
    @Bean JwtDecoder decoder(SecretKey chave, Usuarios usuarios) {
        var decoder=NimbusJwtDecoder.withSecretKey(chave).macAlgorithm(MacAlgorithm.HS256).build();
        var invalido = new org.springframework.security.oauth2.core.OAuth2Error("invalid_token");
        decoder.setJwtValidator(new org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator<>(
            JwtValidators.createDefaultWithIssuer("agroflow"), token -> {
                try {
                    if(token.getExpiresAt()!=null && usuarios.findById(Long.parseLong(token.getSubject()))
                            .filter(u->u.ativo && u.titular().equals(token.getClaimAsString("titular")) && u.perfil.equals(token.getClaimAsString("perfil"))).isPresent())
                        return org.springframework.security.oauth2.core.OAuth2TokenValidatorResult.success();
                } catch(NumberFormatException ignored) {}
                return org.springframework.security.oauth2.core.OAuth2TokenValidatorResult.failure(invalido);
            }));
        return decoder;
    }
    @Bean BCryptPasswordEncoder senhas() { return new BCryptPasswordEncoder(12); }
    @Bean SecurityFilterChain filtro(HttpSecurity http) throws Exception {
        var roles=new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("perfil");
        roles.setAuthorityPrefix("ROLE_");
        var jwt=new JwtAuthenticationConverter();
        jwt.setJwtGrantedAuthoritiesConverter(roles);
        return http.csrf(c->c.disable()).sessionManagement(c->c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(c->c.requestMatchers(HttpMethod.POST,"/api/v1/auth/login","/api/v1/auth/register").permitAll()
            .requestMatchers("/actuator/health","/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**","/error").permitAll()
            .requestMatchers(HttpMethod.GET,"/api/v1/**").authenticated()
            .requestMatchers(HttpMethod.POST,"/api/v1/estoque/**").hasAnyRole("PRODUTOR","ADMIN","OPERADOR")
            .requestMatchers("/api/v1/**").hasAnyRole("PRODUTOR","ADMIN").anyRequest().denyAll())
            .oauth2ResourceServer(c->c.jwt(j->j.jwtAuthenticationConverter(jwt))).build();
    }
}
