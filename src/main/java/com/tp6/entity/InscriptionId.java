package com.tp6.entity;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/**
 * Clé primaire composite de la table INSCRIPTION.
 *
 * Dans le schéma relationnel, la clé est composée de :
 *   - idDep
 *   - idAd
 * On regroupe donc ces deux colonnes dans une classe @Embeddable.
 */
@Embeddable
public class InscriptionId implements Serializable {

    @Column(name = "idDep")
    private Long idDepartement;

    @Column(name = "idAd")
    private Long idAdherent;

    public InscriptionId() {
    }

    public InscriptionId(Long idDepartement, Long idAdherent) {
        this.idDepartement = idDepartement;
        this.idAdherent = idAdherent;
    }

    public Long getIdDepartement() {
        return idDepartement;
    }

    public void setIdDepartement(Long idDepartement) {
        this.idDepartement = idDepartement;
    }

    public Long getIdAdherent() {
        return idAdherent;
    }

    public void setIdAdherent(Long idAdherent) {
        this.idAdherent = idAdherent;
    }

    /**
     * equals / hashCode sont indispensables pour une clé composite.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InscriptionId that = (InscriptionId) o;
        return Objects.equals(idDepartement, that.idDepartement)
                && Objects.equals(idAdherent, that.idAdherent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idDepartement, idAdherent);
    }
}

