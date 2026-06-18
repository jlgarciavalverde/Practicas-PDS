package um.pds.estrategia;

import um.pds.model.Curso;
import um.pds.model.Pregunta;
import um.pds.model.ProgresoUsuario;

/**
 * Interfaz que define la estrategia para seleccionar la siguiente pregunta en un curso.
 * Una estrategia de aprendizaje determina el orden en que se presentan las preguntas
 * y cuándo se considera que un curso ha sido completado.
 */
public interface EstrategiaAprendizaje {

    /**
     * Obtiene el nombre de la estrategia.
     * @return El nombre para mostrar en la interfaz.
     */
    String getNombre();

    /**
     * Inicializa la estrategia con los datos del curso y el progreso del usuario.
     * Este método se llama antes de empezar una sesión de estudio.
     * @param curso El curso que se va a estudiar.
     * @param progreso El progreso actual del usuario en ese curso.
     */
    void inicializar(Curso curso, ProgresoUsuario progreso);

    /**
     * Obtiene la siguiente pregunta a mostrar según la lógica de la estrategia.
     * @return La siguiente pregunta, o null si la estrategia decide no mostrar más preguntas.
     */
    Pregunta obtenerSiguientePregunta();

    /**
     * Informa a la estrategia que una pregunta ha sido respondida, para que pueda
     * actualizar su estado interno.
     * @param pregunta La pregunta que fue respondida.
     * @param correcta true si la respuesta fue correcta, false en caso contrario.
     */
    void preguntaRespondida(Pregunta pregunta, boolean correcta);

    /**
     * Indica si la estrategia considera que el curso ha finalizado.
     * @param progreso El progreso del usuario a verificar.
     * @return true si el curso se considera finalizado, false en caso contrario.
     */
    boolean haFinalizado(ProgresoUsuario progreso);
    
    /**
     * Obtiene una descripción de cómo funciona la estrategia.
     * @return La descripción.
     */
    String getDescripcion();
} 