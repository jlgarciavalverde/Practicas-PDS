package um.pds.model;

import jakarta.persistence.*;

/**
 * Representa una pregunta de tipo Verdadero/Falso.
 * El enunciado debe ser una afirmación que pueda ser evaluada como verdadera o falsa.
 */
@Entity
@DiscriminatorValue("VERDADERO_FALSO")
@Table(name = "pregunta_verdadero_falso")
public class PreguntaVerdaderoFalso extends Pregunta {
    @Column(name = "respuesta_correcta", nullable = false)
    private Boolean respuestaCorrectaBoolean;

    @Override
    public boolean validarRespuesta(Object respuesta) {
        if (respuesta == null) {
            return false;
        }
        if (respuesta instanceof Boolean) {
            return (Boolean) respuesta == esRespuestaCorrecta();
        }
        if (respuesta instanceof String) {
            String respStr = ((String) respuesta).trim().toLowerCase();
            return ("verdadero".equals(respStr) || "true".equals(respStr)) == esRespuestaCorrecta();
        }
        return false;
    }

    public boolean esRespuestaCorrecta() {
        return respuestaCorrectaBoolean != null && respuestaCorrectaBoolean;
    }

    public void setRespuestaCorrecta(boolean respuestaCorrecta) {
        this.respuestaCorrectaBoolean = respuestaCorrecta;
    }

    @Override
    public String toString() {
        return "PreguntaVerdaderoFalso{" +
                "id=" + getId() +
                ", enunciado='" + getEnunciado() + '\'' +
                ", respuestaCorrecta=" + esRespuestaCorrecta() +
                '}';
    }
} 