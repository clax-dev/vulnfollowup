package com.intermodular.vulnfollowup.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Una fila de la tabla "audit_logs": un cambio de un campo hecho por un usuario.
 * Sin setters: la auditoría solo se escribe, nunca se modifica (si se pudiera editar, dejaría de ser fiable).
 * entity + recordId apuntan a cualquier tabla sin FK (relación "genérica"): así una sola tabla audita todas.
 * Nunca se guardan contraseñas ni tokens en oldValue / newValue.
 */
@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Un usuario genera muchos registros de auditoría.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario", nullable = false)
    private AppUser user; // Usuario que hizo el cambio. NOT NULL en la BD.

    @Column(name = "entidad", nullable = false, length = 50)
    private String entity; // Entidad modificada (ej. "Vulnerability"). NOT NULL en la BD.

    @Column(name = "registro", nullable = false)
    private Long recordId; // id de la fila modificada. NOT NULL en la BD.

    @Column(name = "campo", nullable = false, length = 50)
    private String field; // Campo modificado (ej. "status"). NOT NULL en la BD.

    @Column(name = "valor_antiguo", columnDefinition = "TEXT")
    private String oldValue; // Valor antes del cambio. Puede ser NULL (ej. al crear).

    @Column(name = "valor_nuevo", columnDefinition = "TEXT")
    private String newValue; // Valor después del cambio. Puede ser NULL (ej. al borrar).

    @Column(name = "fecha", nullable = false, updatable = false)
    private Instant createdAt; // Momento del cambio. NOT NULL y no actualizable en la BD.

    // JPA necesita un constructor vacío para que lo tome Hibernate; protected para que nadie más lo use.
    protected AuditLog() {
    }

    // Constructor para crear un registro de auditoría nuevo. El id lo rellena la BD y la fecha el backend al guardar.
    public AuditLog(AppUser user, String entity, Long recordId, String field, String oldValue, String newValue) {
        this.user = user;
        this.entity = entity;
        this.recordId = recordId;
        this.field = field;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    // Se ejecuta justo antes del INSERT: la fecha la pone el backend, no el cliente.
    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public AppUser getUser() {
        return user;
    }

    public String getEntity() {
        return entity;
    }

    public Long getRecordId() {
        return recordId;
    }

    public String getField() {
        return field;
    }

    public String getOldValue() {
        return oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
