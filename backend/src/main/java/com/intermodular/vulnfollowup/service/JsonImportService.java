package com.intermodular.vulnfollowup.service;

import com.intermodular.vulnfollowup.dto.importer.ImportError;
import com.intermodular.vulnfollowup.dto.importer.ImportItem;
import com.intermodular.vulnfollowup.dto.importer.ImportJobResponse;
import com.intermodular.vulnfollowup.exception.ImportValidationException;
import com.intermodular.vulnfollowup.exception.InvalidRequestException;
import com.intermodular.vulnfollowup.exception.ResourceNotFoundException;
import com.intermodular.vulnfollowup.repository.ImportAuditDao;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

// Importación masiva en SEGUNDO PLANO (CU4).
//
// La petición HTTP no espera a que termine: se registra el trabajo, se manda al pool de hilos
// y se responde al momento (202 Accepted) con un id para consultar después cómo ha ido.
// Así una importación grande no deja la petición colgada ni ocupa un hilo de Tomcat.
@Service
public class JsonImportService {

    private static final Logger log = LoggerFactory.getLogger(JsonImportService.class);
    public static final int MAX_ITEMS = 5000; // límite para que nadie bloquee el servidor con un fichero enorme

    private final ImportTransactionService importTransactionService;
    private final ImportJobRegistry registry;
    private final ImportAuditDao auditDao;
    private final ExecutorService importExecutor;

    public JsonImportService(ImportTransactionService importTransactionService,
                             ImportJobRegistry registry,
                             ImportAuditDao auditDao,
                             ExecutorService importExecutor) {
        this.importTransactionService = importTransactionService;
        this.registry = registry;
        this.auditDao = auditDao;
        this.importExecutor = importExecutor;
    }

    public ImportJobResponse start(List<ImportItem> items, String username) {
        if (items == null || items.isEmpty()) {
            throw new InvalidRequestException("El fichero no contiene vulnerabilidades");
        }
        if (items.size() > MAX_ITEMS) {
            throw new InvalidRequestException("El fichero supera el máximo de " + MAX_ITEMS + " vulnerabilidades");
        }

        ImportJobResponse job = ImportJobResponse.pending(UUID.randomUUID(), username, items.size());
        registry.register(job);
        // submit() devuelve al momento: el trabajo lo hace un hilo del pool ("import-worker-N")
        importExecutor.submit(() -> run(job.jobId(), List.copyOf(items), username));
        return job;
    }

    public ImportJobResponse status(UUID jobId) {
        return registry.find(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la importación " + jobId));
    }

    // Se ejecuta en el hilo trabajador. La transacción se abre DENTRO de este hilo (en importAll),
    // porque una transacción va ligada al hilo que la abre.
    private void run(UUID jobId, List<ImportItem> items, String username) {
        registry.update(jobId, ImportJobResponse::running);
        try {
            int imported = importTransactionService.importAll(items);
            registry.update(jobId, job -> job.completed(imported));
            auditDao.record(username, imported, "COMPLETED: " + imported + " vulnerabilidades importadas");
            log.info("[{}] Importación {} completada: {} vulnerabilidades", Thread.currentThread().getName(), jobId, imported);
        } catch (ImportValidationException e) {
            registry.update(jobId, job -> job.failed(e.getErrors()));
            auditDao.record(username, 0, "FAILED (rollback): " + e.getErrors().size() + " errores");
            log.info("[{}] Importación {} rechazada con {} errores (rollback)", Thread.currentThread().getName(), jobId, e.getErrors().size());
        } catch (RuntimeException e) {
            registry.update(jobId, job -> job.failed(List.of(new ImportError(0, null, "Error inesperado: " + e.getMessage()))));
            auditDao.record(username, 0, "FAILED (rollback): error inesperado");
            log.error("Importación {} fallida", jobId, e);
        }
    }
}
