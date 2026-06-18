package um.pds.test;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.*;
import java.time.LocalDate;

public class EstadisticasUsuarioTest extends BaseTest {
    
    
    private Usuario usuario;
    private Curso curso;
    private BloqueContenido bloque;
    private PreguntaVerdaderoFalso pregunta;
    
    @Before
    public void setUp() {
        // Crear usuario
        usuario = new Usuario();
        usuario.setNombreReal("Test User");
        usuario.setNombreUsuario("testuser");
        usuario.setEmail("test@example.com");
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        usuario.setPremium(false);
        
        // Crear bloque y pregunta
        bloque = new BloqueContenido();
        bloque.setTitulo("Bloque de Prueba");
        bloque.setDescripcion("Bloque para probar estadísticas");
        
        pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Es una pregunta de prueba?");
        pregunta.setRespuestaCorrecta(true);
        bloque.agregarPregunta(pregunta);
    }
    
    @Test
    public void testCrearEstadisticas() {
        assertNotNull("Las estadísticas deberían existir", usuario.getEstadisticas());
        assertEquals("El usuario debería estar asociado", usuario, usuario.getEstadisticas().getUsuario());
        assertEquals("Las respuestas correctas deberían ser 0", 0, usuario.getEstadisticas().getTotalRespuestasCorrectas());
        assertEquals("Las respuestas incorrectas deberían ser 0", 0, usuario.getEstadisticas().getTotalRespuestasIncorrectas());
        assertEquals("Los cursos completados deberían ser 0", 0, usuario.getEstadisticas().getTotalCursosCompletados());
        assertEquals("Los cursos creados deberían ser 0", 0, usuario.getEstadisticas().getTotalCursosCreados());
    }
    
    @Test
    public void testRegistrarRespuestas() {
        // Registrar algunas respuestas
        usuario.registrarRespuestaCorrecta(pregunta);
        usuario.registrarRespuestaCorrecta(pregunta);
        usuario.registrarRespuestaIncorrecta();
        
        assertEquals("Debería haber 2 respuestas correctas", 2, usuario.getEstadisticas().getTotalRespuestasCorrectas());
        assertEquals("Debería haber 1 respuesta incorrecta", 1, usuario.getEstadisticas().getTotalRespuestasIncorrectas());
        assertEquals("El porcentaje de respuestas correctas debería ser 66.67", 66.67, 
                    usuario.getEstadisticas().getPorcentajeRespuestasCorrectas(), 0.01);
    }
    
    @Test
    public void testRegistrarTiempoEstudio() {
        LocalDate hoy = LocalDate.now();
        
        // Registrar tiempo de estudio
        usuario.registrarTiempoEstudio(hoy, 30);
        usuario.registrarTiempoEstudio(hoy, 45);
        
        assertEquals("El tiempo total de estudio debería ser 75 minutos", 75, 
                    usuario.getEstadisticas().getTotalTiempoEstudioMinutos());
        assertEquals("El tiempo de estudio de hoy debería ser 75 minutos", 75, 
                    usuario.getEstadisticas().getTiempoEstudioEnFecha(hoy));
        assertEquals("La racha actual debería ser 1", 1, usuario.getEstadisticas().getRachaActual());
    }
    
    @Test
    public void testRegistrarCursoCreado() {
        // Crear curso solo para este test
        curso = new Curso();
        curso.setTitulo("Curso de Prueba");
        curso.setDescripcion("Curso para probar estadísticas");
        curso.setCategoria("Test");
        curso.setDificultad(Dificultad.PRINCIPIANTE);
        curso.agregarBloque(bloque);
        
        // Crear un curso (esto registrará automáticamente la creación)
        usuario.agregarCursoCreado(curso);
        
        assertEquals("Debería haber 1 curso creado", 1, 
                    usuario.getEstadisticas().getTotalCursosCreados());
    }
    
    @Test
    public void testRegistrarCursoCompletado() {
        // Crear curso solo para este test
        curso = new Curso();
        curso.setTitulo("Curso de Prueba");
        curso.setDescripcion("Curso para probar estadísticas");
        curso.setCategoria("Test");
        curso.setDificultad(Dificultad.PRINCIPIANTE);
        curso.agregarBloque(bloque);
        
        // Registrar curso completado
        usuario.registrarCursoCompletado(curso);
        
        assertTrue("El curso debería estar marcado como completado", 
                  usuario.getEstadisticas().isCursoCompletado(curso));
        assertEquals("Debería haber 1 curso completado", 1, 
                    usuario.getEstadisticas().getTotalCursosCompletados());
    }
    
    @Test
    public void testRachaEstudio() {
        LocalDate hoy = LocalDate.now();
        LocalDate ayer = hoy.minusDays(1);
        LocalDate anteayer = hoy.minusDays(2);
        
        // Registrar estudio en días consecutivos
        usuario.registrarTiempoEstudio(anteayer, 30);
        usuario.registrarTiempoEstudio(ayer, 45);
        usuario.registrarTiempoEstudio(hoy, 60);
        
        assertEquals("La racha actual debería ser 3", 3, usuario.getEstadisticas().getRachaActual());
        assertEquals("La racha máxima debería ser 3", 3, usuario.getEstadisticas().getRachaMaxima());
        
        // Saltar un día
        usuario.registrarTiempoEstudio(hoy.plusDays(2), 30);
        
        assertEquals("La racha actual debería ser 1", 1, usuario.getEstadisticas().getRachaActual());
        assertEquals("La racha máxima debería seguir siendo 3", 3, usuario.getEstadisticas().getRachaMaxima());
    }
    
    @Test
    public void testPreguntasPorCategoria() {
        // Registrar respuestas correctas
        usuario.registrarRespuestaCorrecta(pregunta);
        usuario.registrarRespuestaCorrecta(pregunta);
        
        // La categoría se obtiene del primer token del enunciado
        String categoria = pregunta.getEnunciado().split(" ")[0];
        assertEquals("Debería haber 2 preguntas acertadas en la categoría", 2, 
                    usuario.getEstadisticas().getPreguntasAcertadasEnCategoria(categoria));
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testTiempoEstudioNegativo() {
        usuario.registrarTiempoEstudio(LocalDate.now(), -30);
    }
} 