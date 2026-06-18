package um.pds.dao;

import um.pds.model.Pregunta;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz base para el acceso a datos de preguntas.
 * Define las operaciones CRUD básicas y algunas operaciones específicas.
 */
public interface PreguntaDAO {
    /**
     * Guarda una nueva pregunta en la base de datos.
     * @param pregunta La pregunta a guardar
     * @return La pregunta guardada con su ID asignado
     */
    Pregunta guardar(Pregunta pregunta);

    /**
     * Actualiza una pregunta existente en la base de datos.
     * @param pregunta La pregunta a actualizar
     * @return La pregunta actualizada
     * @throws IllegalArgumentException si la pregunta no existe
     */
    Pregunta actualizar(Pregunta pregunta);

    /**
     * Elimina una pregunta de la base de datos.
     * @param id El ID de la pregunta a eliminar
     * @return true si se eliminó correctamente, false si no existía
     */
    boolean eliminar(Long id);

    /**
     * Busca una pregunta por su ID.
     * @param id El ID de la pregunta a buscar
     * @return Un Optional con la pregunta si existe, vacío si no
     */
    Optional<Pregunta> buscarPorId(Long id);

    /**
     * Obtiene todas las preguntas de la base de datos.
     * @return Lista de todas las preguntas
     */
    List<Pregunta> buscarTodas();

    /**
     * Busca preguntas por tipo.
     * @param tipoPregunta El tipo de pregunta a buscar
     * @return Lista de preguntas del tipo especificado
     */
    List<Pregunta> buscarPorTipo(String tipoPregunta);

    /**
     * Busca preguntas cuyo enunciado contenga el texto especificado.
     * @param texto El texto a buscar en el enunciado
     * @return Lista de preguntas que coinciden con el criterio
     */
    List<Pregunta> buscarPorEnunciado(String texto);
} 