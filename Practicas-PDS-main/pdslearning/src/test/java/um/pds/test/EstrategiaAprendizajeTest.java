package um.pds.test;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.*;
import um.pds.estrategia.*;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;

public class EstrategiaAprendizajeTest extends BaseTest {
    
    private Curso curso;
    private List<Pregunta> preguntas;
    
    @Before
    public void setUp() {
        // Crear un usuario creador
        Usuario creador = new Usuario();
        creador.setNombreReal("Test User");
        creador.setNombreUsuario("testuser");
        creador.setEmail("test@example.com");
        creador.setPassword("password123");
        creador.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        creador.setPremium(false);
        
        // Crear un curso con preguntas de prueba
        curso = new Curso();
        curso.setTitulo("Curso de Prueba");
        curso.setDescripcion("Curso para probar estrategias de aprendizaje");
        curso.setCategoria("Test");
        curso.setDificultad(Dificultad.PRINCIPIANTE);
        curso.setCreador(creador);
        
        // Crear un bloque con preguntas
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("Bloque de Prueba");
        bloque.setDescripcion("Bloque para probar estrategias");
        bloque.setContenido("Este es un bloque de prueba para verificar las estrategias de aprendizaje. Aquí se incluirá el material de estudio necesario para las preguntas de prueba.");
        
        // Crear preguntas
        preguntas = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
            pregunta.setEnunciado("Pregunta " + i);
            pregunta.setRespuestaCorrecta(true);
            bloque.agregarPregunta(pregunta);
            preguntas.add(pregunta);
        }
        
        curso.agregarBloque(bloque);
    }
    
    @Test
    public void testEstrategiaSecuencial() {
        curso.setEstrategiaAprendizaje(new EstrategiaSecuencial());
        
        // Verificar que las preguntas aparecen en orden
        for (int i = 0; i < preguntas.size(); i++) {
            Pregunta pregunta = curso.obtenerSiguientePregunta();
            assertNotNull("Debería haber una pregunta disponible", pregunta);
            assertEquals("La pregunta debería aparecer en orden", preguntas.get(i), pregunta);
            curso.marcarPreguntaRespondida(pregunta);
        }
        
        // Verificar que no hay más preguntas
        assertNull("No debería haber más preguntas", curso.obtenerSiguientePregunta());
    }
    
    @Test
    public void testEstrategiaAleatoria() {
        curso.setEstrategiaAprendizaje(new EstrategiaAleatoria());
        List<Pregunta> preguntasObtenidas = new ArrayList<>();
        
        // Obtener todas las preguntas
        for (int i = 0; i < preguntas.size(); i++) {
            Pregunta pregunta = curso.obtenerSiguientePregunta();
            assertNotNull("Debería haber una pregunta disponible", pregunta);
            assertTrue("La pregunta debería estar en la lista original", preguntas.contains(pregunta));
            assertFalse("La pregunta no debería repetirse", preguntasObtenidas.contains(pregunta));
            preguntasObtenidas.add(pregunta);
            curso.marcarPreguntaRespondida(pregunta);
        }
        
        // Verificar que no hay más preguntas
        assertNull("No debería haber más preguntas", curso.obtenerSiguientePregunta());
        
        // Verificar que se obtuvieron todas las preguntas
        assertEquals("Deberían obtenerse todas las preguntas", preguntas.size(), preguntasObtenidas.size());
    }
    
    @Test
    public void testEstrategiaRepeticionEspaciada() {
        curso.setEstrategiaAprendizaje(new EstrategiaRepeticionEspaciada());
        List<Pregunta> preguntasObtenidas = new ArrayList<>();
        
        // Obtener las primeras 3 preguntas
        for (int i = 0; i < 3; i++) {
            Pregunta pregunta = curso.obtenerSiguientePregunta();
            assertNotNull("Debería haber una pregunta disponible", pregunta);
            preguntasObtenidas.add(pregunta);
            curso.marcarPreguntaRespondida(pregunta);
        }
        
        // La primera pregunta debería repetirse después de 2 preguntas
        Pregunta primeraPregunta = preguntasObtenidas.get(0);
        curso.reiniciarAprendizaje();
        
        // Obtener la siguiente pregunta
        Pregunta preguntaRepetida = curso.obtenerSiguientePregunta();
        assertNotNull("Debería haber una pregunta disponible", preguntaRepetida);
        assertEquals("La primera pregunta debería repetirse", primeraPregunta, preguntaRepetida);
    }
    
    @Test
    public void testCambioDeEstrategia() {
        // Probar con estrategia secuencial
        curso.setEstrategiaAprendizaje(new EstrategiaSecuencial());
        Pregunta primeraPregunta = curso.obtenerSiguientePregunta();
        curso.marcarPreguntaRespondida(primeraPregunta);
        
        // Cambiar a estrategia aleatoria
        curso.setEstrategiaAprendizaje(new EstrategiaAleatoria());
        Pregunta preguntaAleatoria = curso.obtenerSiguientePregunta();
        assertNotNull("Debería haber una pregunta disponible", preguntaAleatoria);
        assertNotEquals("La pregunta debería ser diferente", primeraPregunta, preguntaAleatoria);
        
        // Verificar que la lista de preguntas respondidas se mantiene
        assertEquals("Debería haber una pregunta respondida", 1, curso.getPreguntasRespondidas().size());
        assertTrue("La primera pregunta debería estar respondida", 
                  curso.getPreguntasRespondidas().contains(primeraPregunta));
    }
} 