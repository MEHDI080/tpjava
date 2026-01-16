package com.tp6.entity;

import javax.persistence.*;
import java.time.LocalDate;

/**
 * Représente la table INSCRIPTION.
 *
 * Cette table est une table d'association entre ADHERENT et DEPARTEMENT.
 * Elle permet de modéliser une relation ManyToMany :
 *   - un adhérent peut être inscrit dans plusieurs départements
 *   - un département peut contenir plusieurs adhérents.
 */
@Entity
@Table(name = "inscription")
public class Inscription {

    /**
     * Clé primaire composite de la table, encapsulée dans InscriptionId.
     */
    @EmbeddedId
    private InscriptionId id;

    /**
     * ManyToOne vers Departement.
     * @MapsId("idDepartement") indique que la colonne de jointure
     * correspond à la partie idDep de la clé composite.
     */
    @ManyToOne
    @MapsId("idDepartement")
    @JoinColumn(name = "idDep")
    private Departement departement;

    /**
     * ManyToOne vers Adherent.
     * @MapsId("idAdherent") indique que la colonne de jointure
     * correspond à la partie idAd de la clé composite.
     */
    @ManyToOne
    @MapsId("idAdherent")
    @JoinColumn(name = "idAd")
    private Adherent adherent;

    /**
     * On ajoute une date d'inscription pour enrichir l'exemple.
     */
    @Column(name = "dateInscription")
    private LocalDate dateInscription;

    public Inscription() {
    }

    public Inscription(Departement departement, Adherent adherent, LocalDate dateInscription) {
        this.departement = departement;
        this.adherent = adherent;
        this.dateInscription = dateInscription;
        this.id = new InscriptionId(departement.getId(), adherent.getId());
    }

    public InscriptionId getId() {
        return id;
    }

    public void setId(InscriptionId id) {
        this.id = id;
    }

    public Departement getDepartement() {
        return departement;
    }

    public void setDepartement(Departement departement) {
        this.departement = departement;
    }

    public Adherent getAdherent() {
        return adherent;
    }

    public void setAdherent(Adherent adherent) {
        this.adherent = adherent;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }
}

