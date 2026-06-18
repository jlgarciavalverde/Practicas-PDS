package um.pds.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Representa una pregunta donde el usuario debe completar un espacio en blanco.
 * El enunciado debe contener ___ para indicar dónde va la respuesta.
 */
@Entity
@DiscriminatorValue("COMPLETAR")
@Table(name = "pregunta_completar")
public class PreguntaCompletar extends Pregunta {
    @NotBlank(message = "La respuesta correcta no puede estar vacía")
    @Column(name = "respuesta_correcta", nullable = false)
    private String respuestaCorrecta;

    @Override
    public boolean validarRespuesta(Object respuesta) {
        if (respuesta == null || respuestaCorrecta == null) {
            return false;
        }
        if (respuesta instanceof String) {
            String respStr = ((String) respuesta).trim().toLowerCase();
            return respStr.equals(respuestaCorrecta.trim().toLowerCase());
        }
        return false;
    }

    @Override
    public void setEnunciado(String enunciado) {
        if (enunciado == null || !enunciado.contains("___")) {
            throw new IllegalArgumentException("El enunciado debe contener ___ para indicar el espacio a completar");
        }
        super.setEnunciado(enunciado);
    }

    public String getRespuestaCorrecta() {
        return respuestaCorrecta;
    }

    public void setRespuestaCorrecta(String respuestaCorrecta) {
        if (respuestaCorrecta == null || respuestaCorrecta.trim().isEmpty()) {
            throw new IllegalArgumentException("La respuesta correcta no puede estar vacía");
        }
        this.respuestaCorrecta = respuestaCorrecta.trim();
    }

    @Override
    public String toString() {
        return "PreguntaCompletar{" +
                "id=" + getId() +
                ", enunciado='" + getEnunciado() + '\'' +
                ", respuestaCorrecta='" + respuestaCorrecta + '\'' +
                '}';
    }
} 