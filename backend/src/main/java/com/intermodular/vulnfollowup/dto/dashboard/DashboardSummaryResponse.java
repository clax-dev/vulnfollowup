package com.intermodular.vulnfollowup.dto.dashboard;

import com.intermodular.vulnfollowup.entity.Severity;
import com.intermodular.vulnfollowup.entity.VulnerabilityStatus;

import java.util.Map;

public record DashboardSummaryResponse(
        long totalVulnerabilities,
        Map<Severity, Long> totalVulnerabilitiesBySeverity, // COUNT(*) en JPQL devuelve Long
        Map<VulnerabilityStatus, Long> totalVulnerabilitiesByStatus,
        long unassessed // vulnerabilidades sin valoración CVSS
) {
}
