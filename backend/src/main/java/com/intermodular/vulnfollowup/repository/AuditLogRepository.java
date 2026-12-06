package com.intermodular.vulnfollowup.repository;

import com.intermodular.vulnfollowup.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// La auditoría casi solo se escribe (save desde el Service, en la misma transacción que el cambio).
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Historial de un registro concreto (ej. entity = "Vulnerability", recordId = 5), del cambio más antiguo al más nuevo.
    List<AuditLog> findByEntityAndRecordIdOrderByCreatedAtAsc(String entity, Long recordId);
}
