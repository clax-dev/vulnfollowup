package com.intermodular.vulnfollowup.repository;

import com.intermodular.vulnfollowup.entity.CvssAssessment;
import com.intermodular.vulnfollowup.entity.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CvssAssessmentRepository extends JpaRepository<CvssAssessment, Long> {

    // La valoración de una vulnerabilidad. Optional porque hay una o ninguna (la columna es UNIQUE).
    Optional<CvssAssessment> findByVulnerabilityId(Long vulnerabilityId);

    // Para el dashboard: cuántas vulnerabilidades hay de cada severidad, en una sola consulta.
    @Query("SELECT c.severity AS severity, COUNT(c) AS total FROM CvssAssessment c GROUP BY c.severity")
    List<SeverityCount> countBySeverity();

    // Cada fila del resultado anterior: una severidad y cuántas tiene.
    interface SeverityCount {
        Severity getSeverity();
        Long getTotal();
    }
}
