package um.pds.test;

import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.PreguntaOpcionMultiple;
import java.util.Arrays;
import java.util.List;

public class PreguntaOpcionMultipleTest extends BaseTest {
    
    @Test
    public void testCrearPreguntaOpcionMultiple() {
        PreguntaOpcionMultiple pregunta = new PreguntaOpcionMultiple();
        pregunta.setEnunciado("¿Cuál es el lenguaje de programación más popular?");
        pregunta.setOpciones(Arrays.asList("Java", "Python", "JavaScript", "C++"));
        pregunta.setIndiceOpcionCorrecta(1); // Python

        ejecutarEnTransaccion(() -> {
            em.persist(pregunta);
        });

        PreguntaOpcionMultiple recuperada = em.find(PreguntaOpcionMultiple.class, pregunta.getId());
        assertNotNull("La pregunta debería existir en la base de datos", recuperada);
        assertEquals("El enunciado debería coincidir", pregunta.getEnunciado(), recuperada.getEnunciado());
        assertEquals("Las opciones deberían coincidir", pregunta.getOpciones(), recuperada.getOpciones());
        assertEquals("El índice de la opción correcta debería coincidir", 
                    pregunta.getIndiceOpcionCorrecta(), 
                    recuperada.getIndiceOpcionCorrecta());
    }

    @Test
    public void testValidarRespuestaCorrecta() {
        PreguntaOpcionMultiple pregunta = new PreguntaOpcionMultiple();
        pregunta.setEnunciado("¿Cuál es el lenguaje de programación más popular?");
        pregunta.setOpciones(Arrays.asList("Java", "Python", "JavaScript", "C++"));
        pregunta.setIndiceOpcionCorrecta(1); // Python

        assertTrue("Debería aceptar el índice correcto", pregunta.validarRespuesta(1));
        assertTrue("Debería aceptar el texto de la opción correcta", 
                  pregunta.validarRespuesta("Python"));
    }

    @Test
    public void testValidarRespuestaIncorrecta() {
        PreguntaOpcionMultiple pregunta = new PreguntaOpcionMultiple();
        pregunta.setEnunciado("¿Cuál es el lenguaje de programación más popular?");
        pregunta.setOpciones(Arrays.asList("Java", "Python", "JavaScript", "C++"));
        pregunta.setIndiceOpcionCorrecta(1); // Python

        assertFalse("No debería aceptar un índice incorrecto", 
                   pregunta.validarRespuesta(0));
        assertFalse("No debería aceptar un texto incorrecto", 
                   pregunta.validarRespuesta("Java"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testOpcionesVacias() {
        PreguntaOpcionMultiple pregunta = new PreguntaOpcionMultiple();
        pregunta.setEnunciado("¿Cuál es el lenguaje de programación más popular?");
        pregunta.setOpciones(Arrays.asList("Java", "", "JavaScript", "C++"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testOpcionesNulas() {
        PreguntaOpcionMultiple pregunta = new PreguntaOpcionMultiple();
        pregunta.setEnunciado("¿Cuál es el lenguaje de programación más popular?");
        pregunta.setOpciones(Arrays.asList("Java", null, "JavaScript", "C++"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIndiceFueraDeRango() {
        PreguntaOpcionMultiple pregunta = new PreguntaOpcionMultiple();
        pregunta.setEnunciado("¿Cuál es el lenguaje de programación más popular?");
        pregunta.setOpciones(Arrays.asList("Java", "Python", "JavaScript", "C++"));
        pregunta.setIndiceOpcionCorrecta(4); // Índice fuera de rango
    }

    @Test
    public void testGetOpcionCorrecta() {
        PreguntaOpcionMultiple pregunta = new PreguntaOpcionMultiple();
        pregunta.setEnunciado("¿Cuál es el lenguaje de programación más popular?");
        pregunta.setOpciones(Arrays.asList("Java", "Python", "JavaScript", "C++"));
        pregunta.setIndiceOpcionCorrecta(1);

        assertEquals("Debería devolver la opción correcta", "Python", pregunta.getOpcionCorrecta());
    }

    @Test
    public void testActualizarOpciones() {
        PreguntaOpcionMultiple pregunta = new PreguntaOpcionMultiple();
        pregunta.setEnunciado("¿Cuál es el lenguaje de programación más popular?");
        pregunta.setOpciones(Arrays.asList("Java", "Python", "JavaScript", "C++"));
        pregunta.setIndiceOpcionCorrecta(1);

        ejecutarEnTransaccion(() -> {
            em.persist(pregunta);
        });

        List<String> nuevasOpciones = Arrays.asList("Java", "Python", "JavaScript", "C++", "Go");
        pregunta.setOpciones(nuevasOpciones);
        pregunta.setIndiceOpcionCorrecta(4); // Go

        ejecutarEnTransaccion(() -> {
            em.merge(pregunta);
        });

        PreguntaOpcionMultiple actualizada = em.find(PreguntaOpcionMultiple.class, pregunta.getId());
        assertEquals("Las opciones deberían haberse actualizado", nuevasOpciones, actualizada.getOpciones());
        assertEquals("El índice de la opción correcta debería haberse actualizado", 4, actualizada.getIndiceOpcionCorrecta());
    }
} 