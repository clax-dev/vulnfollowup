package com.intermodular.vulnfollowup.dto.provider;

import com.intermodular.vulnfollowup.entity.Criticality;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProviderRequest(
        @NotBlank @Size(max = 100)
        String business,          // columna nombre_empresa: NOT NULL, 100
        @NotBlank @Size(max = 150)
        String service,           // columna servicio: NOT NULL, 150
        @Size(min = 1, max = 100)
        String contract,          // columna contrato: opcional, 100
        @Size(min = 1, max = 150)
        String contact,           // columna contacto: opcional, 150
        @NotNull
        Criticality criticality,  // columna criticidad: LOW, MEDIUM, HIGH
        @PastOrPresent
        LocalDate reviewDate) {   // columna fecha_revision: opcional, no puede ser futura
}
