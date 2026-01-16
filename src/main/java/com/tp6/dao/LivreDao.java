package com.tp6.dao;

import com.tp6.config.HibernateUtil;
import com.tp6.entity.Livre;
import org.hibernate.Session;

import java.util.List;

/**
 * DAO pour l'entité Livre.
 */
public class LivreDao extends GenericDao<Livre, Long> {

    public LivreDao() {
        super(Livre.class);
    }

    /**
     * HQL 1 : récupérer les livres par auteur exact.
     */
    public List<Livre> findByAuteur(String auteur) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Livre l where l.auteur = :auteur",
                            Livre.class)
                    .setParameter("auteur", auteur)
                    .getResultList();
        }
    }

    /**
     * HQL 2 : chercher les livres dont le titre contient un mot-clé.
     *   where lower(l.titre) like :motCle
     */
    public List<Livre> findByTitreContains(String motCle) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Livre l where lower(l.titre) like :motCle",
                            Livre.class)
                    .setParameter("motCle", "%" + motCle.toLowerCase() + "%")
                    .getResultList();
        }
    }
}

