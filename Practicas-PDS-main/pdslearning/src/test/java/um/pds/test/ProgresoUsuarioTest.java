package um.pds.test;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.*;
import um.pds.dao.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;


public class ProgresoUsuarioTest extends BaseTest {
    
    private ProgresoUsuarioDAO dao;
    private Usuario usuario;
    private Curso curso;
    private BloqueContenido bloque;
    private PreguntaVerdaderoFalso pregunta;
    
    @Before
    public void setUp() {
        super.setUp(); // Llamar al setUp de BaseTest para inicializar em
        dao = ProgresoUsuarioDAOFactory.crearDAO();
        
        // Crear entidades de prueba
        usuario = new Usuario();
        usuario.setNombreReal("Test User");
        usuario.setNombreUsuario("testuser");
        usuario.setEmail("test@example.com");
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        usuario.setPremium(false);
        
        // Inicializar estadísticas manualmente
        usuario.inicializarEstadisticas();
        
        curso = new Curso();
        curso.setTitulo("Curso de Prueba");
        curso.setDescripcion("Curso para probar progreso");
        curso.setCategoria("Test");
        curso.setDificultad(Dificultad.PRINCIPIANTE);
        curso.setCreador(usuario);
        
        pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Es una pregunta de prueba?");
        pregunta.setRespuestaCorrecta(true);
        
        bloque = new BloqueContenido();
        bloque.setTitulo("Bloque de Prueba");
        bloque.setDescripcion("Bloque para probar progreso");
        bloque.setContenido("Este es el contenido del bloque de prueba.");
        bloque.agregarPregunta(pregunta);
        
        curso.agregarBloque(bloque);
        
        // Persistir entidades en el orden correcto usando el método de utilidad
        ejecutarEnTransaccion(() -> {
            // 1. Persistir usuario (que incluye sus estadísticas)
            em.persist(usuario);
            em.flush();
            
            // 2. Persistir curso que depende del usuario
            em.persist(curso);
            em.flush();
            
            // 3. Persistir pregunta que no tiene dependencias
            em.persist(pregunta);
            em.flush();
            
            // 4. Persistir bloque que depende de curso y pregunta
            em.persist(bloque);
            em.flush();
            
            return null;
        });
    }
    
    @Test
    public void testCrearYGuardarProgreso() {
        // Crear progreso
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        
        // Guardar progreso
        ProgresoUsuario guardado = dao.guardar(progreso);
        
        // Verificar atributos básicos
        assertNotNull("El progreso guardado no debería ser null", guardado);
        assertNotNull("El ID del progreso debería haberse generado", guardado.getId());
        assertEquals("El usuario debería coincidir", usuario, guardado.getUsuario());
        assertEquals("El curso debería coincidir", curso, guardado.getCurso());
        assertFalse("El progreso no debería estar completado inicialmente", guardado.isCompletado());
        assertEquals("El tiempo de estudio inicial debería ser 0", 0, guardado.getTiempoTotalEstudioMinutos());
        assertNotNull("La fecha de último acceso no debería ser nula", guardado.getFechaUltimoAcceso());
    }
    
    @Test
    public void testActualizarProgreso() {
        // Crear y guardar progreso inicial
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        ProgresoUsuario guardado = dao.guardar(progreso);
        
        // Actualizar progreso
        guardado.marcarBloqueCompletado(bloque);
        guardado.marcarPreguntaRespondida(pregunta, true);
        guardado.actualizarTiempoEstudio(30);
        
        // Guardar cambios
        ProgresoUsuario actualizado = dao.actualizar(guardado);
        
        // Verificar actualizaciones
        assertTrue("El bloque debería estar marcado como completado", 
                  actualizado.isBloqueCompletado(bloque));
        assertTrue("La pregunta debería estar marcada como respondida", 
                  actualizado.isPreguntaRespondida(pregunta));
        assertTrue("La pregunta debería estar marcada como correcta", 
                  actualizado.isPreguntaCorrecta(pregunta));
        assertEquals("El tiempo de estudio debería ser 30 minutos", 
                    30, actualizado.getTiempoTotalEstudioMinutos());
        assertTrue("El curso debería estar completado", actualizado.isCompletado());
        assertNotNull("La fecha de completado no debería ser nula", 
                     actualizado.getFechaCompletado());
    }
    
