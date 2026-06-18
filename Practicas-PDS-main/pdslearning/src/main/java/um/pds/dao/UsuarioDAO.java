package um.pds.dao;

import um.pds.model.Usuario;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz para el acceso a datos de usuarios.
 * Define las operaciones CRUD básicas y algunas operaciones específicas.
 */
public interface UsuarioDAO {
    /**
     * Guarda un nuevo usuario en la base de datos.
     * @param usuario El usuario a guardar
     * @return El usuario guardado con su ID asignado
     */
    Usuario guardar(Usuario usuario);

    /**
     * Actualiza un usuario existente en la base de datos.
     * @param usuario El usuario a actualizar
     * @return El usuario actualizado
     * @throws IllegalArgumentException si el usuario no existe
     */
    Usuario actualizar(Usuario usuario);

    /**
     * Elimina un usuario de la base de datos.
     * @param id El ID del usuario a eliminar
     * @return true si se eliminó correctamente, false si no existía
     */
    boolean eliminar(Long id);

    /**
     * Busca un usuario por su ID.
     * @param id El ID del usuario a buscar
     * @return Un Optional con el usuario si existe, vacío si no
     */
    Optional<Usuario> buscarPorId(Long id);

    /**
     * Obtiene todos los usuarios de la base de datos.
     * @return Lista de todos los usuarios
     */
    List<Usuario> buscarTodos();

    /**
     * Busca un usuario por su nombre de usuario.
     * @param nombreUsuario El nombre de usuario a buscar
     * @return Un Optional con el usuario si existe, vacío si no
     */
    Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario);

    /**
     * Busca un usuario por su correo electrónico.
     * @param email El correo electrónico a buscar
     * @return Un Optional con el usuario si existe, vacío si no
     */
    Optional<Usuario> buscarPorEmail(String email);

    /**
     * Busca usuarios por nombre real.
     * @param nombreReal El nombre real o parte del nombre a buscar
     * @return Lista de usuarios que coinciden con el criterio
     */
    List<Usuario> buscarPorNombreReal(String nombreReal);

    /**
     * Busca usuarios premium.
     * @return Lista de usuarios premium
     */
    List<Usuario> buscarPremium();

    /**
     * Busca usuarios que han creado cursos.
     * @return Lista de usuarios que son creadores de cursos
     */
    List<Usuario> buscarCreadores();

    /**
     * Busca usuarios inscritos en un curso específico.
     * @param cursoId El ID del curso
     * @return Lista de usuarios inscritos en el curso
     */
    List<Usuario> buscarInscritosEnCurso(Long cursoId);
} 