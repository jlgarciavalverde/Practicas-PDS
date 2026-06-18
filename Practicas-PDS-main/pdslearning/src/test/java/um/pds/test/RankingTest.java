package um.pds.test;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.*;
import um.pds.dao.*;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class RankingTest extends BaseTest {
    
    private UsuarioDAO usuarioDAO;
    private CursoDAO cursoDAO;
    private long testStartTime;
    
    @Before
    public void setUp() {
        testStartTime = System.currentTimeMillis();
        usuarioDAO = UsuarioDAOFactory.crearDAO();
        cursoDAO = CursoDAOFactory.crearDAO();
        // Limpieza centralizada en BaseTest
    }
    
    @Test
    public void testRankingTiempoEstudio() {
        // Crear usuarios con diferentes tiempos de estudio
        List<Usuario> usuariosCreados = new ArrayList<>();
        usuariosCreados.add(crearUsuarioConEstadisticas("Usuario1", 120)); // 2 horas
        usuariosCreados.add(crearUsuarioConEstadisticas("Usuario2", 60));  // 1 hora
        usuariosCreados.add(crearUsuarioConEstadisticas("Usuario3", 180)); // 3 horas
        
        // Verificar que el ranking esté ordenado correctamente
        assertEquals("Debería haber 3 usuarios", 3, usuariosCreados.size());
        
        // Ordenar por tiempo de estudio (descendente)
        usuariosCreados.sort((u1, u2) -> 
            Integer.compare(u2.getEstadisticas().getTotalTiempoEstudioMinutos(), 
                          u1.getEstadisticas().getTotalTiempoEstudioMinutos()));
        
        // Verificar orden: usuario3 (180 min) -> usuario1 (120 min) -> usuario2 (60 min)
        assertEquals("Primer lugar debería tener 180 minutos", 180, usuariosCreados.get(0).getEstadisticas().getTotalTiempoEstudioMinutos());
        assertEquals("Segundo lugar debería tener 120 minutos", 120, usuariosCreados.get(1).getEstadisticas().getTotalTiempoEstudioMinutos());
        assertEquals("Tercer lugar debería tener 60 minutos", 60, usuariosCreados.get(2).getEstadisticas().getTotalTiempoEstudioMinutos());
    }
    
    @Test
    public void testRankingPorcentajeAciertos() {
        // Crear usuarios con diferentes porcentajes de aciertos
        List<Usuario> usuariosCreados = new ArrayList<>();
        usuariosCreados.add(crearUsuarioConRespuestas("Usuario1", 8, 2));  // 80% aciertos
        usuariosCreados.add(crearUsuarioConRespuestas("Usuario2", 5, 5));  // 50% aciertos
        usuariosCreados.add(crearUsuarioConRespuestas("Usuario3", 9, 1));  // 90% aciertos
        
        // Verificar que el ranking esté ordenado correctamente
        assertEquals("Debería haber 3 usuarios", 3, usuariosCreados.size());
        
        // Ordenar por porcentaje de aciertos (descendente)
        usuariosCreados.sort((u1, u2) -> 
            Double.compare(u2.getEstadisticas().getPorcentajeRespuestasCorrectas(), 
                          u1.getEstadisticas().getPorcentajeRespuestasCorrectas()));
        
        // Verificar orden: usuario3 (90%) -> usuario1 (80%) -> usuario2 (50%)
        assertEquals("Primer lugar debería tener 90% aciertos", 90.0, usuariosCreados.get(0).getEstadisticas().getPorcentajeRespuestasCorrectas(), 0.01);
        assertEquals("Segundo lugar debería tener 80% aciertos", 80.0, usuariosCreados.get(1).getEstadisticas().getPorcentajeRespuestasCorrectas(), 0.01);
        assertEquals("Tercer lugar debería tener 50% aciertos", 50.0, usuariosCreados.get(2).getEstadisticas().getPorcentajeRespuestasCorrectas(), 0.01);
    }
    
    @Test
    public void testRankingCursosCompletados() {
        // Crear usuarios con diferentes cantidades de cursos completados
        List<Usuario> usuariosCreados = new ArrayList<>();
        usuariosCreados.add(crearUsuarioConCursosCompletados("Usuario1", 2));
        usuariosCreados.add(crearUsuarioConCursosCompletados("Usuario2", 5));
        usuariosCreados.add(crearUsuarioConCursosCompletados("Usuario3", 1));
        
        // Verificar que el ranking esté ordenado correctamente
        assertEquals("Debería haber 3 usuarios", 3, usuariosCreados.size());
        
        // Ordenar por cursos completados (descendente)
        usuariosCreados.sort((u1, u2) -> 
            Integer.compare(u2.getEstadisticas().getTotalCursosCompletados(), 
                          u1.getEstadisticas().getTotalCursosCompletados()));
        
        // Verificar orden: usuario2 (5) -> usuario1 (2) -> usuario3 (1)
        assertEquals("Primer lugar debería tener 5 cursos completados", 5, usuariosCreados.get(0).getEstadisticas().getTotalCursosCompletados());
        assertEquals("Segundo lugar debería tener 2 cursos completados", 2, usuariosCreados.get(1).getEstadisticas().getTotalCursosCompletados());
        assertEquals("Tercer lugar debería tener 1 curso completado", 1, usuariosCreados.get(2).getEstadisticas().getTotalCursosCompletados());
    }
    
    private Usuario crearUsuarioConEstadisticas(String baseNombre, int minutosEstudio) {
        String nombreUsuario = baseNombre + "_" + testStartTime + "_" + System.nanoTime();
        String email = baseNombre.toLowerCase() + "_" + testStartTime + "_" + System.nanoTime() + "@test.com";
        Usuario usuario = new Usuario();
        usuario.setNombreReal(baseNombre);
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setEmail(email);
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        usuario.setPremium(false);
        usuario.inicializarEstadisticas();
        usuario.getEstadisticas().registrarTiempoEstudio(LocalDate.now(), minutosEstudio);
        usuarioDAO.guardar(usuario);
        return usuario;
    }
    
    private Usuario crearUsuarioConRespuestas(String baseNombre, int correctas, int incorrectas) {
        String nombreUsuario = baseNombre + "_" + testStartTime + "_" + System.nanoTime();
        String email = baseNombre.toLowerCase() + "_" + testStartTime + "_" + System.nanoTime() + "@test.com";
        Usuario usuario = new Usuario();
        usuario.setNombreReal(baseNombre);
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setEmail(email);
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        usuario.setPremium(false);
        usuario.inicializarEstadisticas();
        for (int i = 0; i < correctas; i++) {
            PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
            pregunta.setEnunciado("Pregunta de acierto " + i);
            usuario.getEstadisticas().registrarRespuestaCorrecta(pregunta);
        }
        for (int i = 0; i < incorrectas; i++) {
            usuario.getEstadisticas().registrarRespuestaIncorrecta();
        }
        usuarioDAO.guardar(usuario);
        return usuario;
    }
    
    private Usuario crearUsuarioConCursosCompletados(String baseNombre, int cursosCompletados) {
        String nombreUsuario = baseNombre + "_" + testStartTime + "_" + System.nanoTime();
        String email = baseNombre.toLowerCase() + "_" + testStartTime + "_" + System.nanoTime() + "@test.com";
        Usuario usuario = new Usuario();
        usuario.setNombreReal(baseNombre);
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setEmail(email);
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        usuario.setPremium(false);
        usuario.inicializarEstadisticas();
        
        // Simular cursos completados
        for (int i = 0; i < cursosCompletados; i++) {
            usuario.getEstadisticas().incrementarCursosCompletados();
        }
        
        usuarioDAO.guardar(usuario);
        return usuario;
    }
} 