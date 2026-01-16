package com.tp6.dao;

import com.tp6.config.HibernateUtil;
import com.tp6.entity.Departement;
import org.hibernate.Session;

import java.util.List;

/**
 * DAO pour l'entité Departement.
 */
public class DepartementDao extends GenericDao<Departement, Long> {

    public DepartementDao() {
        super(Departement.class);
    }

    /**
     * HQL 1 : récupérer les départements par catégorie.
     *   from Departement d where d.categorie = :cat
     */
    public List<Departement> findByCategorie(String categorie) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Departement d where d.categorie = :cat",
                            Departement.class)
                    .setParameter("cat", categorie)
                    .getResultList();
        }
    }

    /**
     * HQL 2 : compter le nombre total de départements.
     *   select count(d) from Departement d
     */
    public long countDepartements() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select count(d) from Departement d",
                            Long.class)
                    .getSingleResult();
        }
    }
}

