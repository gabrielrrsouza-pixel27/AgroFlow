package com.agroflow;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.*;
import com.agroflow.gestao.GestaoService;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@Testcontainers
class PersistenciaTest {
    @Container static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");
    @DynamicPropertySource static void configurar(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url",postgres::getJdbcUrl);
        r.add("spring.datasource.username",postgres::getUsername);
        r.add("spring.datasource.password",postgres::getPassword);
        r.add("agroflow.jwt-secret",()->java.util.Base64.getEncoder().encodeToString(new java.security.SecureRandom().generateSeed(32)));
    }
    @Autowired JdbcTemplate jdbc;
    @Autowired GestaoService service;
    @Test void persisteFazendaESomenteTitularPodeLer() {
        long dono=jdbc.queryForObject("insert into usuario(nome,email,senha_hash) values ('Teste','teste@example.invalid','inativo') returning id",Long.class);
        var registro=service.salvar("fazendas",dono,null,Map.of("nome","Aurora","cidade","Castro","estado","PR","areaTotal",new BigDecimal("500.0123")));
        long id=((Number)registro.get("id")).longValue();
        assertEquals(new BigDecimal("500.0123"),service.obter("fazendas",dono,id).get("area_total"));
        assertEquals(404,assertThrows(ResponseStatusException.class,()->service.obter("fazendas",dono+1,id)).getStatusCode().value());
    }
}
