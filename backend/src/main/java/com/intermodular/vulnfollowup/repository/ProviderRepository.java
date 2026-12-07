package com.intermodular.vulnfollowup.repository;

import com.intermodular.vulnfollowup.entity.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

// Solo CRUD. Si se borra un proveedor, la BD deja a sus activos sin proveedor (ON DELETE SET NULL).
public interface ProviderRepository extends JpaRepository<Provider, Long> {
}
