package um.pds.test;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.*;
import um.pds.dao.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManagerFactory;
import um.pds.util.EntityManagerUtil;
import jakarta.persistence.EntityManager;

public class UsuarioDAOTest extends BaseTest {
    
    private UsuarioDAO dao;
    private EntityManagerFactory emf;
    
    @Before
    public void setUp() {
        super.setUp();
        emf = EntityManagerUtil.getEntityManagerFactory();
        dao = UsuarioDAOFactory.crearDAO();
    }
    
    private Usuario crearUsuario(String nombreReal, String nombreUsuario, String email, 
                               String password, LocalDate fechaNacimiento, boolean premium) {
        Usuario usuario = new Usuario();
        usuario.setNombreReal(nombreReal);
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setEmail(email);
        usuario.setPassword(password);
        usuario.setFechaNacimiento(fechaNacimiento);
        usuario.setPremium(premium);
        // No inicializamos estadísticas aquí, se hará automáticamente
        return usuario;
    }
    
    private Usuario crearUsuarioConNombreUnico(String nombreReal, String nombreUsuario, String email, 
                                             String password, LocalDate fechaNacimiento, boolean premium) {
        return crearUsuario(nombreReal, 
                          nombreUsuario + "_" + System.currentTimeMillis(),
                          email, password, fechaNacimiento, premium);
    }
    
    private Curso crearCurso(String titulo, String descripcion, String categoria, 
                            Dificultad dificultad, Usuario creador) {
        Curso curso = new Curso();
        curso.setTitulo(titulo);
        curso.setDescripcion(descripcion);
        curso.setCategoria(categoria);
        curso.setDificultad(dificultad);
        
        // Crear y agregar un bloque al curso
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("Bloque de prueba");
        bloque.setDescripcion("Descripción del bloque de prueba");
        bloque.setContenido("Este es el contenido del bloque de prueba. Aquí se incluirá el material de estudio detallado para el curso " + titulo + ".");
        
        // Crear y agregar una pregunta para cumplir con la validación
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Es una pregunta de prueba?");
        pregunta.setRespuestaCorrecta(true);
        bloque.agregarPregunta(pregunta);
        
        curso.agregarBloque(bloque);
        
        if (creador != null) {
            creador.agregarCursoCreado(curso);
        }
        
        return curso;
    }
    
    @Test
    public void testGuardarYRecuperarUsuario() {
        // Crear usuario
        Usuario usuario = crearUsuario(
            "Ana Martínez",
            "anamartinez",
            "ana.martinez@example.com",
            "password123",
            LocalDate.of(1992, 3, 15),
            false
        );
        
        // Guardar usuario
        Usuario guardado = dao.guardar(usuario);
        assertNotNull("El usuario guardado no debería ser null", guardado);
        assertNotNull("El ID del usuario debería haberse generado", guardado.getId());
        
        // Recuperar usuario
        Optional<Usuario> recuperado = dao.buscarPorId(guardado.getId());
        assertTrue("Debería existir el usuario", recuperado.isPresent());
        assertEquals("El nombre real debería coincidir", usuario.getNombreReal(), 
                    recuperado.get().getNombreReal());
        assertEquals("El nombre de usuario debería coincidir", usuario.getNombreUsuario(), 
                    recuperado.get().getNombreUsuario());
        assertEquals("El email debería coincidir", usuario.getEmail(), 
                    recuperado.get().getEmail());
        assertEquals("La contraseña debería coincidir", usuario.getPassword(), 
                    recuperado.get().getPassword());
        assertEquals("La fecha de nacimiento debería coincidir", usuario.getFechaNacimiento(), 
                    recuperado.get().getFechaNacimiento());
        assertEquals("El estado premium debería coincidir", usuario.isPremium(), 
                    recuperado.get().isPremium());
        assertNotNull("La fecha de registro no debería ser nula", 
                     recuperado.get().getFechaRegistro());
    }
    
    @Test
    public void testActualizarUsuario() {
        // Crear y guardar usuario
        Usuario usuario = crearUsuario(
            "Pedro Sánchez",
            "pedrosanchez",
            "pedro.sanchez@example.com",
            "password123",
            LocalDate.of(1985, 7, 20),
            false
        );
        Usuario guardado = dao.guardar(usuario);
        
        // Actualizar usuario
        String nuevoNombreReal = "Pedro Sánchez García";
        String nuevoEmail = "pedro.sanchez.garcia@example.com";
        String nuevaPassword = "nuevaPassword123";
        boolean nuevoPremium = true;
        
        guardado.setNombreReal(nuevoNombreReal);
        guardado.setEmail(nuevoEmail);
        guardado.setPassword(nuevaPassword);
        guardado.setPremium(nuevoPremium);
        
        Usuario actualizado = dao.actualizar(guardado);
        assertEquals("El nombre real debería haberse actualizado", nuevoNombreReal, 
                    actualizado.getNombreReal());
        assertEquals("El email debería haberse actualizado", nuevoEmail, 
                    actualizado.getEmail());
        assertEquals("La contraseña debería haberse actualizado", nuevaPassword, 
                    actualizado.getPassword());
        assertEquals("El estado premium debería haberse actualizado", nuevoPremium, 
                    actualizado.isPremium());
    }
    
