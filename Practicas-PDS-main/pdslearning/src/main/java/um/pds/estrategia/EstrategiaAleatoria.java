package um.pds.estrategia;

import um.pds.model.Curso;
import um.pds.model.Pregunta;
import um.pds.model.ProgresoUsuario;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Estrategia de aprendizaje que presenta las preguntas en orden aleatorio.
 * Esta estrategia es útil para evitar que el usuario memorice el orden de las preguntas.
 */
public class EstrategiaAleatoria implements EstrategiaAprendizaje {
    private List<Pregunta> todasLasPreguntas = new ArrayList<>();
    private List<Pregunta> preguntasDisponibles = new ArrayList<>();
    private Random random;

    public EstrategiaAleatoria() {
        this.random = new Random();
    }

    @Override
    public String getNombre() {
        return "Aleatoria";
    }

    @Override
    public String getDescripcion() {
        return "Las preguntas se presentan en orden aleatorio para evitar la memorización del orden.";
    }

    @Override
    public void inicializar(Curso curso, ProgresoUsuario progreso) {
        this.todasLasPreguntas = curso.getBloques().stream()
                .flatMap(bloque -> bloque.getPreguntas().stream())
                .collect(Collectors.toList());

        // Filtrar solo las preguntas no respondidas
        this.preguntasDisponibles = todasLasPreguntas.stream()
                .filter(p -> progreso == null || !progreso.isPreguntaRespondida(p))
                .collect(Collectors.toList());

        // Mezclar las preguntas disponibles
        Collections.shuffle(preguntasDisponibles, random);
    }

    @Override
    public Pregunta obtenerSiguientePregunta() {
        if (preguntasDisponibles.isEmpty()) {
            return null;
        }
        return preguntasDisponibles.get(0);
    }

    @Override
    public void preguntaRespondida(Pregunta pregunta, boolean correcta) {
        // Remover la pregunta respondida de la lista de disponibles
        preguntasDisponibles.remove(pregunta);
    }

    @Override
    public boolean haFinalizado(ProgresoUsuario progreso) {
        if (todasLasPreguntas.isEmpty()) {
            return true;
        }
        // Finaliza cuando no hay más preguntas disponibles
        return preguntasDisponibles.isEmpty();
    }
} 