package com.intermodular.vulnfollowup.dto.asset;

import com.intermodular.vulnfollowup.entity.AssetStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AssetRequest(
        @NotBlank @Size(max = 100)
        String name,          // columna nombre: NOT NULL, 100
        @NotBlank @Size(max = 30)
        String type,          // columna tipo_asset: NOT NULL, 30
        @NotBlank @Size(max = 30)
        String environment,   // columna entorno: NOT NULL, 30
        AssetStatus status,   // opcional: si llega null, el service deja ACTIVE
        @NotNull @Positive
        Long responsibleId,   // columna responsable: obligatorio
        @Positive
        Long providerId) {    // columna proveedor: opcional (activo propio)
}
