package um.pds.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import um.pds.estrategia.EstrategiaAprendizaje;
import um.pds.estrategia.EstrategiaSecuencial;

/**
 * Representa un curso en el sistema.
 * Un curso tiene un título, descripción, categoría, nivel de dificultad
 * y una lista de bloques de contenido.
 */
@Entity
@Table(name = "curso")
public class Curso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(nullable = false, length = 50)
    private String categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Dificultad dificultad;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "curso_bloques",
        joinColumns = @JoinColumn(name = "curso_id"),
        inverseJoinColumns = @JoinColumn(name = "bloque_id")
    )
    private Set<BloqueContenido> bloques = new HashSet<>();

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creador_id", nullable = false)
    private Usuario creador;

    @Transient
    private EstrategiaAprendizaje estrategiaAprendizaje;
    
    @Transient
    private List<Pregunta> preguntasRespondidas;

    @OneToMany(mappedBy = "curso", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProgresoUsuario> progresos = new HashSet<>();

    @ManyToMany
    @JoinTable(
        name = "curso_usuario",
        joinColumns = @JoinColumn(name = "curso_id"),
        inverseJoinColumns = @JoinColumn(name = "usuario_id")
    )
    private Set<Usuario> usuariosInscritos = new HashSet<>();

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }

    // Constructor
    public Curso() {
        this.bloques = new HashSet<>();
        if (this.estrategiaAprendizaje == null) {
            this.estrategiaAprendizaje = new EstrategiaSecuencial();
        }
        if (this.preguntasRespondidas == null) {
            this.preguntasRespondidas = new ArrayList<>();
        }
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío");
        }
        if (titulo.trim().length() < 3) {
            throw new IllegalArgumentException("El título debe tener al menos 3 caracteres");
        }
        this.titulo = titulo.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía");
        }
        if (descripcion.trim().length() < 10) {
            throw new IllegalArgumentException("La descripción debe tener al menos 10 caracteres");
        }
        this.descripcion = descripcion.trim();
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía");
        }
        this.categoria = categoria.trim();
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public void setDificultad(Dificultad dificultad) {
        if (dificultad == null) {
            throw new IllegalArgumentException("La dificultad no puede ser nula");
        }
        this.dificultad = dificultad;
    }

    public Set<BloqueContenido> getBloques() {
        return Collections.unmodifiableSet(bloques);
    }

    public void setBloques(Set<BloqueContenido> bloques) {
        if (bloques == null) {
            throw new IllegalArgumentException("La lista de bloques no puede ser nula");
        }
        if (bloques.isEmpty()) {
            throw new IllegalArgumentException("La lista de bloques no puede estar vacía");
        }
        this.bloques.clear();
        this.bloques.addAll(bloques);
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public Usuario getCreador() {
        return creador;
    }

    public void setCreador(Usuario creador) {
        if (creador == null && this.creador != null) {
            // Si estamos eliminando el creador, primero eliminamos este curso de sus cursos creados
            this.creador.eliminarCursoCreado(this);
        }
        this.creador = creador;
        if (creador != null && !creador.getCursosCreados().contains(this)) {
            // Si estamos estableciendo un nuevo creador, agregamos este curso a sus cursos creados
            creador.agregarCursoCreado(this);
        }
    }

    // Métodos de negocio
    public void agregarBloque(BloqueContenido bloque) {
        if (bloque == null) {
            throw new IllegalArgumentException("El bloque no puede ser nulo");
        }
        if (!this.bloques.contains(bloque)) {
            this.bloques.add(bloque);
        }
    }

    public void eliminarBloque(BloqueContenido bloque) {
        if (bloque == null) {
            throw new IllegalArgumentException("El bloque no puede ser nulo");
        }
        this.bloques.remove(bloque);
    }

    // equals y hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Curso curso = (Curso) o;
        return id != null && id.equals(curso.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    /**
     * Establece la estrategia de aprendizaje para el curso.
     * @param estrategia La estrategia de aprendizaje a utilizar
     */
    public void setEstrategiaAprendizaje(EstrategiaAprendizaje estrategia) {
        if (estrategia == null) {
            throw new IllegalArgumentException("La estrategia de aprendizaje no puede ser nula");
        }
        this.estrategiaAprendizaje = estrategia;
        if (this.preguntasRespondidas == null) {
            this.preguntasRespondidas = new ArrayList<>();
        }
    }
    
    /**
     * Obtiene la estrategia de aprendizaje actual del curso.
     * @return La estrategia de aprendizaje actual
     */
    public EstrategiaAprendizaje getEstrategiaAprendizaje() {
        if (estrategiaAprendizaje == null) {
            this.estrategiaAprendizaje = new EstrategiaSecuencial();
        }
        return estrategiaAprendizaje;
    }
    
    /**
     * Obtiene la siguiente pregunta según la estrategia de aprendizaje actual.
     * @return La siguiente pregunta a mostrar, o null si no hay más preguntas
     */
    public Pregunta obtenerSiguientePregunta() {
        return estrategiaAprendizaje.obtenerSiguientePregunta();
    }
    
    /**
     * Marca una pregunta como respondida.
     * @param pregunta La pregunta que ha sido respondida
     */
    public void marcarPreguntaRespondida(Pregunta pregunta) {
        if (pregunta == null) {
            throw new IllegalArgumentException("La pregunta no puede ser nula");
        }
        if (!preguntasRespondidas.contains(pregunta)) {
            preguntasRespondidas.add(pregunta);
        }
    }
    
    /**
     * Reinicia el progreso de aprendizaje del curso.
     * Esto limpia la lista de preguntas respondidas.
     */
    public void reiniciarAprendizaje() {
        preguntasRespondidas.clear();
    }
    
    /**
     * Obtiene la lista de preguntas ya respondidas en la sesión actual.
     * @return Lista de preguntas respondidas
     */
    public List<Pregunta> getPreguntasRespondidas() {
        if (preguntasRespondidas == null) {
            this.preguntasRespondidas = new ArrayList<>();
        }
        return new ArrayList<>(preguntasRespondidas);
    }

    // Getters y Setters para progresos
    public Set<ProgresoUsuario> getProgresos() {
        return progresos;
    }

    public void setProgresos(Set<ProgresoUsuario> progresos) {
        this.progresos = progresos;
    }

    public void addProgreso(ProgresoUsuario progreso) {
        if (progreso == null) {
            throw new IllegalArgumentException("El progreso no puede ser nulo");
        }
        if (progreso.getCurso() != this) {
            throw new IllegalArgumentException("El progreso debe pertenecer a este curso");
        }
        progresos.add(progreso);
    }

    public void removeProgreso(ProgresoUsuario progreso) {
        if (progreso != null) {
            progresos.remove(progreso);
        }
    }

    public Optional<ProgresoUsuario> getProgresoPorUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }
        return progresos.stream()
            .filter(p -> p.getUsuario().equals(usuario))
            .findFirst();
    }

    public ProgresoUsuario getProgresoUsuario(Usuario usuario) {
        return progresos.stream()
            .filter(p -> p.getUsuario().equals(usuario))
            .findFirst()
            .orElse(null);
    }

    public void agregarProgreso(ProgresoUsuario progreso) {
        progresos.add(progreso);
        progreso.setCurso(this);
    }

    public void eliminarProgreso(ProgresoUsuario progreso) {
        progresos.remove(progreso);
        progreso.setCurso(null);
    }

    public boolean estaInscrito(Usuario usuario) {
        return usuariosInscritos.contains(usuario);
    }

    public void inscribirUsuario(Usuario usuario) {
        usuariosInscritos.add(usuario);
        usuario.getCursosInscritos().add(this);
    }

    public void desinscribirUsuario(Usuario usuario) {
        usuariosInscritos.remove(usuario);
        usuario.getCursosInscritos().remove(this);
    }

    public Set<Usuario> getUsuariosInscritos() {
        return Collections.unmodifiableSet(usuariosInscritos);
    }
} 