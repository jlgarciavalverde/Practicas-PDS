package um.pds.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "progreso_usuario", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"usuario_id", "curso_id"})
       })
public class ProgresoUsuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    @Column(name = "ultimo_bloque_completado")
    private Long ultimoBloqueCompletado;

    @Column(name = "ultima_pregunta_completada")
    private Long ultimaPreguntaCompletada;

    @Column(name = "fecha_ultimo_acceso", nullable = false)
    private LocalDateTime fechaUltimoAcceso;

    @Column(name = "tiempo_total_estudio_minutos", nullable = false)
    private int tiempoTotalEstudioMinutos = 0;

    @Column(name = "completado", nullable = false)
    private boolean completado = false;

    @Column(name = "fecha_completado")
    private LocalDateTime fechaCompletado;

    @ElementCollection
    @CollectionTable(name = "progreso_bloques", 
        joinColumns = @JoinColumn(name = "progreso_id"))
    @MapKeyJoinColumn(name = "bloque_id")
    @Column(name = "completado")
    private Map<BloqueContenido, Boolean> bloquesCompletados = new HashMap<>();

    @ElementCollection
    @CollectionTable(name = "progreso_preguntas", 
        joinColumns = @JoinColumn(name = "progreso_id"))
    @MapKeyJoinColumn(name = "pregunta_id")
    @Column(name = "respondida_correctamente")
    private Map<Pregunta, Boolean> preguntasRespondidas = new HashMap<>();

    @ElementCollection
    @CollectionTable(name = "progreso_respuestas_usuario", joinColumns = @JoinColumn(name = "progreso_id"))
    @MapKeyJoinColumn(name = "pregunta_id")
    @Column(name = "respuesta_usuario")
    private Map<Pregunta, String> respuestasUsuario = new HashMap<>();

    // Constructor
    public ProgresoUsuario() {
        this.fechaUltimoAcceso = LocalDateTime.now();
    }

    public ProgresoUsuario(Usuario usuario, Curso curso) {
        this.usuario = usuario;
        this.curso = curso;
        this.fechaUltimoAcceso = LocalDateTime.now();
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }
        this.usuario = usuario;
    }

    public Curso getCurso() {
        return curso;
    }

    public void setCurso(Curso curso) {
        if (curso == null) {
            throw new IllegalArgumentException("El curso no puede ser nulo");
        }
        this.curso = curso;
    }

    public Long getUltimoBloqueCompletado() {
        return ultimoBloqueCompletado;
    }

    public void setUltimoBloqueCompletado(Long ultimoBloqueCompletado) {
        this.ultimoBloqueCompletado = ultimoBloqueCompletado;
    }

    public Long getUltimaPreguntaCompletada() {
        return ultimaPreguntaCompletada;
    }

    public void setUltimaPreguntaCompletada(Long ultimaPreguntaCompletada) {
        this.ultimaPreguntaCompletada = ultimaPreguntaCompletada;
    }

    public LocalDateTime getFechaUltimoAcceso() {
        return fechaUltimoAcceso;
    }

    public void setFechaUltimoAcceso(LocalDateTime fechaUltimoAcceso) {
        if (fechaUltimoAcceso == null) {
            throw new IllegalArgumentException("La fecha de último acceso no puede ser nula");
        }
        this.fechaUltimoAcceso = fechaUltimoAcceso;
    }

    public int getTiempoTotalEstudioMinutos() {
        return tiempoTotalEstudioMinutos;
    }

    public void setTiempoTotalEstudioMinutos(int tiempoTotalEstudioMinutos) {
        if (tiempoTotalEstudioMinutos < 0) {
            throw new IllegalArgumentException("El tiempo de estudio no puede ser negativo");
        }
        this.tiempoTotalEstudioMinutos = tiempoTotalEstudioMinutos;
    }

    public boolean isCompletado() {
        return completado;
    }

    public void setCompletado(boolean completado) {
        this.completado = completado;
        if (completado && this.fechaCompletado == null) {
            this.fechaCompletado = LocalDateTime.now();
        }
    }

    public LocalDateTime getFechaCompletado() {
        return fechaCompletado;
    }

    public void setFechaCompletado(LocalDateTime fechaCompletado) {
        this.fechaCompletado = fechaCompletado;
    }

    public Map<BloqueContenido, Boolean> getBloquesCompletados() {
        return bloquesCompletados;
    }

    public void setBloquesCompletados(Map<BloqueContenido, Boolean> bloquesCompletados) {
        this.bloquesCompletados = bloquesCompletados;
    }

    public Map<Pregunta, Boolean> getPreguntasRespondidas() {
        return preguntasRespondidas;
    }

    public void setPreguntasRespondidas(Map<Pregunta, Boolean> preguntasRespondidas) {
        this.preguntasRespondidas = preguntasRespondidas;
    }

    public Map<Pregunta, String> getRespuestasUsuario() {
        return respuestasUsuario;
    }

    public void setRespuestasUsuario(Map<Pregunta, String> respuestasUsuario) {
        this.respuestasUsuario = respuestasUsuario;
    }

    // Métodos de negocio
    public void marcarBloqueCompletado(BloqueContenido bloque) {
        if (bloque == null) {
            throw new IllegalArgumentException("El bloque no puede ser nulo");
        }
        if (!curso.getBloques().contains(bloque)) {
            throw new IllegalArgumentException("El bloque no pertenece al curso");
        }
        bloquesCompletados.put(bloque, true);
        ultimoBloqueCompletado = bloque.getId();
        actualizarEstadoCompletado();
    }

    public void marcarPreguntaRespondida(Pregunta pregunta, boolean correcta) {
        if (pregunta == null) {
            throw new IllegalArgumentException("La pregunta no puede ser nula");
        }
        // Verificar si la pregunta pertenece a algún bloque del curso
        boolean preguntaPerteneceAlCurso = curso.getBloques().stream()
            .anyMatch(bloque -> bloque.getPreguntas().contains(pregunta));
        if (!preguntaPerteneceAlCurso) {
            throw new IllegalArgumentException("La pregunta no pertenece al curso");
        }
        
        // Solo actualizar si la pregunta no ha sido respondida o si la respuesta es diferente
        Boolean respuestaAnterior = preguntasRespondidas.get(pregunta);
        if (respuestaAnterior == null || !respuestaAnterior.equals(correcta)) {
            preguntasRespondidas.put(pregunta, correcta);
            ultimaPreguntaCompletada = pregunta.getId();
            
            // Verificar si el bloque al que pertenece la pregunta está completado
            verificarYMarcarBloqueCompletado(pregunta);
            
            // Actualizar estadísticas globales del usuario solo si es una nueva respuesta
            if (respuestaAnterior == null && usuario != null && usuario.getEstadisticas() != null) {
                if (correcta) {
                    usuario.registrarRespuestaCorrecta(pregunta);
                } else {
                    usuario.registrarRespuestaIncorrecta();
                }
            }
        }
    }

    private void verificarYMarcarBloqueCompletado(Pregunta pregunta) {
        // Encontrar el bloque al que pertenece la pregunta
        for (BloqueContenido bloque : curso.getBloques()) {
            if (bloque.getPreguntas().contains(pregunta)) {
                // Verificar si todas las preguntas del bloque han sido respondidas
                boolean todasRespondidas = bloque.getPreguntas().stream()
                    .allMatch(p -> preguntasRespondidas.containsKey(p));
                
                if (todasRespondidas && !isBloqueCompletado(bloque)) {
                    marcarBloqueCompletado(bloque);
                }
                break;
            }
        }
    }

    public void actualizarTiempoEstudio(int minutos) {
        if (minutos < 0) {
            throw new IllegalArgumentException("El tiempo de estudio no puede ser negativo");
        }
        this.tiempoTotalEstudioMinutos += minutos;
        this.fechaUltimoAcceso = LocalDateTime.now();
    }

    private void actualizarEstadoCompletado() {
        // Un curso se considera completado cuando todos sus bloques están completados
        boolean todosBloquesCompletados = curso.getBloques().stream()
            .allMatch(bloque -> bloquesCompletados.getOrDefault(bloque, false));
        
        if (todosBloquesCompletados && !completado) {
            setCompletado(true);
            // Actualizar estadísticas del usuario
            if (usuario != null && usuario.getEstadisticas() != null) {
                usuario.getEstadisticas().registrarCursoCompletado(curso);
            }
        }
    }

    public double getPorcentajeCompletado() {
        if (curso == null) {
            return 0.0;
        }
        
        // Calcular el total de preguntas en el curso
        int totalPreguntas = curso.getBloques().stream()
            .mapToInt(bloque -> bloque.getPreguntas().size())
            .sum();
        
        if (totalPreguntas == 0) {
            return 0.0;
        }
        
        // Calcular el porcentaje basado en preguntas respondidas
        int preguntasRespondidas = this.preguntasRespondidas.size();
        return (double) preguntasRespondidas / totalPreguntas * 100;
    }

    public boolean isBloqueCompletado(BloqueContenido bloque) {
        return bloquesCompletados.getOrDefault(bloque, false);
    }

    public boolean isPreguntaRespondida(Pregunta pregunta) {
        return preguntasRespondidas.containsKey(pregunta);
    }

    public boolean isPreguntaCorrecta(Pregunta pregunta) {
        return preguntasRespondidas.getOrDefault(pregunta, false);
    }

    public void guardarRespuestaUsuario(Pregunta pregunta, Object respuesta) {
        respuestasUsuario.put(pregunta, respuesta != null ? respuesta.toString() : null);
    }

    public String getRespuestaUsuario(Pregunta pregunta) {
        return respuestasUsuario.get(pregunta);
    }

    public boolean estaCompletado() {
        if (curso == null) return false;
        int totalPreguntas = curso.getBloques().stream()
            .mapToInt(bloque -> bloque.getPreguntas().size())
            .sum();
        return preguntasRespondidas.size() >= totalPreguntas;
    }
} 