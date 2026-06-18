package um.pds.test;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.*;
import um.pds.dao.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManagerFactory;
import um.pds.util.EntityManagerUtil;
import jakarta.persistence.EntityManager;

public class ProgresoUsuarioDAOTest extends BaseTest {
    
    private ProgresoUsuarioDAO dao;
    private EntityManagerFactory emf;
    private Usuario usuario;
    private Curso curso;
    private BloqueContenido bloque;
    private PreguntaVerdaderoFalso pregunta;
    
    @Before
    public void setUp() {
        super.setUp(); // Llamar al setUp de BaseTest para inicializar em
        emf = EntityManagerUtil.getEntityManagerFactory();
        dao = ProgresoUsuarioDAOFactory.crearDAO();
        
        // Crear usuario
        usuario = new Usuario();
        usuario.setNombreReal("Test User");
        usuario.setNombreUsuario("testuser");
        usuario.setEmail("test@example.com");
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        usuario.setPremium(false);
        
        // Crear curso
        curso = new Curso();
        curso.setTitulo("Curso de Prueba");
        curso.setDescripcion("Curso para probar progreso");
        curso.setCategoria("Test");
        curso.setDificultad(Dificultad.PRINCIPIANTE);
        curso.setCreador(usuario);
        
        // Crear bloque y pregunta
        bloque = new BloqueContenido();
        bloque.setTitulo("Bloque de Prueba");
        bloque.setDescripcion("Bloque para probar progreso");
        bloque.setContenido("Este es el contenido del bloque de prueba.");
        
        pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Es una pregunta de prueba?");
        pregunta.setRespuestaCorrecta(true);
        
        bloque.agregarPregunta(pregunta);
        curso.agregarBloque(bloque);
        
        // Persistir todo
        em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(usuario);
            em.persist(curso);
            em.persist(bloque);
            em.persist(pregunta);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }
    
    private ProgresoUsuario crearProgreso() {
        ProgresoUsuario progreso = new ProgresoUsuario();
        progreso.setUsuario(usuario);
        progreso.setCurso(curso);
        progreso.setCompletado(false);
        progreso.setFechaUltimoAcceso(LocalDateTime.now());
        progreso.setTiempoTotalEstudioMinutos(0);
        return progreso;
    }
    
    @Test
    public void testGuardarYRecuperarProgreso() {
        // Crear progreso
        ProgresoUsuario progreso = crearProgreso();
        
        // Guardar progreso
        ProgresoUsuario guardado = dao.guardar(progreso);
        assertNotNull("El progreso guardado no debería ser null", guardado);
        assertNotNull("El ID del progreso debería haberse generado", guardado.getId());
        
        // Recuperar progreso
        Optional<ProgresoUsuario> recuperado = dao.buscarPorId(guardado.getId());
        assertTrue("Debería existir el progreso", recuperado.isPresent());
        assertEquals("El usuario debería coincidir", usuario.getId(), 
                    recuperado.get().getUsuario().getId());
        assertEquals("El curso debería coincidir", curso.getId(), 
                    recuperado.get().getCurso().getId());
        assertFalse("No debería estar completado", recuperado.get().isCompletado());
        assertNotNull("La fecha de último acceso no debería ser nula", 
                     recuperado.get().getFechaUltimoAcceso());
        assertEquals("El tiempo total de estudio debería ser 0", 0, 
                    recuperado.get().getTiempoTotalEstudioMinutos());
    }
    
    @Test
    public void testActualizarProgreso() {
        // Crear y guardar progreso
        ProgresoUsuario progreso = crearProgreso();
        ProgresoUsuario guardado = dao.guardar(progreso);
        
        // Actualizar progreso
        guardado.setCompletado(true);
        guardado.setFechaCompletado(LocalDateTime.now());
        guardado.setTiempoTotalEstudioMinutos(60);
        
        ProgresoUsuario actualizado = dao.actualizar(guardado);
        assertTrue("El progreso debería estar completado", actualizado.isCompletado());
        assertNotNull("La fecha de completado no debería ser nula", actualizado.getFechaCompletado());
        assertEquals("El tiempo total de estudio debería ser 60", 60, 
                    actualizado.getTiempoTotalEstudioMinutos());
    }
    
    @Test
    public void testEliminarProgreso() {
        // Crear y guardar progreso
        ProgresoUsuario progreso = crearProgreso();
        ProgresoUsuario guardado = dao.guardar(progreso);
        
        // Eliminar progreso
        boolean eliminado = dao.eliminar(guardado.getId());
        assertTrue("El progreso debería haberse eliminado", eliminado);
        
        // Verificar que ya no existe
        Optional<ProgresoUsuario> recuperado = dao.buscarPorId(guardado.getId());
        assertFalse("El progreso no debería existir", recuperado.isPresent());
    }
    
    @Test
    public void testBuscarPorUsuarioYCurso() {
        // Crear y guardar progreso
        ProgresoUsuario progreso = crearProgreso();
        dao.guardar(progreso);
        
        // Buscar por usuario y curso
        Optional<ProgresoUsuario> encontrado = dao.buscarPorUsuarioYCurso(usuario.getId(), curso.getId());
        assertTrue("Debería encontrar el progreso", encontrado.isPresent());
        assertEquals("El usuario debería coincidir", usuario.getId(), 
                    encontrado.get().getUsuario().getId());
        assertEquals("El curso debería coincidir", curso.getId(), 
                    encontrado.get().getCurso().getId());
    }
    
