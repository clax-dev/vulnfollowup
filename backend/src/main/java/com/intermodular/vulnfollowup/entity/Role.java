package com.intermodular.vulnfollowup.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Una fila de la tabla "roles". Las filas las carga data.sql; la app solo las lee.
 */
@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, unique = true, length = 20)
    private RoleName name; // Nombre del rol (enum). NOT NULL y UNIQUE en la BD.

    // JPA necesita un constructor vacío para que lo tome Hibernate; protected para que nadie más lo use.
    // No hay constructor público: los roles los crea data.sql, la app solo los lee.
    protected Role() {
    }

    public Long getId() {
        return id;
    }

    public RoleName getName() {
        return name;
    }
}
