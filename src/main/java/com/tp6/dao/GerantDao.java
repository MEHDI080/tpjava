package com.tp6.dao;

import com.tp6.config.HibernateUtil;
import com.tp6.entity.Gerant;
import org.hibernate.Session;

import java.util.List;

/**
 * DAO pour l'entité Gerant.
 */
public class GerantDao extends GenericDao<Gerant, Long> {

    public GerantDao() {
        super(Gerant.class);
    }

    /**
     * HQL 1 : chercher les gérants par spécialité.
     */
    public List<Gerant> findBySpecialite(String specialite) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Gerant g where g.specialite = :spec",
                            Gerant.class)
                    .setParameter("spec", specialite)
                    .getResultList();
        }
    }

    /**
     * HQL 2 : chercher les gérants par sexe.
     */
    public List<Gerant> findBySexe(String sexe) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Gerant g where g.sexe = :sexe",
                            Gerant.class)
                    .setParameter("sexe", sexe)
                    .getResultList();
        }
    }
}

