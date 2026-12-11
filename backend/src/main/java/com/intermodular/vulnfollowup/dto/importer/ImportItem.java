package com.intermodular.vulnfollowup.dto.importer;

import com.intermodular.vulnfollowup.dto.vulnerability.CvssRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

// Una vulnerabilidad del fichero JSON de importación (formato en data/README.md).
// Igual que VulnerabilityCreateRequest, salvo los activos: van por NOMBRE, porque un escáner
// conoce "web-01", no el id que tiene en nuestra base de datos. El importador los traduce a ids.
public record ImportItem(
        @NotBlank @Size(max = 30)
        String identifier,
        @NotBlank @Size(max = 200)
        String title,
        @NotBlank
        String description,
        String references,
        LocalDate targetDate,
        List<String> assets,
        @Valid
        CvssRequest cvss) {
}
