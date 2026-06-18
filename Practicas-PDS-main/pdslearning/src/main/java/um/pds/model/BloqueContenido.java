package um.pds.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Representa un bloque de contenido que agrupa un conjunto de preguntas relacionadas.
 * Cada bloque tiene un título, una descripción y una lista de preguntas.
 */
@Entity
@Table(name = "bloque_contenido")
public class BloqueContenido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint")
    private Long id;

    @NotBlank(message = "El título no puede estar vacío")
    @Size(min = 3, max = 100, message = "El título debe tener entre 3 y 100 caracteres")
    @Column(nullable = false, length = 100)
    private String titulo;

    @NotBlank(message = "La descripción no puede estar vacía")
    @Size(min = 10, max = 1000, message = "La descripción debe tener entre 10 y 1000 caracteres")
    @Column(nullable = false, length = 1000)
    private String descripcion;

    @NotEmpty(message = "Debe haber al menos una pregunta")
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinTable(
        name = "bloque_preguntas",
        joinColumns = @JoinColumn(name = "bloque_id", columnDefinition = "bigint"),
        inverseJoinColumns = @JoinColumn(name = "pregunta_id", columnDefinition = "bigint", unique = false)
    )
    private Set<Pregunta> preguntas = new HashSet<>();

    @NotBlank(message = "El contenido no puede estar vacío")
    @Size(min = 10, max = 1000, message = "El contenido debe tener entre 10 y 1000 caracteres")
    @Column(nullable = false, length = 1000)
    private String contenido;

    @ManyToOne
    @JoinColumn(name = "curso_id", columnDefinition = "bigint")
    private Curso curso;

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío");
        }
        if (titulo.length() < 3 || titulo.length() > 100) {
            throw new IllegalArgumentException("El título debe tener entre 3 y 100 caracteres");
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
        if (descripcion.length() < 10 || descripcion.length() > 1000) {
            throw new IllegalArgumentException("La descripción debe tener entre 10 y 1000 caracteres");
        }
        this.descripcion = descripcion.trim();
    }

    public Set<Pregunta> getPreguntas() {
        return new HashSet<>(preguntas); // Retorna una copia defensiva
    }

    public void setPreguntas(Set<Pregunta> preguntas) {
        if (preguntas == null || preguntas.isEmpty()) {
            throw new IllegalArgumentException("Debe haber al menos una pregunta");
        }
        this.preguntas = new HashSet<>(preguntas); // Crea una copia defensiva
    }

    public void agregarPregunta(Pregunta pregunta) {
        if (pregunta == null) {
            throw new IllegalArgumentException("La pregunta no puede ser nula");
        }
        preguntas.add(pregunta);
    }

    public void eliminarPregunta(Pregunta pregunta) {
        if (pregunta == null) {
            throw new IllegalArgumentException("La pregunta no puede ser nula");
        }
        preguntas.remove(pregunta);
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        if (contenido == null || contenido.trim().isEmpty()) {
            throw new IllegalArgumentException("El contenido no puede ser nulo o vacío");
        }
        this.contenido = contenido;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BloqueContenido that = (BloqueContenido) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "BloqueContenido{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", numeroPreguntas=" + preguntas.size() +
                '}';
    }
} 