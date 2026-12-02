package br.edu.estacionamento.persistencia;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Classe utilitária responsável por gerenciar a fábrica de conexões do JPA (EntityManagerFactory).
 */
public class JPAUtil {

    private static final String PERSISTENCE_UNIT_NAME = "EstacionamentoPU";
    private static EntityManagerFactory factory;

    private JPAUtil() {
        // Construtor privado para evitar instanciação
    }

    public static synchronized EntityManagerFactory getFactory() {
        if (factory == null || !factory.isOpen()) {
            factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        }
        return factory;
    }

    public static EntityManager getEntityManager() {
        return getFactory().createEntityManager();
    }

    public static synchronized void closeFactory() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}
