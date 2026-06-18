package um.pds.test;

import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.PreguntaVerdaderoFalso;

public class PreguntaVerdaderoFalsoTest extends BaseTest {
    
    @Test
    public void testCrearPreguntaVerdaderoFalso() {
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Java es un lenguaje orientado a objetos?");
        pregunta.setRespuestaCorrecta(true);

        ejecutarEnTransaccion(() -> {
            em.persist(pregunta);
        });

        PreguntaVerdaderoFalso recuperada = em.find(PreguntaVerdaderoFalso.class, pregunta.getId());
        assertNotNull("La pregunta debería existir en la base de datos", recuperada);
        assertEquals("El enunciado debería coincidir", pregunta.getEnunciado(), recuperada.getEnunciado());
        assertEquals("La respuesta correcta debería coincidir", pregunta.esRespuestaCorrecta(), recuperada.esRespuestaCorrecta());
    }

    @Test
    public void testValidarRespuestaCorrecta() {
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Java es un lenguaje compilado?");
        pregunta.setRespuestaCorrecta(true);

        assertTrue("Debería aceptar true como respuesta correcta", pregunta.validarRespuesta(true));
        assertTrue("Debería aceptar 'verdadero' como respuesta correcta", pregunta.validarRespuesta("verdadero"));
        assertTrue("Debería aceptar 'VERDADERO' como respuesta correcta", pregunta.validarRespuesta("VERDADERO"));
    }

    @Test
    public void testValidarRespuestaIncorrecta() {
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Java es un lenguaje interpretado?");
        pregunta.setRespuestaCorrecta(false);

        assertTrue("Debería aceptar false como respuesta correcta", pregunta.validarRespuesta(false));
        assertFalse("No debería aceptar true como respuesta correcta", pregunta.validarRespuesta(true));
        assertFalse("No debería aceptar 'verdadero' como respuesta correcta", pregunta.validarRespuesta("verdadero"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEnunciadoVacio() {
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEnunciadoNulo() {
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado(null);
    }

    @Test
    public void testActualizarPregunta() {
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Java es un lenguaje orientado a objetos?");
        pregunta.setRespuestaCorrecta(true);

        ejecutarEnTransaccion(() -> {
            em.persist(pregunta);
        });

        String nuevoEnunciado = "¿Java es un lenguaje de programación orientado a objetos?";
        pregunta.setEnunciado(nuevoEnunciado);

        ejecutarEnTransaccion(() -> {
            em.merge(pregunta);
        });

        PreguntaVerdaderoFalso actualizada = em.find(PreguntaVerdaderoFalso.class, pregunta.getId());
        assertEquals("El enunciado debería haberse actualizado", nuevoEnunciado, actualizada.getEnunciado());
    }
} 