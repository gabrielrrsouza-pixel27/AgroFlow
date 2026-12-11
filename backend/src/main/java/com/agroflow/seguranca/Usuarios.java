package com.agroflow.seguranca;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface Usuarios extends JpaRepository<Usuario,Long> {
    Optional<Usuario> findByEmailAndAtivoTrue(String email);
}
