package com.intermodular.vulnfollowup.repository;

import com.intermodular.vulnfollowup.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;

// Solo CRUD: el listado de activos no lleva filtros, así que con findAll basta.
public interface AssetRepository extends JpaRepository<Asset, Long> {
}
