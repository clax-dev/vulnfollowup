package com.intermodular.vulnfollowup.service;

import com.intermodular.vulnfollowup.dto.importer.ImportJobResponse;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.UnaryOperator;
import org.springframework.stereotype.Component;

// Registro en memoria de los trabajos de importación: el RECURSO COMPARTIDO del importador.
//
// Lo usan a la vez varios hilos:
// - los hilos de Tomcat, que crean trabajos (POST) y consultan su estado (GET);
// - los hilos del pool de importación, que cambian el estado mientras trabajan.
//
// Protección frente a condiciones de carrera:
// - ConcurrentHashMap: varios hilos pueden leer y escribir a la vez sin corromper el mapa
//   (con un HashMap normal, dos escrituras simultáneas pueden perder datos o dejarlo inconsistente).
// - computeIfPresent(): "leer el estado actual y sustituirlo por el siguiente" se hace de forma ATÓMICA
//   para esa clave. Ningún otro hilo puede colarse entre la lectura y la escritura.
// - ImportJobResponse es inmutable: un hilo que consulta nunca ve un trabajo a medio actualizar.
@Component
public class ImportJobRegistry {

    private final ConcurrentMap<UUID, ImportJobResponse> jobs = new ConcurrentHashMap<>();

    public void register(ImportJobResponse job) {
        jobs.put(job.jobId(), job);
    }

    public void update(UUID jobId, UnaryOperator<ImportJobResponse> change) {
        jobs.computeIfPresent(jobId, (id, current) -> change.apply(current));
    }

    public Optional<ImportJobResponse> find(UUID jobId) {
        return Optional.ofNullable(jobs.get(jobId));
    }
}
