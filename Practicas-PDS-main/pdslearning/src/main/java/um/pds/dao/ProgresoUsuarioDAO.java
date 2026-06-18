package um.pds.dao;

import um.pds.model.ProgresoUsuario;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz para el acceso a datos de progreso de usuario.
 * Define las operaciones CRUD básicas y algunas operaciones específicas.
 */
public interface ProgresoUsuarioDAO {
    /**
     * Guarda un nuevo progreso de usuario en la base de datos.
     * @param progreso El progreso a guardar
     * @return El progreso guardado con su ID asignado
     */
    ProgresoUsuario guardar(ProgresoUsuario progreso);

    /**
     * Actualiza un progreso de usuario existente en la base de datos.
     * @param progreso El progreso a actualizar
     * @return El progreso actualizado
     * @throws IllegalArgumentException si el progreso no existe
     */
    ProgresoUsuario actualizar(ProgresoUsuario progreso);

    /**
     * Elimina un progreso de usuario de la base de datos.
     * @param id El ID del progreso a eliminar
     * @return true si se eliminó correctamente, false si no existía
     */
    boolean eliminar(Long id);

    /**
     * Busca un progreso de usuario por su ID.
     * @param id El ID del progreso a buscar
     * @return Un Optional con el progreso si existe, vacío si no
     */
    Optional<ProgresoUsuario> buscarPorId(Long id);

    /**
     * Obtiene todos los progresos de usuario de la base de datos.
     * @return Lista de todos los progresos
     */
    List<ProgresoUsuario> buscarTodos();

    /**
     * Busca el progreso de un usuario en un curso específico.
     * @param usuarioId El ID del usuario
     * @param cursoId El ID del curso
     * @return Un Optional con el progreso si existe, vacío si no
     */
    Optional<ProgresoUsuario> buscarPorUsuarioYCurso(Long usuarioId, Long cursoId);

    /**
     * Obtiene todos los progresos de un usuario específico.
     * @param usuarioId El ID del usuario
     * @return Lista de progresos del usuario
     */
    List<ProgresoUsuario> buscarPorUsuario(Long usuarioId);

    /**
     * Obtiene todos los progresos de un curso específico.
     * @param cursoId El ID del curso
     * @return Lista de progresos del curso
     */
    List<ProgresoUsuario> buscarPorCurso(Long cursoId);

    /**
     * Busca progresos completados de un usuario.
     * @param usuarioId El ID del usuario
     * @return Lista de progresos completados
     */
    List<ProgresoUsuario> buscarCompletadosPorUsuario(Long usuarioId);

    /**
     * Busca progresos no completados de un usuario.
     * @param usuarioId El ID del usuario
     * @return Lista de progresos no completados
     */
    List<ProgresoUsuario> buscarNoCompletadosPorUsuario(Long usuarioId);
} 