    @Test
    public void testEliminarUsuario() {
        // Crear y guardar usuario
        Usuario usuario = crearUsuario(
            "Laura Torres",
            "lauratorres",
            "laura.torres@example.com",
            "password123",
            LocalDate.of(1995, 11, 30),
            true
        );
        Usuario guardado = dao.guardar(usuario);
        
        // Eliminar usuario
        boolean eliminado = dao.eliminar(guardado.getId());
        assertTrue("El usuario debería haberse eliminado", eliminado);
        
        // Verificar que ya no existe
        Optional<Usuario> recuperado = dao.buscarPorId(guardado.getId());
        assertFalse("El usuario no debería existir", recuperado.isPresent());
    }
    
    @Test
    public void testBuscarPorNombreUsuario() {
        String nombreUsuario = "miguelrodriguez";
        // Crear y guardar usuario
        Usuario usuario = crearUsuario(
            "Miguel Rodríguez",
            nombreUsuario,
            "miguel.rodriguez@example.com",
            "password123",
            LocalDate.of(1988, 4, 25),
            false
        );
        dao.guardar(usuario);
        
        // Buscar por nombre de usuario
        Optional<Usuario> encontrado = dao.buscarPorNombreUsuario(nombreUsuario);
        assertTrue("Debería encontrar el usuario", encontrado.isPresent());
        assertEquals("El nombre de usuario debería coincidir", nombreUsuario, 
                    encontrado.get().getNombreUsuario());
    }
    
    @Test
    public void testBuscarPorEmail() {
        // Crear y guardar usuario
        Usuario usuario = crearUsuario(
            "Sofía García",
            "sofiagarcia",
            "sofia.garcia@example.com",
            "password123",
            LocalDate.of(1993, 9, 10),
            true
        );
        dao.guardar(usuario);
        
        // Buscar por email
        Optional<Usuario> encontrado = dao.buscarPorEmail("sofia.garcia@example.com");
        assertTrue("Debería encontrar el usuario", encontrado.isPresent());
        assertEquals("El email debería coincidir", "sofia.garcia@example.com", 
                    encontrado.get().getEmail());
    }
    
    @Test
    public void testBuscarPorNombreReal() {
        // Crear y guardar usuarios
        Usuario usuario1 = crearUsuario(
            "Juan Pérez Martínez",
            "juanperez",
            "juan.perez@example.com",
            "password123",
            LocalDate.of(1990, 1, 1),
            false
        );
        Usuario usuario2 = crearUsuario(
            "María Pérez López",
            "mariaperez",
            "maria.perez@example.com",
            "password123",
            LocalDate.of(1992, 2, 2),
            true
        );
        dao.guardar(usuario1);
        dao.guardar(usuario2);
        
        // Buscar por nombre real
        List<Usuario> encontrados = dao.buscarPorNombreReal("Pérez");
        assertEquals("Debería encontrar 2 usuarios", 2, encontrados.size());
    }
    
    @Test
    public void testBuscarPremium() {
        // Crear y guardar usuarios con nombres únicos
        Usuario usuario1 = crearUsuarioConNombreUnico(
            "Premium User 1",
            "premium1",
            "premium1@example.com",
            "password123",
            LocalDate.of(1990, 1, 1),
            true
        );
        Usuario usuario2 = crearUsuarioConNombreUnico(
            "Regular User",
            "regular1",
            "regular1@example.com",
            "password123",
            LocalDate.of(1992, 2, 2),
            false
        );
        Usuario usuario3 = crearUsuarioConNombreUnico(
            "Premium User 2",
            "premium2",
            "premium2@example.com",
            "password123",
            LocalDate.of(1994, 3, 3),
            true
        );
        
        // Guardar usuarios en una sola transacción
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(usuario1);
            em.persist(usuario2);
            em.persist(usuario3);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
        
        // Buscar usuarios premium
        List<Usuario> premium = dao.buscarPremium();
        assertEquals("Debería encontrar 2 usuarios premium", 2, premium.size());
        assertTrue("Todos deberían ser premium", 
                  premium.stream().allMatch(Usuario::isPremium));
    }
    