    @Test
    public void testBuscarProgreso() {
        // Crear y guardar progreso
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        ProgresoUsuario guardado = dao.guardar(progreso);
        
        // Buscar por ID
        Optional<ProgresoUsuario> encontrado = dao.buscarPorId(guardado.getId());
        assertTrue("Debería encontrar el progreso por ID", encontrado.isPresent());
        assertEquals("El ID debería coincidir", guardado.getId(), encontrado.get().getId());
        
        // Buscar por usuario y curso
        Optional<ProgresoUsuario> encontradoPorUsuarioYCurso = 
            dao.buscarPorUsuarioYCurso(usuario.getId(), curso.getId());
        assertTrue("Debería encontrar el progreso por usuario y curso", 
                  encontradoPorUsuarioYCurso.isPresent());
        assertEquals("El ID debería coincidir", guardado.getId(), 
                    encontradoPorUsuarioYCurso.get().getId());
    }
    
    @Test
    public void testEliminarProgreso() {
        // Crear y guardar progreso
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        ProgresoUsuario guardado = dao.guardar(progreso);
        
        // Eliminar progreso
        boolean eliminado = dao.eliminar(guardado.getId());
        assertTrue("El progreso debería haberse eliminado", eliminado);
        
        // Verificar que ya no existe
        Optional<ProgresoUsuario> encontrado = dao.buscarPorId(guardado.getId());
        assertFalse("El progreso no debería existir", encontrado.isPresent());
    }
    
    @Test
    public void testBuscarProgresosPorUsuario() {
        // Crear y guardar progreso
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        dao.guardar(progreso);
        
        // Buscar progresos del usuario
        var progresos = dao.buscarPorUsuario(usuario.getId());
        assertEquals("Debería encontrar 1 progreso", 1, progresos.size());
        assertEquals("El usuario debería coincidir", usuario.getId(), 
                    progresos.get(0).getUsuario().getId());
        
        // Marcar como completado y buscar completados
        progreso.setCompletado(true);
        dao.actualizar(progreso);
        
        var completados = dao.buscarCompletadosPorUsuario(usuario.getId());
        assertEquals("Debería encontrar 1 progreso completado", 1, completados.size());
        
        var noCompletados = dao.buscarNoCompletadosPorUsuario(usuario.getId());
        assertEquals("No debería encontrar progresos no completados", 0, noCompletados.size());
    }
    
