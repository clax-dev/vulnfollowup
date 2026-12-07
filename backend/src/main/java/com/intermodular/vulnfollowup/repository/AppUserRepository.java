package com.intermodular.vulnfollowup.repository;

import com.intermodular.vulnfollowup.entity.AppUser;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    // Para el login. Trae el usuario y su rol de una vez, porque el rol hace falta para el token.
    @EntityGraph(attributePaths = "role")
    Optional<AppUser> findByUsername(String username);

    // Para crear usuarios. Solo comprueba si el nombre ya está cogido, no carga el usuario.
    boolean existsByUsername(String username);
}
