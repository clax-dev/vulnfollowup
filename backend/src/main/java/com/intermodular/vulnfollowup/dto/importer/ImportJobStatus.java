package com.intermodular.vulnfollowup.dto.importer;

// Estados de un trabajo de importación.
// PENDING: en la cola del pool. RUNNING: un hilo lo está procesando.
// COMPLETED: se guardó todo. FAILED: hubo errores y se deshizo todo (rollback).
public enum ImportJobStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    FAILED
}
