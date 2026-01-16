package com.tp6.dao;

import com.tp6.config.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.io.Serializable;
import java.util.List;
import java.util.function.Consumer;

/**
 * DAO générique qui factorise les opérations CRUD de base.
 *
 * Les classes spécifiques (AdherentDao, LivreDao, ...) vont hériter
 * de cette classe pour éviter de réécrire le même code.
 *
 * @param <T>  type de l'entité (Adherent, Departement, ...)
 * @param <ID> type de la clé primaire (Long, InscriptionId, ...)
 */
public abstract class GenericDao<T, ID extends Serializable> {

    private final Class<T> entityClass;

    protected GenericDao(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    /**
     * Méthode utilitaire qui ouvre une session, démarre une transaction,
     * exécute un bloc de code puis valide ou annule la transaction.
     */
    protected void executeInsideTransaction(Consumer<Session> action) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            action.accept(session);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Persist une nouvelle entité dans la base (INSERT).
     */
    public void save(T entity) {
        executeInsideTransaction(session -> session.save(entity));
    }

    /**
     * Met à jour une entité existante (UPDATE).
     */
    public void update(T entity) {
        executeInsideTransaction(session -> session.update(entity));
    }

    /**
     * Supprime une entité (DELETE).
     */
    public void delete(T entity) {
        executeInsideTransaction(session -> session.delete(entity));
    }

    /**
     * Recherche par identifiant (SELECT ... WHERE id = ?).
     */
    public T findById(ID id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(entityClass, id);
        }
    }

    /**
     * Retourne toutes les lignes de la table associée à l'entité.
     */
    @SuppressWarnings("unchecked")
    public List<T> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from " + entityClass.getSimpleName()).list();
        }
    }
}

