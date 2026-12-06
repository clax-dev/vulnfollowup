package com.intermodular.vulnfollowup.dto.provider;

import com.intermodular.vulnfollowup.entity.Criticality;
import com.intermodular.vulnfollowup.entity.Provider;

import java.time.LocalDate;

// Mismos campos y mismo orden que ProviderRequest, más el id.
public record ProviderResponse(
        Long id,
        String business,
        String service,
        String contract,
        String contact,
        Criticality criticality,
        LocalDate reviewDate) {

    // Pasa un proveedor de la BD a la respuesta que ve el cliente.
    // Está aquí para que cualquier service que devuelva proveedores lo haga igual.
    public static ProviderResponse from(Provider provider) {
        return new ProviderResponse(
                provider.getId(),
                provider.getBusiness(),
                provider.getService(),
                provider.getContract(),
                provider.getContact(),
                provider.getCriticality(),
                provider.getReviewDate());
    }
}
