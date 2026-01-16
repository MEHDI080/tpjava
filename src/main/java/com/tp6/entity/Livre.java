package com.tp6.entity;

import javax.persistence.*;

/**
 * Représente la table LIVRE.
 *
 * Chaque livre appartient à un seul département (ManyToOne).
 */
@Entity
@Table(name = "livre")
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idL")
    private Long id;

    @Column(name = "titre", nullable = false, length = 200)
    private String titre;

    @Column(name = "auteur", length = 100)
    private String auteur;

    /**
     * Relation ManyToOne : plusieurs livres peuvent appartenir
     * au même département.
     */
    @ManyToOne
    @JoinColumn(name = "idDep", nullable = false)
    private Departement departement;

    public Livre() {
    }

    public Livre(String titre, String auteur, Departement departement) {
        this.titre = titre;
        this.auteur = auteur;
        this.departement = departement;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public Departement getDepartement() {
        return departement;
    }

    public void setDepartement(Departement departement) {
        this.departement = departement;
    }
}

