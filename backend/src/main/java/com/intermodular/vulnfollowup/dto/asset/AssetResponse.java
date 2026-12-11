package com.intermodular.vulnfollowup.dto.asset;

import com.intermodular.vulnfollowup.entity.Asset;
import com.intermodular.vulnfollowup.entity.AssetStatus;

public record AssetResponse(
        Long id,
        String name,
        String type,
        String environment,
        AssetStatus status,
        Long responsibleId,
        Long providerId) {    // null si el activo es propio

    // Pasa un activo de la BD a la respuesta que ve el cliente.
    // Del responsable y del proveedor solo cogemos el id, así Hibernate no tiene que cargarlos enteros.
    public static AssetResponse from(Asset asset) {
        Long providerId = asset.getProvider() != null ? asset.getProvider().getId() : null;

        return new AssetResponse(
                asset.getId(),
                asset.getName(),
                asset.getType(),
                asset.getEnvironment(),
                asset.getStatus(),
                asset.getOwner().getId(),
                providerId);
    }
}
