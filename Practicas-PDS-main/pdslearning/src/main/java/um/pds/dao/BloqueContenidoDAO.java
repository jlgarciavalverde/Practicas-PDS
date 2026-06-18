package um.pds.dao;

import um.pds.model.BloqueContenido;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz para el acceso a datos de bloques de contenido.
 * Define las operaciones CRUD básicas y algunas operaciones específicas.
 */
public interface BloqueContenidoDAO {
    /**
     * Guarda un nuevo bloque de contenido en la base de datos.
     * @param bloque El bloque de contenido a guardar
     * @return El bloque guardado con su ID asignado
     */
    BloqueContenido guardar(BloqueContenido bloque);

    /**
     * Actualiza un bloque de contenido existente en la base de datos.
     * @param bloque El bloque de contenido a actualizar
     * @return El bloque actualizado
     * @throws IllegalArgumentException si el bloque no existe
     */
    BloqueContenido actualizar(BloqueContenido bloque);

    /**
     * Elimina un bloque de contenido de la base de datos.
     * @param id El ID del bloque a eliminar
     * @return true si se eliminó correctamente, false si no existía
     */
    boolean eliminar(Long id);

    /**
     * Busca un bloque de contenido por su ID.
     * @param id El ID del bloque a buscar
     * @return Un Optional con el bloque si existe, vacío si no
     */
    Optional<BloqueContenido> buscarPorId(Long id);

    /**
     * Obtiene todos los bloques de contenido de la base de datos.
     * @return Lista de todos los bloques de contenido
     */
    List<BloqueContenido> buscarTodos();

    /**
     * Busca bloques de contenido por título.
     * @param titulo El título o parte del título a buscar
     * @return Lista de bloques que coinciden con el criterio
     */
    List<BloqueContenido> buscarPorTitulo(String titulo);

    /**
     * Busca bloques de contenido por descripción.
     * @param descripcion La descripción o parte de la descripción a buscar
     * @return Lista de bloques que coinciden con el criterio
     */
    List<BloqueContenido> buscarPorDescripcion(String descripcion);
} 