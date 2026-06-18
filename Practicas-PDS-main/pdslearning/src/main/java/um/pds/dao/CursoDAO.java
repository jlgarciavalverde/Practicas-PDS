package um.pds.dao;

import um.pds.model.Curso;
import um.pds.model.Dificultad;
import um.pds.model.ProgresoUsuario;
import java.util.List;
import java.util.Optional;


/**
 * Interfaz para el acceso a datos de cursos.
 * Define las operaciones CRUD básicas y algunas operaciones específicas.
 */
public interface CursoDAO {
    /**
     * Guarda un nuevo curso en la base de datos.
     * @param curso El curso a guardar
     * @return El curso guardado con su ID asignado
     */
    Curso guardar(Curso curso);

    /**
     * Actualiza un curso existente en la base de datos.
     * @param curso El curso a actualizar
     * @return El curso actualizado
     * @throws IllegalArgumentException si el curso no existe
     */
    Curso actualizar(Curso curso);

    /**
     * Elimina un curso de la base de datos.
     * @param id El ID del curso a eliminar
     * @return true si se eliminó correctamente, false si no existía
     */
    boolean eliminar(Long id);

    /**
     * Busca un curso por su ID.
     * @param id El ID del curso a buscar
     * @return Un Optional con el curso si existe, vacío si no
     */
    Optional<Curso> buscarPorId(Long id);

    /**
     * Busca un curso por su ID, cargando también sus bloques y preguntas de manera eager.
     * @param id El ID del curso a buscar
     * @return Un Optional con el curso si se encuentra, o vacío si no existe
     */
    Optional<Curso> buscarPorIdConPreguntas(Long id);

    /**
     * Busca un curso por su ID, cargando también sus usuarios inscritos de manera eager.
     * @param id El ID del curso a buscar
     * @return Un Optional con el curso si se encuentra, o vacío si no existe
     */
    Optional<Curso> buscarPorIdConUsuariosInscritos(Long id);

    /**
     * Obtiene todos los cursos de la base de datos.
     * @return Lista de todos los cursos
     */
    List<Curso> buscarTodos();

    /**
     * Busca cursos por título.
     * @param titulo El título o parte del título a buscar
     * @return Lista de cursos que coinciden con el criterio
     */
    List<Curso> buscarPorTitulo(String titulo);

    /**
     * Busca cursos por categoría.
     * @param categoria La categoría a buscar
     * @return Lista de cursos que coinciden con la categoría
     */
    List<Curso> buscarPorCategoria(String categoria);

    /**
     * Busca cursos por nivel de dificultad.
     * @param dificultad El nivel de dificultad a buscar
     * @return Lista de cursos que coinciden con la dificultad
     */
    List<Curso> buscarPorDificultad(Dificultad dificultad);

    /**
     * Busca cursos que contengan un bloque de contenido específico.
     * @param bloqueId El ID del bloque de contenido a buscar
     * @return Lista de cursos que contienen el bloque especificado
     */
    List<Curso> buscarPorBloqueContenido(Long bloqueId);

    public void actualizarProgreso(ProgresoUsuario progreso);
} 