package um.pds.test;

import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.PreguntaCompletar;

public class PreguntaCompletarTest extends BaseTest {
    
    @Test
    public void testCrearPreguntaCompletar() {
        PreguntaCompletar pregunta = new PreguntaCompletar();
        pregunta.setEnunciado("Java es un lenguaje de programación ___");
        pregunta.setRespuestaCorrecta("orientado a objetos");

        ejecutarEnTransaccion(() -> {
            em.persist(pregunta);
        });

        PreguntaCompletar recuperada = em.find(PreguntaCompletar.class, pregunta.getId());
        assertNotNull("La pregunta debería existir en la base de datos", recuperada);
        assertEquals("El enunciado debería coincidir", pregunta.getEnunciado(), recuperada.getEnunciado());
        assertEquals("La respuesta correcta debería coincidir", 
                    pregunta.getRespuestaCorrecta(), 
                    recuperada.getRespuestaCorrecta());
    }

    @Test
    public void testValidarRespuestaCorrecta() {
        PreguntaCompletar pregunta = new PreguntaCompletar();
        pregunta.setEnunciado("Java es un lenguaje de programación ___");
        pregunta.setRespuestaCorrecta("orientado a objetos");

        assertTrue("Debería aceptar la respuesta exacta", 
                  pregunta.validarRespuesta("orientado a objetos"));
        assertTrue("Debería aceptar la respuesta con espacios extra", 
                  pregunta.validarRespuesta("  orientado a objetos  "));
        assertTrue("Debería aceptar la respuesta en mayúsculas", 
                  pregunta.validarRespuesta("ORIENTADO A OBJETOS"));
    }

    @Test
    public void testValidarRespuestaIncorrecta() {
        PreguntaCompletar pregunta = new PreguntaCompletar();
        pregunta.setEnunciado("Java es un lenguaje de programación ___");
        pregunta.setRespuestaCorrecta("orientado a objetos");

        assertFalse("No debería aceptar una respuesta incorrecta", 
                   pregunta.validarRespuesta("procedural"));
        assertFalse("No debería aceptar una respuesta parcial", 
                   pregunta.validarRespuesta("orientado"));
        assertFalse("No debería aceptar null", 
                   pregunta.validarRespuesta(null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEnunciadoSinEspacioEnBlanco() {
        PreguntaCompletar pregunta = new PreguntaCompletar();
        pregunta.setEnunciado("Java es un lenguaje de programación");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRespuestaVacia() {
        PreguntaCompletar pregunta = new PreguntaCompletar();
        pregunta.setEnunciado("Java es un lenguaje de programación ___");
        pregunta.setRespuestaCorrecta("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRespuestaNula() {
        PreguntaCompletar pregunta = new PreguntaCompletar();
        pregunta.setEnunciado("Java es un lenguaje de programación ___");
        pregunta.setRespuestaCorrecta(null);
    }

    @Test
    public void testActualizarPregunta() {
        PreguntaCompletar pregunta = new PreguntaCompletar();
        pregunta.setEnunciado("Java es un lenguaje de programación ___");
        pregunta.setRespuestaCorrecta("orientado a objetos");

        ejecutarEnTransaccion(() -> {
            em.persist(pregunta);
        });

        String nuevoEnunciado = "Java es un lenguaje de programación ___ que se ejecuta en la JVM";
        String nuevaRespuesta = "orientado a objetos y compilado";
        pregunta.setEnunciado(nuevoEnunciado);
        pregunta.setRespuestaCorrecta(nuevaRespuesta);

        ejecutarEnTransaccion(() -> {
            em.merge(pregunta);
        });

        PreguntaCompletar actualizada = em.find(PreguntaCompletar.class, pregunta.getId());
        assertEquals("El enunciado debería haberse actualizado", nuevoEnunciado, actualizada.getEnunciado());
        assertEquals("La respuesta correcta debería haberse actualizado", nuevaRespuesta, actualizada.getRespuestaCorrecta());
    }
} 