package um.pds.dao;

import um.pds.util.EntityManagerUtil;

/**
 * Fábrica para crear instancias de DAOs de usuarios.
 * Proporciona métodos estáticos para obtener instancias del DAO.
 */
public class UsuarioDAOFactory {
    private UsuarioDAOFactory() {
        // Constructor privado para evitar instanciación
    }

    /**
     * Crea una instancia de DAO para usuarios.
     * @return Una instancia de UsuarioDAO
     */
    public static UsuarioDAO crearDAO() {
        return new UsuarioDAOImpl(EntityManagerUtil.getEntityManagerFactory());
    }

    /**
     * Cierra todos los recursos de la base de datos.
     * Este método debe ser llamado al finalizar la aplicación.
     */
    public static void cerrarRecursos() {
        EntityManagerUtil.cerrarEntityManagerFactory();
    }
} 