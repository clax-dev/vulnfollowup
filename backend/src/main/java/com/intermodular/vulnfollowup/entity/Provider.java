package com.intermodular.vulnfollowup.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Una fila de la tabla "providers": proveedor TIC del que dependen activos (marco DORA).
 */
@Entity
@Table(name = "providers")
public class Provider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_empresa", nullable = false, length = 100)
    private String business; // Nombre de la empresa proveedora, NOT NULL, máximo 100 caracteres.

    @Column(name = "servicio", nullable = false, length = 150)
    private String service; // Nombre del servicio TIC que provee la empresa, NOT NULL, máximo 150 caracteres.

    @Enumerated(EnumType.STRING)
    @Column(name = "criticidad", nullable = false, length = 10)
    private Criticality criticality; // Nivel de criticidad del proveedor (enum), NOT NULL

    @Column(name = "contrato", length = 100)
    private String contract; // Nombre del contrato del proveedor. Puede ser NULL, máximo 100 caracteres.

    @Column(name = "fecha_revision")
    private LocalDate reviewDate; // Fecha de la última revisión del proveedor. Puede ser NULL.

    @Column(name = "contacto", length = 150)
    private String contact; // Nombre del contacto del proveedor. Puede ser NULL, máximo 150 caracteres.

    // JPA necesita un constructor vacío para que lo tome Hibernate; protected para que nadie más lo use.
    protected Provider() {
    }

    // Constructor para crear un proveedor nuevo con sus campos obligatorios. El id lo rellena automáticamente la BD.
    public Provider(String business, String service, Criticality criticality, String contract, String contact, LocalDate reviewDate) {
        this.business = business;
        this.service = service;
        this.criticality = criticality;
        this.contract = contract;
        this.contact = contact;
        this.reviewDate = reviewDate;
    }

    public Long getId() {
        return id;
    }

    public String getBusiness() {
        return business;
    }

    public void setBusiness(String business) {
        this.business = business;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public Criticality getCriticality() {
        return criticality;
    }

    public void setCriticality(Criticality criticality) {
        this.criticality = criticality;
    }

    public String getContract() {
        return contract;
    }

    public void setContract(String contract) {
        this.contract = contract;
    }

    public LocalDate getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(LocalDate reviewDate) {
        this.reviewDate = reviewDate;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }
}