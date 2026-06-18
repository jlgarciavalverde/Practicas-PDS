package um.pds.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Representa un usuario en el sistema.
 * Un usuario puede crear cursos, inscribirse en cursos y tener una cuenta premium.
 */
@Entity
@Table(name = "usuario", uniqueConstraints = {
    @UniqueConstraint(columnNames = "nombre_usuario"),
    @UniqueConstraint(columnNames = "email")
})
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre real no puede estar vacío")
    @Size(min = 2, max = 100, message = "El nombre real debe tener entre 2 y 100 caracteres")
    @Column(name = "nombre_real", nullable = false, length = 100)
    private String nombreReal;

    @NotBlank(message = "El nombre de usuario no puede estar vacío")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    @Column(name = "nombre_usuario", nullable = false, length = 50)
    private String nombreUsuario;

    @NotBlank(message = "El correo electrónico no puede estar vacío")
    @Email(message = "El correo electrónico debe tener un formato válido")
    @Column(nullable = false, length = 100)
    private String email;

    @NotBlank(message = "La contraseña no puede estar vacía")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    @Column(nullable = false, length = 100)
    private String password;

    @NotNull(message = "La fecha de nacimiento no puede ser nula")
    @Past(message = "La fecha de nacimiento debe ser en el pasado")
    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(nullable = false)
    private boolean premium;

    @OneToMany(mappedBy = "creador", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Curso> cursosCreados = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "usuario_cursos_inscritos",
        joinColumns = @JoinColumn(name = "usuario_id"),
        inverseJoinColumns = @JoinColumn(name = "curso_id")
    )
    private List<Curso> cursosInscritos = new ArrayList<>();

    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY, optional = false)
    private EstadisticasUsuario estadisticas;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProgresoUsuario> progresos = new HashSet<>();

    @PrePersist
    protected void onCreate() {
        fechaRegistro = LocalDateTime.now();
        if (estadisticas == null) {
            inicializarEstadisticas();
        }
    }

    // Constructor
    public Usuario() {
        inicializarEstadisticas();
    }

    public void inicializarEstadisticas() {
        if (estadisticas == null) {
            estadisticas = new EstadisticasUsuario();
            estadisticas.setUsuario(this);
        }
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreReal() {
        return nombreReal;
    }

    public void setNombreReal(String nombreReal) {
        if (nombreReal == null || nombreReal.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre real no puede estar vacío");
        }
        if (nombreReal.trim().length() < 2) {
            throw new IllegalArgumentException("El nombre real debe tener al menos 2 caracteres");
        }
        this.nombreReal = nombreReal.trim();
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario no puede estar vacío");
        }
        if (nombreUsuario.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre de usuario debe tener al menos 3 caracteres");
        }
        this.nombreUsuario = nombreUsuario.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo electrónico no puede estar vacío");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("El correo electrónico debe tener un formato válido");
        }
        this.email = email.trim().toLowerCase();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }
        if (password.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        this.password = password;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser nula");
        }
        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento debe ser en el pasado");
        }
        this.fechaNacimiento = fechaNacimiento;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public boolean isPremium() {
        return premium;
    }

    public void setPremium(boolean premium) {
        this.premium = premium;
    }

    public List<Curso> getCursosCreados() {
        return new ArrayList<>(cursosCreados);
    }

    public void setCursosCreados(List<Curso> cursosCreados) {
        if (cursosCreados == null) {
            throw new IllegalArgumentException("La lista de cursos creados no puede ser nula");
        }
        this.cursosCreados.clear();
        this.cursosCreados.addAll(cursosCreados);
    }

    public List<Curso> getCursosInscritos() {
        return new ArrayList<>(cursosInscritos);
    }

    public void setCursosInscritos(List<Curso> cursosInscritos) {
        if (cursosInscritos == null) {
            throw new IllegalArgumentException("La lista de cursos inscritos no puede ser nula");
        }
        this.cursosInscritos.clear();
        this.cursosInscritos.addAll(cursosInscritos);
    }

    public EstadisticasUsuario getEstadisticas() {
        return estadisticas;
    }

    public void setEstadisticas(EstadisticasUsuario estadisticas) {
        if (estadisticas == null) return;
        if (this.estadisticas != null && this.estadisticas != estadisticas) {
            throw new IllegalStateException("El usuario ya tiene estadísticas asociadas");
        }
        this.estadisticas = estadisticas;
        if (estadisticas.getUsuario() != this) {
            estadisticas.setUsuario(this);
        }
    }

    /**
     * Registra una respuesta correcta en las estadísticas del usuario.
     * @param pregunta La pregunta respondida correctamente
     */
    public void registrarRespuestaCorrecta(Pregunta pregunta) {
        getEstadisticas().registrarRespuestaCorrecta(pregunta);
    }

    /**
     * Registra una respuesta incorrecta en las estadísticas del usuario.
     */
    public void registrarRespuestaIncorrecta() {
        getEstadisticas().registrarRespuestaIncorrecta();
    }

    /**
     * Registra tiempo de estudio para el usuario.
     * @param fecha La fecha del estudio
     * @param minutos Los minutos estudiados
     */
    public void registrarTiempoEstudio(LocalDate fecha, int minutos) {
        getEstadisticas().registrarTiempoEstudio(fecha, minutos);
    }

    /**
     * Registra un curso como completado en las estadísticas del usuario.
     * @param curso El curso completado
     */
    public void registrarCursoCompletado(Curso curso) {
        getEstadisticas().registrarCursoCompletado(curso);
    }

    // Métodos de negocio
    public void agregarCursoCreado(Curso curso) {
        if (curso == null) {
            throw new IllegalArgumentException("El curso no puede ser nulo");
        }
        if (!this.cursosCreados.contains(curso)) {
            this.cursosCreados.add(curso);
            curso.setCreador(this);
            getEstadisticas().registrarCursoCreado();
        }
    }

    public void eliminarCursoCreado(Curso curso) {
        if (curso == null) {
            throw new IllegalArgumentException("El curso no puede ser nulo");
        }
        if (this.cursosCreados.remove(curso)) {
            curso.setCreador(null);
        }
    }

    public void inscribirseEnCurso(Curso curso) {
        if (curso == null) {
            throw new IllegalArgumentException("El curso no puede ser nulo");
        }
        if (!this.cursosInscritos.contains(curso)) {
            this.cursosInscritos.add(curso);
        }
    }

    public void darseDeBajaDeCurso(Curso curso) {
        if (curso == null) {
            throw new IllegalArgumentException("El curso no puede ser nulo");
        }
        this.cursosInscritos.remove(curso);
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
        if (progreso.getUsuario() != this) {
            throw new IllegalArgumentException("El progreso debe pertenecer a este usuario");
        }
        progresos.add(progreso);
    }

    public void removeProgreso(ProgresoUsuario progreso) {
        if (progreso != null) {
            progresos.remove(progreso);
        }
    }

    public Optional<ProgresoUsuario> getProgresoPorCurso(Curso curso) {
        if (curso == null) {
            throw new IllegalArgumentException("El curso no puede ser nulo");
        }
        return progresos.stream()
            .filter(p -> p.getCurso().equals(curso))
            .findFirst();
    }

    public ProgresoUsuario getProgresoEnCurso(Long cursoId) {
        if (cursoId == null) {
            return null;
        }
        return progresos.stream()
                .filter(p -> p.getCurso() != null && cursoId.equals(p.getCurso().getId()))
                .findFirst()
                .orElse(null);
    }

    // equals y hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return id != null && id.equals(usuario.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
} 