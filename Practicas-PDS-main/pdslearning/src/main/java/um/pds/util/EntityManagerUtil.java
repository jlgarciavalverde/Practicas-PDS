package um.pds.util;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

/**
 * Utilidad para gestionar el EntityManagerFactory.
 * Implementa el patrón Singleton para asegurar una única instancia.
 */
public class EntityManagerUtil {
    private static EntityManagerFactory emf;
    private static final Map<String, String> properties = new HashMap<>();

    private EntityManagerUtil() {
        // Constructor privado para evitar instanciación
    }

    /**
     * Configura una propiedad para el EntityManagerFactory.
     * @param key La clave de la propiedad
     * @param value El valor de la propiedad
     */
    public static synchronized void setProperty(String key, String value) {
        properties.put(key, value);
    }

    /**
     * Obtiene la instancia única del EntityManagerFactory.
     * @return La instancia del EntityManagerFactory
     */
    public static synchronized EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            // Cerrar el EntityManagerFactory existente si está abierto
            if (emf != null && emf.isOpen()) {
                emf.close();
            }
            // Crear una nueva instancia con las propiedades configuradas
            emf = Persistence.createEntityManagerFactory("pdslearning", properties);
        }
        return emf;
    }

    /**
     * Cierra el EntityManagerFactory si está abierto.
     * Este método debe ser llamado al finalizar la aplicación.
     */
    public static synchronized void cerrarEntityManagerFactory() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            emf = null;
            properties.clear();
        }
    }
} 