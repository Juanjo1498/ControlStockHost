package com.stockhost.repository;

import com.stockhost.model.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** Busca el usuario por email cargando también su local. */
    @EntityGraph(attributePaths = "local")
    Optional<Usuario> findByEmailIgnoreCase(String email);
}
