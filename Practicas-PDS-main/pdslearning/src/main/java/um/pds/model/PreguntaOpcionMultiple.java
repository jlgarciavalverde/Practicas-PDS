package um.pds.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa una pregunta de opción múltiple donde solo una opción es correcta.
 * Las opciones se almacenan en una lista y se identifica la correcta por su índice.
 */
@Entity
@DiscriminatorValue("OPCION_MULTIPLE")
@Table(name = "pregunta_opcion_multiple")
public class PreguntaOpcionMultiple extends Pregunta {
    @NotEmpty(message = "Debe haber al menos una opción")
    @ElementCollection
    @CollectionTable(name = "opciones_multiple", 
        joinColumns = @JoinColumn(name = "pregunta_id"))
    @Column(name = "texto_opcion", nullable = false)
    private List<String> opciones = new ArrayList<>();

    @Column(name = "indice_opcion_correcta", nullable = false)
    private Integer indiceOpcionCorrecta;

    @Override
    public boolean validarRespuesta(Object respuesta) {
        if (respuesta == null || opciones.isEmpty()) {
            return false;
        }
        if (respuesta instanceof Integer) {
            return (Integer) respuesta == getIndiceOpcionCorrecta();
        }
        if (respuesta instanceof String) {
            String respStr = ((String) respuesta).trim();
            return getIndiceOpcionCorrecta() >= 0 && 
                   getIndiceOpcionCorrecta() < opciones.size() && 
                   respStr.equals(opciones.get(getIndiceOpcionCorrecta()));
        }
        return false;
    }

    public List<String> getOpciones() {
        return new ArrayList<>(opciones); // Retorna una copia defensiva
    }

    public void setOpciones(List<String> opciones) {
        if (opciones == null || opciones.isEmpty()) {
            throw new IllegalArgumentException("Debe haber al menos una opción");
        }
        // Validar que no haya opciones vacías
        for (String opcion : opciones) {
            if (opcion == null || opcion.trim().isEmpty()) {
                throw new IllegalArgumentException("Las opciones no pueden estar vacías");
            }
        }
        this.opciones = new ArrayList<>(opciones); // Crea una copia defensiva
    }

    public int getIndiceOpcionCorrecta() {
        return indiceOpcionCorrecta != null ? indiceOpcionCorrecta : -1;
    }

    public void setIndiceOpcionCorrecta(int indiceOpcionCorrecta) {
        if (indiceOpcionCorrecta < 0) {
            throw new IllegalArgumentException("El índice de la opción correcta debe ser mayor o igual a 0");
        }
        if (indiceOpcionCorrecta >= opciones.size()) {
            throw new IllegalArgumentException("El índice de la opción correcta debe estar dentro del rango de opciones disponibles");
        }
        this.indiceOpcionCorrecta = indiceOpcionCorrecta;
    }

    public String getOpcionCorrecta() {
        return getIndiceOpcionCorrecta() >= 0 && getIndiceOpcionCorrecta() < opciones.size() 
            ? opciones.get(getIndiceOpcionCorrecta()) 
            : null;
    }

    @Override
    public String toString() {
        return "PreguntaOpcionMultiple{" +
                "id=" + getId() +
                ", enunciado='" + getEnunciado() + '\'' +
                ", opciones=" + opciones +
                ", indiceOpcionCorrecta=" + indiceOpcionCorrecta +
                '}';
    }
} 