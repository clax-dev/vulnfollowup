package com.intermodular.vulnfollowup.repository;

import com.intermodular.vulnfollowup.entity.Role;
import com.intermodular.vulnfollowup.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    // Para dar el rol VIEWER a los usuarios nuevos.
    // Se busca por nombre y no por id, porque el id cambia según el orden en que se insertaron los roles.
    Optional<Role> findByName(RoleName name);
}
