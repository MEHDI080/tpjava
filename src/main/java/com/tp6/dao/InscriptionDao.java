package com.tp6.dao;

import com.tp6.config.HibernateUtil;
import com.tp6.entity.Inscription;
import com.tp6.entity.InscriptionId;
import org.hibernate.Session;

import java.util.List;

/**
 * DAO pour l'entité Inscription.
 *
 * Cette classe illustre la persistance d'une entité avec clé primaire composite.
 */
public class InscriptionDao extends GenericDao<Inscription, InscriptionId> {

    public InscriptionDao() {
        super(Inscription.class);
    }

    /**
     * HQL 1 : récupérer les inscriptions d'un département donné.
     */
    public List<Inscription> findByDepartement(Long idDepartement) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Inscription i where i.departement.id = :idDep",
                            Inscription.class)
                    .setParameter("idDep", idDepartement)
                    .getResultList();
        }
    }

    /**
     * HQL 2 : récupérer les inscriptions d'un adhérent donné.
     */
    public List<Inscription> findByAdherent(Long idAdherent) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Inscription i where i.adherent.id = :idAd",
                            Inscription.class)
                    .setParameter("idAd", idAdherent)
                    .getResultList();
        }
    }
}

