package com.tp6.entity;

import javax.persistence.*;

/**
 * Représente la table GERANT.
 *
 * Chaque gérant appartient à un seul département (ManyToOne),
 * mais un département peut avoir plusieurs gérants (OneToMany côté Departement).
 */
@Entity
@Table(name = "gerant")
public class Gerant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idG")
    private Long id;

    @Column(name = "nomG", nullable = false, length = 100)
    private String nom;

    @Column(name = "sexe", length = 10)
    private String sexe;

    @Column(name = "specialite", length = 100)
    private String specialite;

    /**
     * Relation ManyToOne vers Departement.
     * La colonne de jointure (#IdDep dans le schéma) sera créée dans la
     * table GERANT.
     */
    @ManyToOne
    @JoinColumn(name = "idDep", nullable = false)
    private Departement departement;

    public Gerant() {
    }

    public Gerant(String nom, String sexe, String specialite, Departement departement) {
        this.nom = nom;
        this.sexe = sexe;
        this.specialite = specialite;
        this.departement = departement;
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

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public Departement getDepartement() {
        return departement;
    }

    public void setDepartement(Departement departement) {
        this.departement = departement;
    }
}

