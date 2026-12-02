package com.intermodular.vulnfollowup.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Una fila de la tabla "users".
 * La contraseña se guarda SIEMPRE como hash (BCrypt); el hash lo calcula el Service, nunca esta clase.
 * AppUser en vez de User para evitar confusiones con la capa de seguridad de Spring, que tiene su propia clase User.
 * Un usuario tiene un rol (ManyToOne con Role). El rol indica qué acciones puede hacer
 */
@Entity
@Table(name = "users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario", nullable = false, unique = true, length = 50)
    private String username; // Nombre de usuario. NOT NULL y UNIQUE en la BD.

    @Column(name = "contrasena", nullable = false, length = 100)
    // hasheada con BCrypt. El Service se encarga de calcular el hash, nunca esta clase.
    private String passwordHash; // Hash de la contraseña. NOT NULL en la BD.

    // Muchos usuarios comparten un rol. LAZY: el rol solo se lee de la BD cuando se usa.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_rol", nullable = false)
    private Role role; // Rol del usuario. NOT NULL en la BD.

    // JPA necesita un constructor vacío para que lo tome Hibernate; protected para que nadie más lo use.
    protected AppUser() {
    }

    // Constructor para crear un usuario nuevo. El id lo rellena automáticamente la BD.
    public AppUser(String username, String passwordHash, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
