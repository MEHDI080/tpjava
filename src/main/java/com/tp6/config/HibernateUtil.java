package com.tp6.config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Classe utilitaire chargée de créer une unique instance de SessionFactory.
 * La SessionFactory est lourde à créer, donc on la construit une seule fois
 * au démarrage de l'application, puis on la réutilise pour obtenir des Session.
 */
public class HibernateUtil {

    // Instance unique de SessionFactory (pattern Singleton)
    private static final SessionFactory sessionFactory = buildSessionFactory();

    /**
     * Méthode privée qui lit le fichier hibernate.cfg.xml et construit la SessionFactory.
     */
    private static SessionFactory buildSessionFactory() {
        try {
            // Configuration() lit hibernate.cfg.xml dans le classpath
            Configuration configuration = new Configuration().configure();
            return configuration.buildSessionFactory();
        } catch (Throwable ex) {
            // En cas d'erreur, on relance une Exception plus explicite
            System.err.println("Erreur lors de l'initialisation de SessionFactory : " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    /**
     * Méthode publique utilisée par les DAO pour récupérer la SessionFactory.
     */
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    /**
     * Appelée lors de la fermeture de l'application pour libérer les ressources.
     */
    public static void shutdown() {
        getSessionFactory().close();
    }
}

