package um.pds.test;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import um.pds.util.EntityManagerUtil;
import um.pds.util.SessionManager;
import java.util.function.Supplier;

/**
 * Clase base para todas las pruebas que requieren acceso a la base de datos.
 * Proporciona configuración común y utilidades para las pruebas.
 */
public abstract class BaseTest {
    protected static EntityManagerFactory emf;
    protected EntityManager em;

    @BeforeClass
    public static void setUpClass() {
        // Configurar la base de datos en memoria para pruebas
        EntityManagerUtil.setProperty("jakarta.persistence.jdbc.url", "jdbc:sqlite::memory:");
        EntityManagerUtil.setProperty("hibernate.hikari.maximumPoolSize", "5");
        EntityManagerUtil.setProperty("hibernate.hikari.minimumIdle", "2");
        EntityManagerUtil.setProperty("hibernate.hikari.connectionTimeout", "5000");
        EntityManagerUtil.setProperty("hibernate.hikari.idleTimeout", "30000");
        EntityManagerUtil.setProperty("hibernate.hikari.maxLifetime", "60000");
        EntityManagerUtil.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        EntityManagerUtil.setProperty("hibernate.connection.handling_mode", "DELAYED_ACQUISITION_AND_RELEASE_AFTER_TRANSACTION");
        EntityManagerUtil.setProperty("hibernate.jdbc.batch_size", "50");
        EntityManagerUtil.setProperty("hibernate.order_inserts", "true");
        EntityManagerUtil.setProperty("hibernate.order_updates", "true");
        emf = EntityManagerUtil.getEntityManagerFactory();
    }

    @AfterClass
    public static void tearDownClass() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    @Before
    public void setUp() {
        em = SessionManager.getSession(emf);
        // Limpiar la base de datos antes de cada test (orden correcto por claves foráneas)
        SessionManager.executeInTransaction(emf, em -> {
            em.createQuery("DELETE FROM ProgresoUsuario").executeUpdate();
            em.createQuery("DELETE FROM PreguntaVerdaderoFalso").executeUpdate();
            em.createQuery("DELETE FROM PreguntaOpcionMultiple").executeUpdate();
            em.createQuery("DELETE FROM PreguntaFlashcard").executeUpdate();
            em.createQuery("DELETE FROM PreguntaCompletar").executeUpdate();
            em.createQuery("DELETE FROM Pregunta").executeUpdate();
            em.createQuery("DELETE FROM BloqueContenido").executeUpdate();
            em.createQuery("DELETE FROM Curso").executeUpdate();
            em.createQuery("DELETE FROM EstadisticasUsuario").executeUpdate();
            em.createQuery("DELETE FROM Usuario").executeUpdate();
            return null;
        });
    }

    @After
    public void tearDown() {
        SessionManager.closeSession();
    }

    /**
     * Método de utilidad para ejecutar operaciones en una transacción.
     * @param operacion La operación a ejecutar
     */
    protected void ejecutarEnTransaccion(Runnable operacion) {
        SessionManager.executeInTransaction(emf, em -> {
            operacion.run();
            return null;
        });
    }

    /**
     * Método de utilidad para ejecutar operaciones en una transacción y obtener un resultado.
     * @param operacion La operación a ejecutar
     * @return El resultado de la operación
     */
    protected <T> T ejecutarEnTransaccion(Supplier<T> operacion) {
        return SessionManager.executeInTransaction(emf, em -> operacion.get());
    }
} 