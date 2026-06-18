package um.pds.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Representa una tarjeta de estudio (flashcard) con un enunciado, una respuesta
 * y una explicación opcional del por qué esa es la respuesta correcta.
 */
@Entity
@DiscriminatorValue("FLASHCARD")
@Table(name = "pregunta_flashcard")
public class PreguntaFlashcard extends Pregunta {
    @NotBlank(message = "La respuesta no puede estar vacía")
    @Column(name = "respuesta", nullable = false)
    private String respuesta;

    @Size(max = 1000, message = "La explicación no puede tener más de 1000 caracteres")
    @Column(name = "explicacion", length = 1000)
    private String explicacion;

    @Override
    public boolean validarRespuesta(Object respuesta) {
        // Las flashcards no se validan automáticamente
        return true;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public void setRespuesta(String respuesta) {
        if (respuesta == null || respuesta.trim().isEmpty()) {
            throw new IllegalArgumentException("La respuesta no puede estar vacía");
        }
        this.respuesta = respuesta.trim();
    }

    public String getExplicacion() {
        return explicacion;
    }

    public void setExplicacion(String explicacion) {
        if (explicacion != null && explicacion.length() > 1000) {
            throw new IllegalArgumentException("La explicación no puede tener más de 1000 caracteres");
        }
        this.explicacion = explicacion != null ? explicacion.trim() : null;
    }

    /**
     * Verifica si la respuesta dada coincide con la respuesta correcta.
     * Este método es opcional ya que las flashcards son principalmente para estudio.
     * @param respuestaUsuario La respuesta del usuario a verificar
     * @return true si la respuesta coincide (ignorando mayúsculas/minúsculas), false en caso contrario
     */
    public boolean verificarRespuesta(String respuestaUsuario) {
        if (respuestaUsuario == null || respuesta == null) {
            return false;
        }
        return respuestaUsuario.trim().equalsIgnoreCase(respuesta.trim());
    }

    @Override
    public String toString() {
        return "PreguntaFlashcard{" +
                "id=" + getId() +
                ", enunciado='" + getEnunciado() + '\'' +
                ", respuesta='" + respuesta + '\'' +
                ", explicacion='" + explicacion + '\'' +
                '}';
    }
} 