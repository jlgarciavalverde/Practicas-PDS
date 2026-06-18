package um.pds.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Clase base abstracta que representa una pregunta en el sistema.
 * Todas las preguntas tienen un enunciado y fechas de creación/actualización.
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo_pregunta")
public abstract class Pregunta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El enunciado no puede estar vacío")
    @Size(min = 3, max = 1000, message = "El enunciado debe tener entre 3 y 1000 caracteres")
    @Column(nullable = false, length = 1000)
    private String enunciado;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    protected void alCrear() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    protected void alActualizar() {
        fechaActualizacion = LocalDateTime.now();
    }

    /**
     * Método abstracto que debe ser implementado por cada tipo de pregunta
     * para validar si una respuesta dada es correcta.
     * @param respuesta La respuesta a validar
     * @return true si la respuesta es correcta, false en caso contrario
     */
    public abstract boolean validarRespuesta(Object respuesta);

    // Getters y Setters
    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        if (enunciado == null || enunciado.trim().isEmpty()) {
            throw new IllegalArgumentException("El enunciado no puede estar vacío");
        }
        if (enunciado.length() < 3 || enunciado.length() > 1000) {
            throw new IllegalArgumentException("El enunciado debe tener entre 3 y 1000 caracteres");
        }
        this.enunciado = enunciado.trim();
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pregunta pregunta = (Pregunta) o;
        return id != null && id.equals(pregunta.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "Pregunta{" +
                "id=" + id +
                ", enunciado='" + enunciado + '\'' +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
} 