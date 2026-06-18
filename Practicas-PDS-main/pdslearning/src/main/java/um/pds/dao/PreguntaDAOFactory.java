package um.pds.dao;

import um.pds.util.EntityManagerUtil;

/**
 * Fábrica para crear instancias de DAOs de preguntas.
 * Proporciona métodos estáticos para obtener diferentes tipos de DAOs.
 */
public class PreguntaDAOFactory {
    private PreguntaDAOFactory() {
        // Constructor privado para evitar instanciación
    }

    /**
     * Crea una instancia de DAO para preguntas de tipo Verdadero/Falso.
     * @return Una instancia de PreguntaDAO para preguntas Verdadero/Falso
     */
    public static PreguntaDAO crearDAO() {
        return new PreguntaDAOImpl(EntityManagerUtil.getEntityManagerFactory()) {
            // Implementación específica si es necesaria
        };
    }

    /**
     * Cierra todos los recursos de la base de datos.
     * Este método debe ser llamado al finalizar la aplicación.
     */
    public static void cerrarRecursos() {
        EntityManagerUtil.cerrarEntityManagerFactory();
    }
} 