    @Test
    public void testBuscarPorUsuario() {
        // Crear y guardar progresos
        ProgresoUsuario progreso1 = crearProgreso();
        dao.guardar(progreso1);
        
        // Crear otro curso y progreso
        Curso curso2 = new Curso();
        curso2.setTitulo("Curso de Prueba 2");
        curso2.setDescripcion("Segundo curso para probar progreso");
        curso2.setCategoria("Test");
        curso2.setDificultad(Dificultad.INTERMEDIO);
        curso2.setCreador(usuario);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(curso2);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
        
        ProgresoUsuario progreso2 = crearProgreso();
        progreso2.setCurso(curso2);
        dao.guardar(progreso2);
        
        // Buscar progresos del usuario
        List<ProgresoUsuario> progresos = dao.buscarPorUsuario(usuario.getId());
        assertEquals("Debería encontrar 2 progresos", 2, progresos.size());
        assertTrue("Todos los progresos deberían pertenecer al usuario", 
                  progresos.stream().allMatch(p -> p.getUsuario().getId().equals(usuario.getId())));
    }
    
    @Test
    public void testBuscarPorCurso() {
        // Crear y guardar progresos
        ProgresoUsuario progreso1 = crearProgreso();
        dao.guardar(progreso1);
        
        // Crear otro usuario y progreso
        Usuario usuario2 = new Usuario();
        usuario2.setNombreReal("Test User 2");
        usuario2.setNombreUsuario("testuser2");
        usuario2.setEmail("test2@example.com");
        usuario2.setPassword("password123");
        usuario2.setFechaNacimiento(LocalDate.of(1992, 2, 2));
        usuario2.setPremium(false);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(usuario2);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
        
        ProgresoUsuario progreso2 = crearProgreso();
        progreso2.setUsuario(usuario2);
        dao.guardar(progreso2);
        
        // Buscar progresos del curso
        List<ProgresoUsuario> progresos = dao.buscarPorCurso(curso.getId());
        assertEquals("Debería encontrar 2 progresos", 2, progresos.size());
        assertTrue("Todos los progresos deberían pertenecer al curso", 
                  progresos.stream().allMatch(p -> p.getCurso().getId().equals(curso.getId())));
    }
    
    @Test
    public void testBuscarCompletadosPorUsuario() {
        // Crear y guardar progresos
        ProgresoUsuario progreso1 = crearProgreso();
        progreso1.setCompletado(true);
        progreso1.setFechaCompletado(LocalDateTime.now());
        dao.guardar(progreso1);
        
        // Crear otro curso y progreso no completado
        Curso curso2 = new Curso();
        curso2.setTitulo("Curso de Prueba 2");
        curso2.setDescripcion("Segundo curso para probar progreso");
        curso2.setCategoria("Test");
        curso2.setDificultad(Dificultad.INTERMEDIO);
        curso2.setCreador(usuario);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(curso2);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
        
        ProgresoUsuario progreso2 = crearProgreso();
        progreso2.setCurso(curso2);
        dao.guardar(progreso2);
        
        // Buscar progresos completados del usuario
        List<ProgresoUsuario> completados = dao.buscarCompletadosPorUsuario(usuario.getId());
        assertEquals("Debería encontrar 1 progreso completado", 1, completados.size());
        assertTrue("El progreso debería estar completado", completados.get(0).isCompletado());
    }
    
    @Test
    public void testBuscarNoCompletadosPorUsuario() {
        // Crear y guardar progresos
        ProgresoUsuario progreso1 = crearProgreso();
        progreso1.setCompletado(true);
        progreso1.setFechaCompletado(LocalDateTime.now());
        dao.guardar(progreso1);
        
        // Crear otro curso y progreso no completado
        Curso curso2 = new Curso();
        curso2.setTitulo("Curso de Prueba 2");
        curso2.setDescripcion("Segundo curso para probar progreso");
        curso2.setCategoria("Test");
        curso2.setDificultad(Dificultad.INTERMEDIO);
        curso2.setCreador(usuario);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(curso2);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
        
        ProgresoUsuario progreso2 = crearProgreso();
        progreso2.setCurso(curso2);
        dao.guardar(progreso2);
        
        // Buscar progresos no completados del usuario
        List<ProgresoUsuario> noCompletados = dao.buscarNoCompletadosPorUsuario(usuario.getId());
        assertEquals("Debería encontrar 1 progreso no completado", 1, noCompletados.size());
        assertFalse("El progreso no debería estar completado", noCompletados.get(0).isCompletado());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testGuardarProgresoNulo() {
        dao.guardar(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testActualizarProgresoNulo() {
        dao.actualizar(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testEliminarProgresoConIdNulo() {
        dao.eliminar(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testBuscarPorIdNulo() {
        dao.buscarPorId(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testBuscarPorUsuarioYCursoConIdsNulos() {
        dao.buscarPorUsuarioYCurso(null, null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testBuscarPorUsuarioConIdNulo() {
        dao.buscarPorUsuario(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testBuscarPorCursoConIdNulo() {
        dao.buscarPorCurso(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testBuscarCompletadosPorUsuarioConIdNulo() {
        dao.buscarCompletadosPorUsuario(null);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testBuscarNoCompletadosPorUsuarioConIdNulo() {
        dao.buscarNoCompletadosPorUsuario(null);
    }
} 