    @Test
    public void testBuscarProgresosPorCurso() {
        // Crear y guardar progreso
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        dao.guardar(progreso);
        
        // Buscar progresos del curso
        var progresos = dao.buscarPorCurso(curso.getId());
        assertEquals("Debería encontrar 1 progreso", 1, progresos.size());
        assertEquals("El curso debería coincidir", curso.getId(), 
                    progresos.get(0).getCurso().getId());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testNoPermitirProgresoDuplicado() {
        // Crear y guardar primer progreso
        ProgresoUsuario progreso1 = new ProgresoUsuario();
        progreso1.setUsuario(usuario);
        progreso1.setCurso(curso);
        dao.guardar(progreso1);
        
        // Intentar crear segundo progreso para el mismo usuario y curso
        ProgresoUsuario progreso2 = new ProgresoUsuario();
        progreso2.setUsuario(usuario);
        progreso2.setCurso(curso);
        dao.guardar(progreso2); // Debería lanzar IllegalArgumentException
    }
    
    @Test
    public void testCrearProgreso() {
        // Crear progreso
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        progreso.setCompletado(false);
        progreso.setFechaUltimoAcceso(LocalDateTime.now());
        progreso.setTiempoTotalEstudioMinutos(0);
        
        // Verificar atributos
        assertNotNull("El progreso no debería ser null", progreso);
        assertEquals("El usuario debería coincidir", usuario, progreso.getUsuario());
        assertEquals("El curso debería coincidir", curso, progreso.getCurso());
        assertFalse("No debería estar completado", progreso.isCompletado());
        assertNotNull("La fecha de último acceso no debería ser nula", progreso.getFechaUltimoAcceso());
        assertEquals("El tiempo total de estudio debería ser 0", 0, progreso.getTiempoTotalEstudioMinutos());
        assertNull("La fecha de completado debería ser nula", progreso.getFechaCompletado());
        assertNull("El último bloque completado debería ser nulo", progreso.getUltimoBloqueCompletado());
        assertNull("La última pregunta completada debería ser nula", progreso.getUltimaPreguntaCompletada());
    }
    
    @Test
    public void testRegistrarBloqueCompletado() {
        // Crear progreso
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        progreso.setCompletado(false);
        progreso.setFechaUltimoAcceso(LocalDateTime.now());
        progreso.setTiempoTotalEstudioMinutos(0);
        
        // Registrar bloque completado
        progreso.marcarBloqueCompletado(bloque);
        
        // Verificar
        assertTrue("El bloque debería estar marcado como completado", 
                  progreso.getBloquesCompletados().containsKey(bloque));
        assertEquals("El último bloque completado debería ser el bloque", 
                    bloque.getId(), progreso.getUltimoBloqueCompletado());
    }
    
    @Test
    public void testRegistrarPreguntaRespondida() {
        // Crear progreso
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        progreso.setCompletado(false);
        progreso.setFechaUltimoAcceso(LocalDateTime.now());
        progreso.setTiempoTotalEstudioMinutos(0);
        
        // Registrar pregunta respondida
        progreso.marcarPreguntaRespondida(pregunta, true);
        
        // Verificar
        assertTrue("La pregunta debería estar marcada como respondida correctamente", 
                  progreso.getPreguntasRespondidas().get(pregunta));
        assertEquals("La última pregunta completada debería ser la pregunta", 
                    pregunta.getId(), progreso.getUltimaPreguntaCompletada());
    }
    
    @Test
    public void testRegistrarTiempoEstudio() {
        // Crear progreso
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        progreso.setCompletado(false);
        progreso.setFechaUltimoAcceso(LocalDateTime.now());
        progreso.setTiempoTotalEstudioMinutos(0);
        
        // Registrar tiempo de estudio
        int minutos = 30;
        progreso.actualizarTiempoEstudio(minutos);
        
        // Verificar
        assertEquals("El tiempo total de estudio debería ser 30", 
                    minutos, progreso.getTiempoTotalEstudioMinutos());
    }
    
    @Test
    public void testCompletarCurso() {
        // Crear progreso
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        progreso.setCompletado(false);
        progreso.setFechaUltimoAcceso(LocalDateTime.now());
        progreso.setTiempoTotalEstudioMinutos(0);
        
        // Completar curso
        progreso.setCompletado(true);
        
        // Verificar
        assertTrue("El curso debería estar marcado como completado", progreso.isCompletado());
        assertNotNull("La fecha de completado no debería ser nula", progreso.getFechaCompletado());
    }
    
    @Test
    public void testActualizarUltimoAcceso() {
        // Crear progreso
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        progreso.setCompletado(false);
        LocalDateTime fechaAnterior = LocalDateTime.now().minusDays(1);
        progreso.setFechaUltimoAcceso(fechaAnterior);
        progreso.setTiempoTotalEstudioMinutos(0);
        
        // Actualizar último acceso
        LocalDateTime ahora = LocalDateTime.now();
        progreso.setFechaUltimoAcceso(ahora);
        
        // Verificar
        assertTrue("La fecha de último acceso debería ser posterior a la anterior", 
                  fechaAnterior.isBefore(progreso.getFechaUltimoAcceso()));
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRegistrarBloqueCompletadoNulo() {
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        progreso.marcarBloqueCompletado(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRegistrarPreguntaRespondidaNula() {
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        progreso.marcarPreguntaRespondida(null, true);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRegistrarTiempoEstudioNegativo() {
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        progreso.actualizarTiempoEstudio(-1);
    }
} 