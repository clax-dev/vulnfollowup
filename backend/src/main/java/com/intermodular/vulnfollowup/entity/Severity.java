package com.intermodular.vulnfollowup.entity;

/**
 * Severidad cualitativa CVSS. Coincide con el CHECK de cvss_assessments en schema.sql.
 * Rangos: NONE 0.0 · LOW 0.1-3.9 · MEDIUM 4.0-6.9 · HIGH 7.0-8.9 · CRITICAL 9.0-10.0.
 * Comprobar que la severidad encaja con la puntuación lo hace el Service (y la BD como última barrera).
 */
public enum Severity {
    NONE,
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}
