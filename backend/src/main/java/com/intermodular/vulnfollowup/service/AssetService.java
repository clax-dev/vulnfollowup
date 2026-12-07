package com.intermodular.vulnfollowup.service;

import com.intermodular.vulnfollowup.dto.asset.AssetRequest;
import com.intermodular.vulnfollowup.dto.asset.AssetResponse;
import com.intermodular.vulnfollowup.entity.AppUser;
import com.intermodular.vulnfollowup.entity.Asset;
import com.intermodular.vulnfollowup.entity.AssetStatus;
import com.intermodular.vulnfollowup.entity.Provider;
import com.intermodular.vulnfollowup.exception.InvalidRequestException;
import com.intermodular.vulnfollowup.exception.ResourceNotFoundException;
import com.intermodular.vulnfollowup.repository.AppUserRepository;
import com.intermodular.vulnfollowup.repository.AssetRepository;
import com.intermodular.vulnfollowup.repository.ProviderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Alta, consulta, edición y desactivación de activos.
// Los activos no se borran: se desactivan, para no perder a qué vulnerabilidades afectaban.
@Service
public class AssetService {

    private final AssetRepository assetRepository;
    private final AppUserRepository appUserRepository;
    private final ProviderRepository providerRepository;

    // Además del suyo, necesita los repositories de usuarios y proveedores:
    // el cliente manda ids y el activo necesita los objetos.
    public AssetService(AssetRepository assetRepository,
                        AppUserRepository appUserRepository,
                        ProviderRepository providerRepository) {
        this.assetRepository = assetRepository;
        this.appUserRepository = appUserRepository;
        this.providerRepository = providerRepository;
    }

    // Todos los activos.
    @Transactional(readOnly = true)
    public List<AssetResponse> findAll() {
        return assetRepository.findAll().stream()
                .map(AssetResponse::from)
                .toList();
    }

    // Un activo por su id. Si no existe, 404.
    @Transactional(readOnly = true)
    public AssetResponse findById(Long id) {
        return AssetResponse.from(getAsset(id));
    }

    // Crea un activo. Si no llega estado, se queda en ACTIVE (el valor por defecto de la entidad).
    @Transactional
    public AssetResponse create(AssetRequest request) {
        Asset asset = new Asset(
                request.name(),
                request.type(),
                getResponsible(request.responsibleId()),
                request.environment(),
                getProvider(request.providerId()));

        if (request.status() != null) {
            asset.setStatus(request.status());
        }

        return AssetResponse.from(assetRepository.save(asset));
    }

    // Edita un activo. Si no llega estado, se mantiene el que tenía:
    // corregir el nombre de un activo desactivado no debe volver a activarlo.
    @Transactional
    public AssetResponse update(Long id, AssetRequest request) {
        Asset asset = getAsset(id);

        asset.setName(request.name());
        asset.setType(request.type());
        asset.setEnvironment(request.environment());
        asset.setOwner(getResponsible(request.responsibleId()));
        asset.setProvider(getProvider(request.providerId()));

        if (request.status() != null) {
            asset.setStatus(request.status());
        }

        return AssetResponse.from(assetRepository.save(asset));
    }

    // Desactiva un activo en lugar de borrarlo. Si ya estaba inactivo, no pasa nada.
    @Transactional
    public AssetResponse deactivate(Long id) {
        Asset asset = getAsset(id);
        asset.setStatus(AssetStatus.INACTIVE);

        return AssetResponse.from(assetRepository.save(asset));
    }

    // Busca el activo o lanza 404: es el recurso que se pide en la URL.
    private Asset getAsset(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Activo", id));
    }

    // Busca el responsable o lanza 400: el activo existe, lo que está mal es el dato que manda el cliente.
    private AppUser getResponsible(Long responsibleId) {
        return appUserRepository.findById(responsibleId)
                .orElseThrow(() -> new InvalidRequestException(
                        "El responsable con id " + responsibleId + " no existe"));
    }

    // El proveedor es opcional: si no llega, el activo es propio y se queda sin proveedor.
    private Provider getProvider(Long providerId) {
        if (providerId == null) {
            return null;
        }

        return providerRepository.findById(providerId)
                .orElseThrow(() -> new InvalidRequestException(
                        "El proveedor con id " + providerId + " no existe"));
    }
}
