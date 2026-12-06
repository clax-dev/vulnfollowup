package com.intermodular.vulnfollowup.dto.provider;

import com.intermodular.vulnfollowup.entity.Criticality;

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
}