    @Test
    public void testBuscarCreadores() {
        // Crear usuarios
        Usuario creador1 = crearUsuario(
            "Creador 1",
            "creador1",
            "creador1@example.com",
            "password123",
            LocalDate.of(1990, 1, 1),
            true
        );
        Usuario creador2 = crearUsuario(
            "Creador 2",
            "creador2",
            "creador2@example.com",
            "password123",
            LocalDate.of(1992, 2, 2),
            true
        );
        Usuario noCreador = crearUsuario(
            "No Creador",
            "nocreador",
            "nocreador@example.com",
            "password123",
            LocalDate.of(1994, 3, 3),
            false
        );
        
        // Crear y guardar cursos
        Curso curso1 = crearCurso("Curso 1", "Descripción 1", "Categoría 1", 
                                Dificultad.PRINCIPIANTE, creador1);
        Curso curso2 = crearCurso("Curso 2", "Descripción 2", "Categoría 2", 
                                Dificultad.INTERMEDIO, creador1);
        Curso curso3 = crearCurso("Curso 3", "Descripción 3", "Categoría 3", 
                                Dificultad.AVANZADO, creador2);
        
        // Guardar usuarios y cursos
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(creador1);
            em.persist(creador2);
            em.persist(noCreador);
            em.persist(curso1);
            em.persist(curso2);
            em.persist(curso3);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
        
        // Buscar creadores
        List<Usuario> creadores = dao.buscarCreadores();
        assertEquals("Debería encontrar 2 creadores", 2, creadores.size());
        assertTrue("Todos deberían tener cursos creados", 
                  creadores.stream().allMatch(u -> !u.getCursosCreados().isEmpty()));
    }
    
    @Test
    public void testBuscarInscritosEnCurso() {
        // Crear usuarios
        Usuario creador = crearUsuario(
            "Creador",
            "creador",
            "creador@example.com",
            "password123",
            LocalDate.of(1990, 1, 1),
            true
        );
        Usuario inscrito1 = crearUsuario(
            "Inscrito 1",
            "inscrito1",
            "inscrito1@example.com",
            "password123",
            LocalDate.of(1992, 2, 2),
            true
        );
        Usuario inscrito2 = crearUsuario(
            "Inscrito 2",
            "inscrito2",
            "inscrito2@example.com",
            "password123",
            LocalDate.of(1994, 3, 3),
            false
        );
        
        // Crear curso
        Curso curso = crearCurso("Curso Test", "Descripción Test", "Categoría Test", 
                               Dificultad.INTERMEDIO, creador);
        
        // Inscribir usuarios
        inscrito1.inscribirseEnCurso(curso);
        inscrito2.inscribirseEnCurso(curso);
        
        // Guardar usuarios
        dao.guardar(creador);
        dao.guardar(inscrito1);
        dao.guardar(inscrito2);
        
        // Buscar inscritos
        List<Usuario> inscritos = dao.buscarInscritosEnCurso(curso.getId());
        assertEquals("Debería encontrar 2 inscritos", 2, inscritos.size());
        assertTrue("Todos deberían estar inscritos en el curso", 
                  inscritos.stream().allMatch(u -> u.getCursosInscritos().contains(curso)));
    }
    
    @Test
    public void testBuscarTodos() {
        // Crear y guardar varios usuarios con nombres únicos
        Usuario usuario1 = crearUsuarioConNombreUnico(
            "Usuario 1",
            "usuario1",
            "usuario1@example.com",
            "password123",
            LocalDate.of(1990, 1, 1),
            false
        );
        Usuario usuario2 = crearUsuarioConNombreUnico(
            "Usuario 2",
            "usuario2",
            "usuario2@example.com",
            "password123",
            LocalDate.of(1992, 2, 2),
            true
        );
        Usuario usuario3 = crearUsuarioConNombreUnico(
            "Usuario 3",
            "usuario3",
            "usuario3@example.com",
            "password123",
            LocalDate.of(1994, 3, 3),
            false
        );
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(usuario1);
            em.persist(usuario2);
            em.persist(usuario3);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
        
        // Buscar todos los usuarios
        List<Usuario> todos = dao.buscarTodos();
        assertEquals("Debería encontrar exactamente 3 usuarios", 3, todos.size());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testGuardarUsuarioConNombreUsuarioDuplicado() {
        String nombreUsuario = "usuarioDuplicado";
        
        // Crear y guardar primer usuario
        Usuario usuario1 = crearUsuario(
            "Usuario 1",
            nombreUsuario,
            "usuario1@example.com",
            "password123",
            LocalDate.of(1990, 1, 1),
            false
        );
        dao.guardar(usuario1);
        
        // Intentar guardar segundo usuario con mismo nombre de usuario
        Usuario usuario2 = crearUsuario(
            "Usuario 2",
            nombreUsuario,
            "usuario2@example.com",
            "password123",
            LocalDate.of(1992, 2, 2),
            true
        );
        dao.guardar(usuario2);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testGuardarUsuarioConEmailDuplicado() {
        // Crear y guardar primer usuario
        Usuario usuario1 = crearUsuario(
            "Usuario 1",
            "usuario1",
            "email.duplicado@example.com",
            "password123",
            LocalDate.of(1990, 1, 1),
            false
        );
        dao.guardar(usuario1);
        
        // Intentar guardar segundo usuario con mismo email
        Usuario usuario2 = crearUsuario(
            "Usuario 2",
            "usuario2",
            "email.duplicado@example.com",
            "password123",
            LocalDate.of(1992, 2, 2),
            true
        );
        dao.guardar(usuario2);
    }
} 