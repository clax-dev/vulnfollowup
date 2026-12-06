package com.intermodular.vulnfollowup.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Una fila de la tabla "cvss_assessments": la valoración CVSS Base de una vulnerabilidad.
 * Relación 1:1 con Vulnerability (columna vulnerabilidad UNIQUE): cada vulnerabilidad tiene como mucho una valoración.
 * La coherencia versión / vector / puntuación / severidad la valida el Service; los CHECK de la BD son la última barrera.
 */
@Entity
@Table(name = "cvss_assessments")
public class CvssAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Lado propietario de la relación 1:1: aquí está la FK. LAZY: la vulnerabilidad solo se lee cuando se usa.
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vulnerabilidad", nullable = false, unique = true)
    private Vulnerability vulnerability; // Vulnerabilidad valorada. NOT NULL y UNIQUE en la BD.

    // String y no enum: los valores "3.1" y "4.0" no son nombres válidos de constante Java.
    @Column(name = "version_cvss", nullable = false, length = 3)
    private String cvssVersion; // Versión CVSS: "3.1" o "4.0". NOT NULL en la BD.

    @Column(name = "vector", nullable = false, length = 255)
    private String vector; // Vector CVSS, debe empezar por "CVSS:<versión>/". NOT NULL en la BD.

    // BigDecimal y no double: NUMERIC(3,1) es decimal exacto (6.9 se guarda como 6.9, no como 6.8999...).
    @Column(name = "puntuacion", nullable = false, precision = 3, scale = 1)
    private BigDecimal score; // Puntuación de 0.0 a 10.0. NOT NULL en la BD.

    @Enumerated(EnumType.STRING)
    @Column(name = "severidad", nullable = false, length = 10)
    private Severity severity; // Severidad cualitativa (enum). NOT NULL en la BD.

    @Column(name = "fecha_valoracion", nullable = false, updatable = false)
    private Instant assessedAt; // Fecha de la primera valoración. NOT NULL y no actualizable en la BD.

    // Solo la cambia reassess(): así nunca se revalora sin dejar la fecha.
    @Column(name = "fecha_revaloracion")
    private Instant reassessedAt; // Fecha de la última revaloración. NULL si nunca se ha revalorado.

    // JPA necesita un constructor vacío para que lo tome Hibernate; protected para que nadie más lo use.
    protected CvssAssessment() {
    }

    // Constructor para crear una valoración CVSS nueva. El id lo rellena la BD y la fecha el backend al guardar.
    public CvssAssessment(Vulnerability vulnerability, String cvssVersion, String vector,
                          BigDecimal score, Severity severity) {
        this.vulnerability = vulnerability;
        this.cvssVersion = cvssVersion;
        this.vector = vector;
        this.score = score;
        this.severity = severity;
    }

    // Se ejecuta justo antes del INSERT: la fecha la pone el backend, no el cliente.
    @PrePersist
    void onCreate() {
        if (assessedAt == null) {
            assessedAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Vulnerability getVulnerability() {
        return vulnerability;
    }

    public String getCvssVersion() {
        return cvssVersion;
    }

    public String getVector() {
        return vector;
    }

    public BigDecimal getScore() {
        return score;
    }

    public Severity getSeverity() {
        return severity;
    }

    public Instant getAssessedAt() {
        return assessedAt;
    }

    public Instant getReassessedAt() {
        return reassessedAt;
    }

    // Revalora la vulnerabilidad: cambia los cuatro datos de golpe y apunta cuándo.
    // Sustituye a los setters para que no se pueda cambiar la puntuación sin la severidad, ni sin la fecha.
    // La fecha de la primera valoración (assessedAt) no se toca.
    public void reassess(String cvssVersion, String vector, BigDecimal score, Severity severity) {
        this.cvssVersion = cvssVersion;
        this.vector = vector;
        this.score = score;
        this.severity = severity;
        this.reassessedAt = Instant.now();
    }
}
