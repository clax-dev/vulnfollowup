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
import jakarta.persistence.Table;

/**
 * Una fila de la tabla "assets": un activo de la organización (servidor, aplicación, BD...).
 * Asset (activo) representan los elementos que tienen valor para la organización y que por lo tanto hay que proteger.
 */
@Entity
@Table(name = "assets")
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String name; // Nombre del activo. NOT NULL en la BD.

    // Texto libre: schema.sql no limita sus valores con CHECK.
    @Column(name = "tipo_asset", nullable = false, length = 30)
    private String type; // Tipo de activo: servidor, aplicación, etc. NOT NULL en la BD.

    // Cada activo tiene un responsable obligatorio (@ManyToOne hacia AppUser)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responsable", nullable = false)
    private AppUser owner; // Usuario responsable del activo. NOT NULL en la BD.

    // Texto libre: schema.sql no limita sus valores con CHECK.
    @Column(name = "entorno", nullable = false, length = 30)
    private String environment; // Entorno en el que se encuentra el activo. NOT NULL en la BD.

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 10)
    private AssetStatus status = AssetStatus.ACTIVE; // Estado del activo (enum). NOT NULL en la BD.

    // Proveedor TIC del que depende el activo. Opcional: un activo propio no tiene proveedor.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor")
    private Provider provider;

    // JPA necesita un constructor vacío para que lo tome Hibernate; protected para que nadie más lo use.
    protected Asset() {
    }

    // Constructor para crear un activo nuevo. El id lo rellena la BD y el estado empieza en ACTIVE.
    public Asset(String name, String type, AppUser owner, String environment, Provider provider) {
        this.name = name;
        this.type = type;
        this.owner = owner;
        this.environment = environment;
        this.provider = provider;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public AppUser getOwner() {
        return owner;
    }

    public void setOwner(AppUser owner) {
        this.owner = owner;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public AssetStatus getStatus() {
        return status;
    }

    public void setStatus(AssetStatus status) {
        this.status = status;
    }

    public Provider getProvider() {
        return provider;
    }

    public void setProvider(Provider provider) {
        this.provider = provider;
    }
}
