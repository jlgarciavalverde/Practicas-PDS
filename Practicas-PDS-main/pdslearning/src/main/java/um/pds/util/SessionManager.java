package um.pds.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Utilidad para gestionar sesiones y transacciones de JPA.
 * Implementa el patrón ThreadLocal para asegurar que cada hilo tenga su propia sesión.
 */
public class SessionManager {
    private static final ThreadLocal<EntityManager> sessionHolder = new ThreadLocal<>();
    private static final ThreadLocal<Integer> transactionCounter = new ThreadLocal<>();

    private SessionManager() {
        // Constructor privado para evitar instanciación
    }

    /**
     * Obtiene la sesión actual del hilo.
     * Si no existe, crea una nueva.
     * @param emf El EntityManagerFactory
     * @return La sesión actual
     */
    public static EntityManager getSession(EntityManagerFactory emf) {
        EntityManager em = sessionHolder.get();
        if (em == null || !em.isOpen()) {
            em = emf.createEntityManager();
            sessionHolder.set(em);
            transactionCounter.set(0);
        }
        return em;
    }

    /**
     * Cierra la sesión actual del hilo.
     */
    public static void closeSession() {
        EntityManager em = sessionHolder.get();
        if (em != null) {
            try {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
            } catch (Exception e) {
                // Log the error but don't throw it
                System.err.println("Error al cerrar la sesión: " + e.getMessage());
            } finally {
                if (em.isOpen()) {
                    em.close();
                }
                sessionHolder.remove();
                transactionCounter.remove();
            }
        }
    }

    /**
     * Ejecuta una operación dentro de una transacción.
     * @param emf El EntityManagerFactory
     * @param operation La operación a ejecutar
     * @return El resultado de la operación
     */
    public static <T> T executeInTransaction(EntityManagerFactory emf, Function<EntityManager, T> operation) {
        EntityManager em = getSession(emf);
        EntityTransaction tx = em.getTransaction();
        boolean isNewTransaction = false;

        try {
            if (!tx.isActive()) {
                tx.begin();
                isNewTransaction = true;
            }

            T result = operation.apply(em);

            if (isNewTransaction) {
                try {
                    tx.commit();
                } catch (Exception e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    throw e;
                }
            }
            return result;
        } catch (Exception e) {
            if (isNewTransaction && tx.isActive()) {
                try {
                    tx.rollback();
                } catch (Exception rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw e;
        }
    }

    /**
     * Ejecuta una operación que no devuelve resultado dentro de una transacción.
     * @param emf El EntityManagerFactory
     * @param operation La operación a ejecutar
     */
    public static void executeInTransaction(EntityManagerFactory emf, Supplier<Void> operation) {
        executeInTransaction(emf, em -> {
            operation.get();
            return null;
        });
    }
} 