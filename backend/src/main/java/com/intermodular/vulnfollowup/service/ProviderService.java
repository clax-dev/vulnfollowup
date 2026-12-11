package com.intermodular.vulnfollowup.service;

import com.intermodular.vulnfollowup.dto.provider.ProviderRequest;
import com.intermodular.vulnfollowup.dto.provider.ProviderResponse;
import com.intermodular.vulnfollowup.entity.Provider;
import com.intermodular.vulnfollowup.exception.ResourceNotFoundException;
import com.intermodular.vulnfollowup.repository.ProviderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Alta, consulta y edición de proveedores TIC. No hay borrado porque el enunciado no lo pide (apartado 11.5).
@Service
public class ProviderService {

    private final ProviderRepository providerRepository;

    // Spring nos pasa el repository al crear el service.
    public ProviderService(ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
    }

    // Todos los proveedores.
    @Transactional(readOnly = true)
    public List<ProviderResponse> findAll() {
        return providerRepository.findAll().stream()
                .map(ProviderResponse::from)
                .toList();
    }

    // Un proveedor por su id. Si no existe, se lanza la excepción y el cliente recibirá un 404.
    @Transactional(readOnly = true)
    public ProviderResponse findById(Long id) {
        return ProviderResponse.from(getProvider(id));
    }

    // Crea un proveedor con los datos que llegan del cliente (ya validados con @Valid en el controller).
    @Transactional
    public ProviderResponse create(ProviderRequest request) {
        Provider provider = new Provider(
                request.business(),
                request.service(),
                request.criticality(),
                request.contract(),
                request.contact(),
                request.reviewDate());

        return ProviderResponse.from(providerRepository.save(provider));
    }

    // Cambia todos los datos de un proveedor que ya existe.
    @Transactional
    public ProviderResponse update(Long id, ProviderRequest request) {
        Provider provider = getProvider(id);

        provider.setBusiness(request.business());
        provider.setService(request.service());
        provider.setCriticality(request.criticality());
        provider.setContract(request.contract());
        provider.setContact(request.contact());
        provider.setReviewDate(request.reviewDate());

        return ProviderResponse.from(providerRepository.save(provider));
    }

    // Busca el proveedor o lanza la excepción. Lo usan findById y update para no repetir el mismo código.
    private Provider getProvider(Long id) {
        return providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor", id));
    }
}
