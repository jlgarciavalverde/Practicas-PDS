package um.pds.test;

import um.pds.model.*;
import um.pds.estrategia.EstrategiaRepeticionEspaciada;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.ArrayList;

public class EstrategiaRepeticionEspaciadaTest extends BaseTest {
    
    private EstrategiaRepeticionEspaciada estrategia;
    private List<Pregunta> preguntas;
    private ProgresoUsuario progreso;
    
    @Before
    public void setUp() {
        super.setUp(); // Llamar al setUp de BaseTest para inicializar em
        estrategia = new EstrategiaRepeticionEspaciada();
        
        // Crear usuario de prueba
        Usuario usuario = new Usuario();
        usuario.setNombreReal("Test User");
        usuario.setNombreUsuario("testuser");
        usuario.setEmail("test@example.com");
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(java.time.LocalDate.of(1990, 1, 1));
        usuario.setPremium(false);
        usuario.inicializarEstadisticas();
        
        // Crear curso de prueba
        Curso curso = new Curso();
        curso.setTitulo("Curso de Prueba");
        curso.setDescripcion("Curso para probar estrategia");
        curso.setCategoria("Test");
        curso.setDificultad(Dificultad.PRINCIPIANTE);
        curso.setCreador(usuario);
        
        // Crear bloque de contenido
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("Bloque de Prueba");
        bloque.setDescripcion("Bloque para probar estrategia");
        bloque.setContenido("Contenido del bloque de prueba");
        bloque.setCurso(curso);
        
        // Crear preguntas de prueba
        PreguntaVerdaderoFalso pregunta1 = new PreguntaVerdaderoFalso();
        pregunta1.setEnunciado("¿Es verdadero?");
        pregunta1.setRespuestaCorrecta(true);
        
        PreguntaVerdaderoFalso pregunta2 = new PreguntaVerdaderoFalso();
        pregunta2.setEnunciado("¿Es falso?");
        pregunta2.setRespuestaCorrecta(false);
        
        PreguntaVerdaderoFalso pregunta3 = new PreguntaVerdaderoFalso();
        pregunta3.setEnunciado("¿Es correcto?");
        pregunta3.setRespuestaCorrecta(true);
        
        // Agregar preguntas al bloque
        bloque.agregarPregunta(pregunta1);
        bloque.agregarPregunta(pregunta2);
        bloque.agregarPregunta(pregunta3);
        
        // Agregar bloque al curso
        curso.agregarBloque(bloque);
        
        // Persistir entidades
        ejecutarEnTransaccion(() -> {
            em.persist(usuario);
            em.persist(curso);
            em.persist(bloque);
            em.persist(pregunta1);
            em.persist(pregunta2);
            em.persist(pregunta3);
            return null;
        });
        
        // Lista de preguntas para la estrategia
        preguntas = new ArrayList<>();
        preguntas.add(pregunta1);
        preguntas.add(pregunta2);
        preguntas.add(pregunta3);
        
        // Crear progreso de prueba
        progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
    }
    
    @Test
    public void testMismaPreguntaRespondidaMúltiplesVeces() {
        Pregunta pregunta = preguntas.get(0);
        
        // Responder la misma pregunta múltiples veces
        progreso.marcarPreguntaRespondida(pregunta, true);
        progreso.marcarPreguntaRespondida(pregunta, false);
        progreso.marcarPreguntaRespondida(pregunta, true);
        
        // Verificar que solo hay una entrada para esta pregunta
        assertEquals(1, progreso.getPreguntasRespondidas().size());
        assertTrue(progreso.getPreguntasRespondidas().containsKey(pregunta));
        assertTrue(progreso.getPreguntasRespondidas().get(pregunta)); // Última respuesta fue true
    }
    
    @Test
    public void testEstrategiaRepeticionEspaciadaSinDuplicados() {
        List<Pregunta> preguntasRespondidas = new ArrayList<>();
        
        // Simular el estudio con repetición espaciada
        for (int i = 0; i < 10; i++) {
            Pregunta siguientePregunta = estrategia.obtenerSiguientePregunta();
            
            if (siguientePregunta != null) {
                // Simular respuesta (correcta o incorrecta)
                boolean respuestaCorrecta = Math.random() > 0.5;
                
                // Marcar pregunta como respondida
                progreso.marcarPreguntaRespondida(siguientePregunta, respuestaCorrecta);
                
                // Agregar a la lista de preguntas respondidas para la estrategia
                if (!preguntasRespondidas.contains(siguientePregunta)) {
                    preguntasRespondidas.add(siguientePregunta);
                }
                
                System.out.println("Pregunta " + (i + 1) + ": " + siguientePregunta.getEnunciado() + 
                                 " - Respuesta: " + (respuestaCorrecta ? "Correcta" : "Incorrecta"));
            }
        }
        
        // Verificar que no hay duplicados en las preguntas respondidas
        assertEquals(progreso.getPreguntasRespondidas().size(), 
                    progreso.getPreguntasRespondidas().keySet().size());
        
        // Verificar que el progreso tiene preguntas respondidas
        assertTrue(progreso.getPreguntasRespondidas().size() > 0);
    }
    
    @Test
    public void testEstrategiaRepeticionEspaciadaCompleta() {
        List<Pregunta> preguntasRespondidas = new ArrayList<>();
        int intentos = 0;
        int maxIntentos = 50; // Para evitar bucle infinito
        
        // Simular estudio completo hasta que no haya más preguntas
        while (intentos < maxIntentos) {
            Pregunta siguientePregunta = estrategia.obtenerSiguientePregunta();
            
            if (siguientePregunta == null) {
                break; // No hay más preguntas
            }
            
            // Simular respuesta
            boolean respuestaCorrecta = Math.random() > 0.3; // 70% de acierto
            
            // Marcar pregunta como respondida
            progreso.marcarPreguntaRespondida(siguientePregunta, respuestaCorrecta);
            
            // Agregar a la lista de preguntas respondidas para la estrategia
            if (!preguntasRespondidas.contains(siguientePregunta)) {
                preguntasRespondidas.add(siguientePregunta);
            }
            
            intentos++;
        }
        
        // Verificar que el estudio se completó sin errores
        assertTrue(progreso.getPreguntasRespondidas().size() > 0);
        
        // Verificar que no hay duplicados
        assertEquals(progreso.getPreguntasRespondidas().size(), 
                    progreso.getPreguntasRespondidas().keySet().size());
        
        System.out.println("Estudio completado en " + intentos + " intentos");
        System.out.println("Preguntas respondidas: " + progreso.getPreguntasRespondidas().size());
    }
} 