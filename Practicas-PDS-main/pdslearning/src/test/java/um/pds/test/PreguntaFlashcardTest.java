package um.pds.test;

import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.PreguntaFlashcard;

public class PreguntaFlashcardTest extends BaseTest {
    
    @Test
    public void testCrearPreguntaFlashcard() {
        PreguntaFlashcard pregunta = new PreguntaFlashcard();
        pregunta.setEnunciado("¿Qué es la JVM?");
        pregunta.setRespuesta("Java Virtual Machine");
        pregunta.setExplicacion("Es la máquina virtual que ejecuta el bytecode de Java");

        ejecutarEnTransaccion(() -> {
            em.persist(pregunta);
        });

        PreguntaFlashcard recuperada = em.find(PreguntaFlashcard.class, pregunta.getId());
        assertNotNull("La pregunta debería existir en la base de datos", recuperada);
        assertEquals("El enunciado debería coincidir", pregunta.getEnunciado(), recuperada.getEnunciado());
        assertEquals("La respuesta debería coincidir", pregunta.getRespuesta(), recuperada.getRespuesta());
        assertEquals("La explicación debería coincidir", pregunta.getExplicacion(), recuperada.getExplicacion());
    }

    @Test
    public void testVerificarRespuesta() {
        PreguntaFlashcard pregunta = new PreguntaFlashcard();
        pregunta.setEnunciado("¿Qué es la JVM?");
        pregunta.setRespuesta("Java Virtual Machine");

        assertTrue("Debería aceptar la respuesta exacta", 
                  pregunta.verificarRespuesta("Java Virtual Machine"));
        assertTrue("Debería aceptar la respuesta con espacios extra", 
                  pregunta.verificarRespuesta("  Java Virtual Machine  "));
        assertTrue("Debería aceptar la respuesta en minúsculas", 
                  pregunta.verificarRespuesta("java virtual machine"));
        assertTrue("Debería aceptar la respuesta en mayúsculas", 
                  pregunta.verificarRespuesta("JAVA VIRTUAL MACHINE"));
    }

    @Test
    public void testVerificarRespuestaIncorrecta() {
        PreguntaFlashcard pregunta = new PreguntaFlashcard();
        pregunta.setEnunciado("¿Qué es la JVM?");
        pregunta.setRespuesta("Java Virtual Machine");

        assertFalse("No debería aceptar una respuesta incorrecta", 
                   pregunta.verificarRespuesta("Java Runtime Environment"));
        assertFalse("No debería aceptar null", 
                   pregunta.verificarRespuesta(null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRespuestaVacia() {
        PreguntaFlashcard pregunta = new PreguntaFlashcard();
        pregunta.setEnunciado("¿Qué es la JVM?");
        pregunta.setRespuesta("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRespuestaNula() {
        PreguntaFlashcard pregunta = new PreguntaFlashcard();
        pregunta.setEnunciado("¿Qué es la JVM?");
        pregunta.setRespuesta(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testExplicacionDemasiadoLarga() {
        PreguntaFlashcard pregunta = new PreguntaFlashcard();
        pregunta.setEnunciado("¿Qué es la JVM?");
        pregunta.setRespuesta("Java Virtual Machine");
        // Crear una explicación de más de 1000 caracteres
        StringBuilder explicacionLarga = new StringBuilder();
        for (int i = 0; i < 1001; i++) {
            explicacionLarga.append("a");
        }
        pregunta.setExplicacion(explicacionLarga.toString());
    }

    @Test
    public void testActualizarPregunta() {
        PreguntaFlashcard pregunta = new PreguntaFlashcard();
        pregunta.setEnunciado("¿Qué es la JVM?");
        pregunta.setRespuesta("Java Virtual Machine");
        pregunta.setExplicacion("Es la máquina virtual que ejecuta el bytecode de Java");

        ejecutarEnTransaccion(() -> {
            em.persist(pregunta);
        });

        String nuevoEnunciado = "¿Qué significa JVM?";
        String nuevaRespuesta = "Java Virtual Machine (Máquina Virtual de Java)";
        String nuevaExplicacion = "Es la máquina virtual que ejecuta el bytecode de Java, proporcionando portabilidad y seguridad";
        
        pregunta.setEnunciado(nuevoEnunciado);
        pregunta.setRespuesta(nuevaRespuesta);
        pregunta.setExplicacion(nuevaExplicacion);

        ejecutarEnTransaccion(() -> {
            em.merge(pregunta);
        });

        PreguntaFlashcard actualizada = em.find(PreguntaFlashcard.class, pregunta.getId());
        assertEquals("El enunciado debería haberse actualizado", nuevoEnunciado, actualizada.getEnunciado());
        assertEquals("La respuesta debería haberse actualizado", nuevaRespuesta, actualizada.getRespuesta());
        assertEquals("La explicación debería haberse actualizado", nuevaExplicacion, actualizada.getExplicacion());
    }

    @Test
    public void testExplicacionOpcional() {
        PreguntaFlashcard pregunta = new PreguntaFlashcard();
        pregunta.setEnunciado("¿Qué es la JVM?");
        pregunta.setRespuesta("Java Virtual Machine");
        // No establecer explicación

        ejecutarEnTransaccion(() -> {
            em.persist(pregunta);
        });

        PreguntaFlashcard recuperada = em.find(PreguntaFlashcard.class, pregunta.getId());
        assertNull("La explicación debería ser nula", recuperada.getExplicacion());
    }
} 