package um.pds.estrategia;

import um.pds.model.Curso;
import um.pds.model.Pregunta;
import um.pds.model.ProgresoUsuario;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Estrategia de aprendizaje basada en repetición espaciada.
 * Las preguntas se repiten con intervalos crecientes basados en el rendimiento del usuario.
 */
public class EstrategiaRepeticionEspaciada implements EstrategiaAprendizaje {
    private List<Pregunta> todasLasPreguntas = new ArrayList<>();
    private Map<Pregunta, Integer> contadoresPregunta = new HashMap<>();
    private Map<Pregunta, LocalDateTime> proximaRepeticion = new HashMap<>();
    private List<Pregunta> preguntasDisponibles = new ArrayList<>();

    @Override
    public String getNombre() {
        return "Repetición Espaciada";
    }

    @Override
    public String getDescripcion() {
        return "Las preguntas se repiten con intervalos crecientes basados en tu rendimiento.";
    }

    @Override
    public void inicializar(Curso curso, ProgresoUsuario progreso) {
        this.todasLasPreguntas = curso.getBloques().stream()
                .flatMap(bloque -> bloque.getPreguntas().stream())
                .collect(Collectors.toList());

        // Inicializar contadores y fechas de próxima repetición
        LocalDateTime ahora = LocalDateTime.now();
        for (Pregunta pregunta : todasLasPreguntas) {
            contadoresPregunta.put(pregunta, 0);
            proximaRepeticion.put(pregunta, ahora);
        }

        // Si hay progreso previo, cargar el estado
        if (progreso != null) {
            for (Pregunta pregunta : todasLasPreguntas) {
                if (progreso.isPreguntaRespondida(pregunta)) {
                    // Incrementar contador basado en si fue correcta o no
                    boolean correcta = progreso.isPreguntaCorrecta(pregunta);
                    actualizarContador(pregunta, correcta);
                }
            }
        }

        actualizarPreguntasDisponibles();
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
        actualizarContador(pregunta, correcta);
        actualizarPreguntasDisponibles();
    }

    @Override
    public boolean haFinalizado(ProgresoUsuario progreso) {
        if (todasLasPreguntas.isEmpty()) {
            return true;
        }
        
        // En repetición espaciada, el curso finaliza cuando no hay preguntas disponibles
        // (todas las preguntas han sido respondidas correctamente y no están listas para repetición)
        return preguntasDisponibles.isEmpty();
    }

    private void actualizarContador(Pregunta pregunta, boolean correcta) {
        int contadorActual = contadoresPregunta.getOrDefault(pregunta, 0);
        
        if (correcta) {
            // Incrementar el contador (más repeticiones correctas = mayor intervalo)
            contadorActual++;
        } else {
            // Resetear el contador si la respuesta fue incorrecta
            contadorActual = 0;
        }
        
        contadoresPregunta.put(pregunta, contadorActual);
        
        // Calcular próxima repetición basada en el contador
        LocalDateTime ahora = LocalDateTime.now();
        int diasIntervalo = calcularIntervalo(contadorActual);
        proximaRepeticion.put(pregunta, ahora.plusDays(diasIntervalo));
    }

    private int calcularIntervalo(int contador) {
        // Intervalo exponencial: 1, 2, 4, 8, 16, 32 días...
        if (contador == 0) return 0; // Repetir inmediatamente
        if (contador == 1) return 1; // 1 día
        if (contador == 2) return 2; // 2 días
        if (contador == 3) return 4; // 4 días
        if (contador == 4) return 8; // 8 días
        if (contador == 5) return 16; // 16 días
        return 32; // Máximo 32 días
    }

    private void actualizarPreguntasDisponibles() {
        LocalDateTime ahora = LocalDateTime.now();
        
        this.preguntasDisponibles = todasLasPreguntas.stream()
                .filter(pregunta -> {
                    LocalDateTime proxima = proximaRepeticion.get(pregunta);
                    return proxima != null && !ahora.isBefore(proxima);
                })
                .collect(Collectors.toList());
    }
} 