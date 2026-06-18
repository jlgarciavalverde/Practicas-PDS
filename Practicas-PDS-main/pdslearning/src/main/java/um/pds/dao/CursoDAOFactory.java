package um.pds.dao;

import um.pds.util.EntityManagerUtil;

/**
 * Fábrica para crear instancias de DAOs de cursos.
 * Proporciona métodos estáticos para obtener instancias del DAO.
 */
public class CursoDAOFactory {
    private CursoDAOFactory() {
        // Constructor privado para evitar instanciación
    }

    /**
     * Crea una instancia de DAO para cursos.
     * @return Una instancia de CursoDAO
     */
    public static CursoDAO crearDAO() {
        return new CursoDAOImpl(EntityManagerUtil.getEntityManagerFactory());
    }

    /**
     * Cierra todos los recursos de la base de datos.
     * Este método debe ser llamado al finalizar la aplicación.
     */
    public static void cerrarRecursos() {
        EntityManagerUtil.cerrarEntityManagerFactory();
    }
} 