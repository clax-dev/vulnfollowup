package com.intermodular.vulnfollowup.dto.asset;

import com.intermodular.vulnfollowup.entity.AssetStatus;

public record AssetResponse(
        Long id,
        String name,
        String type,
        String environment,
        AssetStatus status,
        Long responsibleId,
        Long providerId) {    // null si el activo es propio
}
