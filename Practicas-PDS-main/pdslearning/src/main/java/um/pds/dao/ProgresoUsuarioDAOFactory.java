package um.pds.dao;

import um.pds.util.EntityManagerUtil;

/**
 * Factory para crear instancias de ProgresoUsuarioDAO.
 */
public class ProgresoUsuarioDAOFactory {
    private static ProgresoUsuarioDAO instance;

    /**
     * Crea o devuelve una instancia única de ProgresoUsuarioDAO.
     * @return Una instancia de ProgresoUsuarioDAO
     */
    public static ProgresoUsuarioDAO crearDAO() {
        if (instance == null) {
            instance = new ProgresoUsuarioDAOImpl(EntityManagerUtil.getEntityManagerFactory());
        }
        return instance;
    }

    /**
     * Método para testing que permite inyectar un mock del DAO.
     * @param dao El DAO a usar para testing
     */
    public static void setDAO(ProgresoUsuarioDAO dao) {
        instance = dao;
    }
} 