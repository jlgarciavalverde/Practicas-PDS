package um.pds.estrategia;

import um.pds.model.Curso;
import um.pds.model.Pregunta;
import um.pds.model.ProgresoUsuario;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Estrategia de aprendizaje que presenta las preguntas en el orden predeterminado.
 * Las preguntas se muestran una tras otra, siguiendo el orden en que fueron agregadas al curso.
 */
public class EstrategiaSecuencial implements EstrategiaAprendizaje {
    private List<Pregunta> todasLasPreguntas = Collections.emptyList();
    private int indiceActual = 0;
    
    @Override
    public String getNombre() {
        return "Secuencial";
    }
    
    @Override
    public String getDescripcion() {
        return "Las preguntas se presentan en el orden en que fueron creadas.";
    }
    
    @Override
    public void inicializar(Curso curso, ProgresoUsuario progreso) {
        this.todasLasPreguntas = curso.getBloques().stream()
                .flatMap(bloque -> bloque.getPreguntas().stream())
                .collect(Collectors.toList());
        
        this.indiceActual = 0;
        
        // Si hay progreso previo, avanzar el índice hasta la primera pregunta no respondida
        if (progreso != null) {
            for (Pregunta p : todasLasPreguntas) {
                if (progreso.isPreguntaRespondida(p)) {
                    this.indiceActual++;
                } else {
                    break; // Encontramos la primera pregunta no respondida
                }
            }
        }
        
        System.out.println("[DEBUG] EstrategiaSecuencial inicializada - Total preguntas: " + todasLasPreguntas.size() + 
                          ", Índice actual: " + indiceActual + 
                          ", Preguntas respondidas: " + (progreso != null ? progreso.getPreguntasRespondidas().size() : 0));
    }
    
    @Override
    public Pregunta obtenerSiguientePregunta() {
        if (indiceActual < todasLasPreguntas.size()) {
            Pregunta siguiente = todasLasPreguntas.get(indiceActual);
            System.out.println("[DEBUG] EstrategiaSecuencial - Siguiente pregunta: " + siguiente.getEnunciado().substring(0, Math.min(50, siguiente.getEnunciado().length())) + "...");
            return siguiente;
        }
        System.out.println("[DEBUG] EstrategiaSecuencial - No hay más preguntas disponibles");
        return null;
    }
    
    @Override
    public void preguntaRespondida(Pregunta pregunta, boolean correcta) {
        // Solo avanzar si la pregunta respondida es la actual
        if (indiceActual < todasLasPreguntas.size() && todasLasPreguntas.get(indiceActual).equals(pregunta)) {
            indiceActual++;
            System.out.println("[DEBUG] EstrategiaSecuencial - Pregunta respondida, índice avanzado a: " + indiceActual);
        } else {
            System.out.println("[DEBUG] EstrategiaSecuencial - Pregunta respondida pero no era la actual, índice: " + indiceActual);
        }
    }
    
    @Override
    public boolean haFinalizado(ProgresoUsuario progreso) {
        if (todasLasPreguntas.isEmpty()) {
            return true; // Si no hay preguntas, se considera finalizado.
        }
        // Finaliza si hemos llegado al final de la lista de preguntas
        return indiceActual >= todasLasPreguntas.size();
    }
} 