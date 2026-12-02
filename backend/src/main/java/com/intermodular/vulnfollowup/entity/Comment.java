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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Una fila de la tabla "comments": comentario o evidencia sobre una vulnerabilidad.
 * Sin setters: un comentario no se edita una vez escrito (forma parte del historial de seguimiento).
 */
@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Una vulnerabilidad tiene muchos comentarios. Si se borra la vulnerabilidad, la BD borra sus comentarios (CASCADE).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vulnerabilidad", nullable = false)
    private Vulnerability vulnerability; // Vulnerabilidad comentada. NOT NULL en la BD.

    // Un usuario escribe muchos comentarios.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario", nullable = false)
    private AppUser author; // Usuario que escribe el comentario. NOT NULL en la BD.

    @Column(name = "texto", nullable = false, columnDefinition = "TEXT")
    private String text; // Contenido del comentario. NOT NULL en la BD.

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 10)
    private CommentType type; // Comentario normal o evidencia (enum). NOT NULL en la BD.

    @Column(name = "fecha", nullable = false, updatable = false)
    private Instant createdAt; // Fecha del comentario. NOT NULL y no actualizable en la BD.

    // JPA necesita un constructor vacío para que lo tome Hibernate; protected para que nadie más lo use.
    protected Comment() {
    }

    // Constructor para crear un comentario nuevo. El id lo rellena la BD y la fecha el backend al guardar.
    public Comment(Vulnerability vulnerability, AppUser author, String text, CommentType type) {
        this.vulnerability = vulnerability;
        this.author = author;
        this.text = text;
        this.type = type;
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

    public Vulnerability getVulnerability() {
        return vulnerability;
    }

    public AppUser getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public CommentType getType() {
        return type;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
