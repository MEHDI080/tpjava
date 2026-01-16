package com.tp6.entity;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Représente la table ADHERENT.
 *
 * Cette classe est annotée avec @Entity pour indiquer à Hibernate
 * qu'elle doit être persistée dans la base de données.
 * Chaque attribut correspond à une colonne.
 */
@Entity
@Table(name = "adherent")
public class Adherent {

    /**
     * Clé primaire (idAd dans le schéma).
     * @Id indique la clé primaire.
     * @GeneratedValue : la valeur est générée automatiquement (AUTO incrément).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idAd")
    private Long id;

    @Column(name = "CIN", nullable = false, unique = true, length = 20)
    private String cin;

    @Column(name = "nomAd", nullable = false, length = 100)
    private String nom;

    @Column(name = "age")
    private int age;

    @Column(name = "profession", length = 100)
    private String profession;

    /**
     * Relation OneToMany avec Inscription.
     * Un adhérent peut avoir plusieurs inscriptions
     * dans différents départements.
     */
    @OneToMany(mappedBy = "adherent", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Inscription> inscriptions = new HashSet<>();

    public Adherent() {
    }

    public Adherent(String cin, String nom, int age, String profession) {
        this.cin = cin;
        this.nom = nom;
        this.age = age;
        this.profession = profession;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }

    public Set<Inscription> getInscriptions() {
        return inscriptions;
    }

    public void setInscriptions(Set<Inscription> inscriptions) {
        this.inscriptions = inscriptions;
    }
}

