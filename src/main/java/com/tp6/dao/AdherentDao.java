package com.tp6.dao;

import com.tp6.config.HibernateUtil;
import com.tp6.entity.Adherent;
import org.hibernate.Session;

import java.util.List;

/**
 * DAO spécifique pour l'entité Adherent.
 *
 * En plus des opérations CRUD de base fournies par GenericDao,
 * on ajoute ici des requêtes HQL "métier".
 */
public class AdherentDao extends GenericDao<Adherent, Long> {

    public AdherentDao() {
        super(Adherent.class);
    }

    /**
     * HQL 1 : récupérer les adhérents par profession.
     *   from Adherent a where a.profession = :profession
     */
    public List<Adherent> findByProfession(String profession) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Adherent a where a.profession = :profession",
                            Adherent.class)
                    .setParameter("profession", profession)
                    .getResultList();
        }
    }

    /**
     * HQL 2 : récupérer les adhérents dont l'âge est supérieur à une valeur.
     *   from Adherent a where a.age > :ageMin
     */
    public List<Adherent> findByAgeGreaterThan(int ageMin) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Adherent a where a.age > :ageMin",
                            Adherent.class)
                    .setParameter("ageMin", ageMin)
                    .getResultList();
        }
    }
}

