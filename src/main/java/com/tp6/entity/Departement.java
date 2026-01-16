package com.tp6.entity;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Représente la table DEPARTEMENT.
 *
 * Un département possède plusieurs livres, plusieurs gérants
 * et plusieurs inscriptions d'adhérents.
 */
@Entity
@Table(name = "departement")
public class Departement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idDep")
    private Long id;

    @Column(name = "NomDep", nullable = false, length = 100)
    private String nom;

    @Column(name = "categorie", length = 100)
    private String categorie;

    /**
     * Relation OneToMany : un département possède plusieurs livres.
     */
    @OneToMany(mappedBy = "departement", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Livre> livres = new HashSet<>();

    /**
     * Relation OneToMany : un département possède plusieurs gérants.
     */
    @OneToMany(mappedBy = "departement", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Gerant> gerants = new HashSet<>();

    /**
     * Relation OneToMany avec Inscription.
     */
    @OneToMany(mappedBy = "departement", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Inscription> inscriptions = new HashSet<>();

    public Departement() {
    }

    public Departement(String nom, String categorie) {
        this.nom = nom;
        this.categorie = categorie;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public Set<Livre> getLivres() {
        return livres;
    }

    public void setLivres(Set<Livre> livres) {
        this.livres = livres;
    }

    public Set<Gerant> getGerants() {
        return gerants;
    }

    public void setGerants(Set<Gerant> gerants) {
        this.gerants = gerants;
    }

    public Set<Inscription> getInscriptions() {
        return inscriptions;
    }

    public void setInscriptions(Set<Inscription> inscriptions) {
        this.inscriptions = inscriptions;
    }
}

