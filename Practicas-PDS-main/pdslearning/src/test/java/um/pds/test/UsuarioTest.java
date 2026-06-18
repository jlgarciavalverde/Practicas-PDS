package um.pds.test;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.*;
import java.time.LocalDate;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import um.pds.util.EntityManagerUtil;

public class UsuarioTest extends BaseTest {
    
    private EntityManagerFactory emf;
    
    @Before
    public void setUp() {
        emf = EntityManagerUtil.getEntityManagerFactory();
    }
    
    @Test
    public void testCrearUsuario() {
        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setNombreReal("Juan Pérez");
        usuario.setNombreUsuario("juanperez");
        usuario.setEmail("juan.perez@example.com");
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        usuario.setPremium(false);

        // Verificar atributos
        assertEquals("El nombre real debería coincidir", "Juan Pérez", usuario.getNombreReal());
        assertEquals("El nombre de usuario debería coincidir", "juanperez", usuario.getNombreUsuario());
        assertEquals("El email debería coincidir", "juan.perez@example.com", usuario.getEmail());
        assertEquals("La contraseña debería coincidir", "password123", usuario.getPassword());
        assertEquals("La fecha de nacimiento debería coincidir", 
                    LocalDate.of(1990, 1, 1), usuario.getFechaNacimiento());
        assertFalse("No debería ser premium", usuario.isPremium());

        // Persistir y verificar fecha de registro
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(usuario);
            em.getTransaction().commit();
            
            // Recargar el usuario para verificar la fecha de registro
            em.clear();
            Usuario usuarioRecargado = em.find(Usuario.class, usuario.getId());
            assertNotNull("La fecha de registro no debería ser nula", usuarioRecargado.getFechaRegistro());
            assertTrue("La fecha de registro debería ser anterior o igual a la actual", 
                      usuarioRecargado.getFechaRegistro().isBefore(java.time.LocalDateTime.now().plusSeconds(1)));
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNombreRealVacio() {
        Usuario usuario = new Usuario();
        usuario.setNombreReal("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNombreRealDemasiadoCorto() {
        Usuario usuario = new Usuario();
        usuario.setNombreReal("A");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNombreUsuarioVacio() {
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNombreUsuarioDemasiadoCorto() {
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario("ab");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEmailVacio() {
        Usuario usuario = new Usuario();
        usuario.setEmail("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEmailInvalido() {
        Usuario usuario = new Usuario();
        usuario.setEmail("emailinvalido");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPasswordVacia() {
        Usuario usuario = new Usuario();
        usuario.setPassword("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPasswordDemasiadoCorta() {
        Usuario usuario = new Usuario();
        usuario.setPassword("1234567");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFechaNacimientoNula() {
        Usuario usuario = new Usuario();
        usuario.setFechaNacimiento(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFechaNacimientoFutura() {
        Usuario usuario = new Usuario();
        usuario.setFechaNacimiento(LocalDate.now().plusDays(1));
    }

    @Test
    public void testAgregarYEliminarCursoCreado() {
        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setNombreReal("María García");
        usuario.setNombreUsuario("mariagarcia");
        usuario.setEmail("maria.garcia@example.com");
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(1995, 5, 15));
        usuario.setPremium(false);

        // Crear curso
        Curso curso = new Curso();
        curso.setTitulo("Java Básico");
        curso.setDescripcion("Aprende los fundamentos de Java");
        curso.setCategoria("Programación");
        curso.setDificultad(Dificultad.PRINCIPIANTE);

        // Crear y agregar un bloque al curso
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("Introducción a Java");
        bloque.setDescripcion("Conceptos básicos de Java");
        bloque.setContenido("Java es un lenguaje de programación orientado a objetos que permite crear aplicaciones multiplataforma. En este bloque aprenderemos los conceptos fundamentales de Java y la programación orientada a objetos.");
        
        // Crear y agregar una pregunta para cumplir con la validación
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Java es un lenguaje orientado a objetos?");
        pregunta.setRespuestaCorrecta(true);
        bloque.agregarPregunta(pregunta);
        
        curso.agregarBloque(bloque);

        // Agregar curso creado
        usuario.agregarCursoCreado(curso);
        assertEquals("Debería tener un curso creado", 1, usuario.getCursosCreados().size());
        assertEquals("El creador del curso debería ser el usuario", usuario, curso.getCreador());

        // Eliminar curso creado
        usuario.eliminarCursoCreado(curso);
        assertEquals("No debería tener cursos creados", 0, usuario.getCursosCreados().size());
        assertNull("El creador del curso debería ser null", curso.getCreador());
    }

    @Test
    public void testInscribirseYDarseDeBajaDeCurso() {
        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setNombreReal("Carlos López");
        usuario.setNombreUsuario("carloslopez");
        usuario.setEmail("carlos.lopez@example.com");
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(1988, 8, 20));
        usuario.setPremium(true);

        // Crear curso
        Curso curso = new Curso();
        curso.setTitulo("Python Avanzado");
        curso.setDescripcion("Aprende conceptos avanzados de Python");
        curso.setCategoria("Programación");
        curso.setDificultad(Dificultad.AVANZADO);

        // Crear y agregar un bloque al curso
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("Decoradores en Python");
        bloque.setDescripcion("Aprende a usar decoradores");
        bloque.setContenido("Los decoradores en Python son una forma poderosa de modificar el comportamiento de funciones o clases. En este bloque aprenderemos cómo crear y usar decoradores para mejorar nuestro código.");
        
        // Crear y agregar una pregunta para cumplir con la validación
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Los decoradores son funciones que modifican otras funciones?");
        pregunta.setRespuestaCorrecta(true);
        bloque.agregarPregunta(pregunta);
        
        curso.agregarBloque(bloque);

        // Inscribirse en el curso
        usuario.inscribirseEnCurso(curso);
        assertEquals("Debería estar inscrito en un curso", 1, usuario.getCursosInscritos().size());

        // Darse de baja del curso
        usuario.darseDeBajaDeCurso(curso);
        assertEquals("No debería estar inscrito en ningún curso", 0, usuario.getCursosInscritos().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAgregarCursoCreadoNulo() {
        Usuario usuario = new Usuario();
        usuario.setNombreReal("Test User");
        usuario.setNombreUsuario("testuser");
        usuario.setEmail("test@example.com");
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(2000, 1, 1));
        usuario.agregarCursoCreado(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEliminarCursoCreadoNulo() {
        Usuario usuario = new Usuario();
        usuario.setNombreReal("Test User");
        usuario.setNombreUsuario("testuser");
        usuario.setEmail("test@example.com");
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(2000, 1, 1));
        usuario.eliminarCursoCreado(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInscribirseEnCursoNulo() {
        Usuario usuario = new Usuario();
        usuario.setNombreReal("Test User");
        usuario.setNombreUsuario("testuser");
        usuario.setEmail("test@example.com");
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(2000, 1, 1));
        usuario.inscribirseEnCurso(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDarseDeBajaDeCursoNulo() {
        Usuario usuario = new Usuario();
        usuario.setNombreReal("Test User");
        usuario.setNombreUsuario("testuser");
        usuario.setEmail("test@example.com");
        usuario.setPassword("password123");
        usuario.setFechaNacimiento(LocalDate.of(2000, 1, 1));
        usuario.darseDeBajaDeCurso(null);
    }
} 