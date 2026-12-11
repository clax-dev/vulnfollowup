package com.intermodular.vulnfollowup.dto.importer;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

// Estado e informe de un trabajo de importación. Es inmutable: cada cambio de estado crea uno nuevo
// y sustituye al anterior en ImportJobRegistry, así ningún hilo ve un objeto a medio actualizar.
public record ImportJobResponse(
        UUID jobId,
        ImportJobStatus status,
        String requestedBy,
        int total,
        int imported,
        List<ImportError> errors,
        Instant createdAt,
        Instant finishedAt) {

    public static ImportJobResponse pending(UUID jobId, String requestedBy, int total) {
        return new ImportJobResponse(jobId, ImportJobStatus.PENDING, requestedBy, total, 0, List.of(), Instant.now(), null);
    }

    public ImportJobResponse running() {
        return new ImportJobResponse(jobId, ImportJobStatus.RUNNING, requestedBy, total, 0, List.of(), createdAt, null);
    }

    public ImportJobResponse completed(int importedCount) {
        return new ImportJobResponse(jobId, ImportJobStatus.COMPLETED, requestedBy, total, importedCount, List.of(), createdAt, Instant.now());
    }

    public ImportJobResponse failed(List<ImportError> importErrors) {
        return new ImportJobResponse(jobId, ImportJobStatus.FAILED, requestedBy, total, 0, List.copyOf(importErrors), createdAt, Instant.now());
    }
}
