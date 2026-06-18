package um.pds.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Representa las estadísticas globales de un usuario en el sistema.
 * Mantiene un registro de su progreso, incluyendo respuestas correctas,
 * cursos completados, tiempo de estudio y rachas.
 */
@Entity
@Table(name = "estadisticas_usuario")
public class EstadisticasUsuario {
    @Id
    @Column(name = "usuario_id")
    private Long id;

    @OneToOne(optional = false)
    @MapsId
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "total_respuestas_correctas", nullable = false)
    private int totalRespuestasCorrectas = 0;

    @Column(name = "total_respuestas_incorrectas", nullable = false)
    private int totalRespuestasIncorrectas = 0;

    @Column(name = "total_cursos_completados", nullable = false)
    private int totalCursosCompletados = 0;

    @Column(name = "total_cursos_creados", nullable = false)
    private int totalCursosCreados = 0;

    @Column(name = "total_tiempo_estudio_minutos", nullable = false)
    private int totalTiempoEstudioMinutos = 0;

    @Column(name = "racha_actual", nullable = false)
    private int rachaActual = 0;

    @Column(name = "racha_maxima", nullable = false)
    private int rachaMaxima = 0;

    @Column(name = "ultima_fecha_estudio")
    private LocalDate ultimaFechaEstudio;

    @ElementCollection
    @CollectionTable(name = "tiempo_estudio_por_dia", 
        joinColumns = @JoinColumn(name = "estadisticas_id"))
    @MapKeyColumn(name = "fecha")
    @MapKeyTemporal(TemporalType.DATE)
    @Column(name = "minutos")
    private Map<LocalDate, Integer> tiempoEstudioPorDia = new HashMap<>();

    @ElementCollection
    @CollectionTable(name = "cursos_completados", 
        joinColumns = @JoinColumn(name = "estadisticas_id"))
    @MapKeyJoinColumn(name = "curso_id")
    @Column(name = "completado")
    private Map<Curso, Boolean> cursosCompletadosMap = new HashMap<>();

    @ElementCollection
    @CollectionTable(name = "preguntas_acertadas_por_categoria", 
        joinColumns = @JoinColumn(name = "estadisticas_id"))
    @MapKeyColumn(name = "categoria")
    @Column(name = "cantidad")
    private Map<String, Integer> preguntasAcertadasPorCategoria = new HashMap<>();

    private transient long tiempoEstudioTemporalSegundos = -1; // -1 indica que no hay valor temporal

    // Constructor
    public EstadisticasUsuario() {
        // Los valores ya están inicializados en la declaración de los campos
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
        this.id = usuario.getId();
    }

    public int getTotalRespuestasCorrectas() {
        return totalRespuestasCorrectas;
    }

    public int getTotalRespuestasIncorrectas() {
        return totalRespuestasIncorrectas;
    }

    public int getTotalCursosCompletados() {
        return totalCursosCompletados;
    }

    public int getTotalCursosCreados() {
        return totalCursosCreados;
    }

    public int getTotalTiempoEstudioMinutos() {
        return totalTiempoEstudioMinutos;
    }

    public int getRachaActual() {
        return rachaActual;
    }

    public int getRachaMaxima() {
        return rachaMaxima;
    }

    public LocalDate getUltimaFechaEstudio() {
        return ultimaFechaEstudio;
    }

    public Map<LocalDate, Integer> getTiempoEstudioPorDia() {
        return new HashMap<>(tiempoEstudioPorDia);
    }

    public Map<Curso, Boolean> getCursosCompletadosMap() {
        return new HashMap<>(cursosCompletadosMap);
    }

    public Map<String, Integer> getPreguntasAcertadasPorCategoria() {
        return new HashMap<>(preguntasAcertadasPorCategoria);
    }

    // Métodos de negocio
    /**
     * Registra una respuesta correcta y actualiza las estadísticas.
     * @param pregunta La pregunta respondida correctamente
     */
    public void registrarRespuestaCorrecta(Pregunta pregunta) {
        totalRespuestasCorrectas++;
        
        // Actualizar estadísticas por categoría
        if (pregunta instanceof PreguntaVerdaderoFalso) {
            String categoria = pregunta.getEnunciado().split(" ")[0]; // Simplificado, podría mejorarse
            preguntasAcertadasPorCategoria.merge(categoria, 1, Integer::sum);
        }
    }

    /**
     * Registra una respuesta incorrecta.
     */
    public void registrarRespuestaIncorrecta() {
        totalRespuestasIncorrectas++;
    }

    /**
     * Registra el tiempo de estudio para un día específico.
     * @param fecha La fecha del estudio
     * @param minutos Los minutos estudiados
     */
    public void registrarTiempoEstudio(LocalDate fecha, int minutos) {
        if (minutos < 0) {
            throw new IllegalArgumentException("Los minutos no pueden ser negativos");
        }
        
        tiempoEstudioPorDia.merge(fecha, minutos, Integer::sum);
        totalTiempoEstudioMinutos += minutos;
        
        // Actualizar racha
        actualizarRacha(fecha);
    }

    /**
     * Registra un curso como completado.
     * @param curso El curso completado
     */
    public void registrarCursoCompletado(Curso curso) {
        if (!cursosCompletadosMap.getOrDefault(curso, false)) {
            cursosCompletadosMap.put(curso, true);
            totalCursosCompletados++;
        }
    }

    /**
     * Registra un nuevo curso creado.
     */
    public void registrarCursoCreado() {
        totalCursosCreados++;
    }

    /**
     * Calcula el porcentaje de respuestas correctas.
     * @return El porcentaje de respuestas correctas (0-100)
     */
    public double getPorcentajeRespuestasCorrectas() {
        int total = totalRespuestasCorrectas + totalRespuestasIncorrectas;
        return total > 0 ? (double) totalRespuestasCorrectas / total * 100 : 0;
    }

    /**
     * Calcula el tiempo promedio de estudio por día.
     * @return El tiempo promedio en minutos
     */
    public double getTiempoPromedioEstudioPorDia() {
        return tiempoEstudioPorDia.isEmpty() ? 0 : 
               (double) totalTiempoEstudioMinutos / tiempoEstudioPorDia.size();
    }

    /**
     * Obtiene el tiempo de estudio para una fecha específica.
     * @param fecha La fecha a consultar
     * @return Los minutos estudiados en esa fecha
     */
    public int getTiempoEstudioEnFecha(LocalDate fecha) {
        return tiempoEstudioPorDia.getOrDefault(fecha, 0);
    }

    /**
     * Verifica si un curso específico ha sido completado.
     * @param curso El curso a verificar
     * @return true si el curso está completado, false en caso contrario
     */
    public boolean isCursoCompletado(Curso curso) {
        return cursosCompletadosMap.getOrDefault(curso, false);
    }

    /**
     * Obtiene el número de preguntas acertadas en una categoría específica.
     * @param categoria La categoría a consultar
     * @return El número de preguntas acertadas en esa categoría
     */
    public int getPreguntasAcertadasEnCategoria(String categoria) {
        return preguntasAcertadasPorCategoria.getOrDefault(categoria, 0);
    }

    /**
     * Actualiza la racha de estudio del usuario.
     * @param fechaEstudio La fecha del último estudio
     */
    private void actualizarRacha(LocalDate fechaEstudio) {
        if (ultimaFechaEstudio == null) {
            rachaActual = 1;
        } else if (fechaEstudio.equals(ultimaFechaEstudio.plusDays(1))) {
            rachaActual++;
        } else if (!fechaEstudio.equals(ultimaFechaEstudio)) {
            rachaActual = 1;
        }
        
        if (rachaActual > rachaMaxima) {
            rachaMaxima = rachaActual;
        }
        
        ultimaFechaEstudio = fechaEstudio;
    }

    public void incrementarCursosCompletados() {
        this.totalCursosCompletados++;
    }

    /**
     * Establece temporalmente el tiempo de estudio para mostrar en la interfaz.
     * Este método no afecta la base de datos, solo se usa para mostrar el tiempo en tiempo real.
     * @param minutos El tiempo en minutos a mostrar temporalmente
     */
    public void setTiempoTemporal(long minutos) {
        this.totalTiempoEstudioMinutos = (int) minutos;
    }

    /**
     * Establece temporalmente el tiempo de estudio en segundos para mostrar en la interfaz.
     * Este método no afecta la base de datos, solo se usa para mostrar el tiempo en tiempo real.
     * @param segundos El tiempo en segundos a mostrar temporalmente
     */
    public void setTiempoTemporalSegundos(long segundos) {
        this.tiempoEstudioTemporalSegundos = segundos;
    }

    /**
     * Obtiene el tiempo de estudio en segundos (calculado desde minutos).
     * @return El tiempo de estudio en segundos
     */
    public long getTotalTiempoEstudioSegundos() {
        return (long) totalTiempoEstudioMinutos * 60;
    }

    public long getTiempoEstudioTemporalSegundos() {
        return tiempoEstudioTemporalSegundos;
    }

    public void limpiarTiempoTemporal() {
        this.tiempoEstudioTemporalSegundos = -1;
    }
} 