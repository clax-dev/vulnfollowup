package com.intermodular.vulnfollowup.service;

import com.intermodular.vulnfollowup.dto.dashboard.DashboardSummaryResponse;
import com.intermodular.vulnfollowup.entity.Severity;
import com.intermodular.vulnfollowup.entity.VulnerabilityStatus;
import com.intermodular.vulnfollowup.repository.CvssAssessmentRepository;
import com.intermodular.vulnfollowup.repository.VulnerabilityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;

// Resumen para el dashboard: cuántas vulnerabilidades hay en total, por severidad, por estado y sin valorar.
// No hay from() porque no existe una entidad "Dashboard": la respuesta se monta aquí con los recuentos.
@Service
public class DashboardService {

    private final VulnerabilityRepository vulnerabilityRepository;
    private final CvssAssessmentRepository cvssAssessmentRepository;

    public DashboardService(VulnerabilityRepository vulnerabilityRepository,
                            CvssAssessmentRepository cvssAssessmentRepository) {
        this.vulnerabilityRepository = vulnerabilityRepository;
        this.cvssAssessmentRepository = cvssAssessmentRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        long total = vulnerabilityRepository.count();

        // Cada vulnerabilidad tiene como mucho una valoración (1:1),
        // así que las que no están valoradas son el total menos las valoraciones que hay.
        long unassessed = total - cvssAssessmentRepository.count();

        return new DashboardSummaryResponse(total, countBySeverity(), countByStatus(), unassessed);
    }

    // La BD solo devuelve las severidades que tienen alguna vulnerabilidad.
    // Empezamos con todas a 0 para que el cliente reciba siempre las cinco, aunque alguna no tenga ninguna.
    private Map<Severity, Long> countBySeverity() {
        Map<Severity, Long> counts = new EnumMap<>(Severity.class);

        for (Severity severity : Severity.values()) {
            counts.put(severity, 0L);
        }
        for (CvssAssessmentRepository.SeverityCount row : cvssAssessmentRepository.countBySeverity()) {
            counts.put(row.getSeverity(), row.getTotal());
        }

        return counts;
    }

    // Igual que la anterior, pero con los cuatro estados.
    private Map<VulnerabilityStatus, Long> countByStatus() {
        Map<VulnerabilityStatus, Long> counts = new EnumMap<>(VulnerabilityStatus.class);

        for (VulnerabilityStatus status : VulnerabilityStatus.values()) {
            counts.put(status, 0L);
        }
        for (VulnerabilityRepository.StatusCount row : vulnerabilityRepository.countByStatus()) {
            counts.put(row.getStatus(), row.getTotal());
        }

        return counts;
    }
}
