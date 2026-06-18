package um.pds.dao;

import um.pds.util.EntityManagerUtil;

/**
 * Fábrica para crear instancias de DAOs de bloques de contenido.
 * Proporciona métodos estáticos para obtener instancias del DAO.
 */
public class BloqueContenidoDAOFactory {
    private BloqueContenidoDAOFactory() {
        // Constructor privado para evitar instanciación
    }

    /**
     * Crea una instancia de DAO para bloques de contenido.
     * @return Una instancia de BloqueContenidoDAO
     */
    public static BloqueContenidoDAO crearDAO() {
        return new BloqueContenidoDAOImpl(EntityManagerUtil.getEntityManagerFactory());
    }

    /**
     * Cierra todos los recursos de la base de datos.
     * Este método debe ser llamado al finalizar la aplicación.
     */
    public static void cerrarRecursos() {
        EntityManagerUtil.cerrarEntityManagerFactory();
    }
} 