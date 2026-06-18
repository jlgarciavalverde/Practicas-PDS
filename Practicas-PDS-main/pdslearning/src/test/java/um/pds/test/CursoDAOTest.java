package um.pds.test;

import org.junit.Before;
import org.junit.Test;
import org.junit.After;
import static org.junit.Assert.*;
import um.pds.model.*;
import um.pds.dao.*;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import um.pds.util.EntityManagerUtil;
import java.time.LocalDate;

public class CursoDAOTest extends BaseTest {
    
    private CursoDAO cursoDAO;
    private BloqueContenidoDAO bloqueDAO;
    private EntityManagerFactory emf;
    
    @Before
    public void setUp() {
        super.setUp();
        emf = EntityManagerUtil.getEntityManagerFactory();
        cursoDAO = CursoDAOFactory.crearDAO();
        bloqueDAO = BloqueContenidoDAOFactory.crearDAO();
    }
    
    @After
    public void tearDown() {
        // Limpieza centralizada en BaseTest
    }
    
    private BloqueContenido crearYGuardarBloque(String titulo, String descripcion) {
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo(titulo);
        bloque.setDescripcion(descripcion);
        bloque.setContenido("Este es el contenido del bloque " + titulo + ". " + descripcion + " Aquí se incluirá el material de estudio detallado.");
        
        // Crear y agregar una pregunta para cumplir con la validación
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Es una pregunta de prueba?");
        pregunta.setRespuestaCorrecta(true);
        bloque.agregarPregunta(pregunta);
        
        return bloqueDAO.guardar(bloque);
    }
    
    private Curso crearCurso(String titulo, String descripcion, String categoria, Dificultad dificultad, Usuario creador, BloqueContenido... bloques) {
        Curso curso = new Curso();
        curso.setTitulo(titulo);
        curso.setDescripcion(descripcion);
        curso.setCategoria(categoria);
        curso.setDificultad(dificultad);
        curso.setCreador(creador);
        
        if (bloques != null && bloques.length > 0) {
            for (BloqueContenido bloque : bloques) {
                curso.agregarBloque(bloque);
            }
        }
        
        return curso;
    }
    
    @Test
    public void testGuardarYRecuperarCurso() {
        // Crear y guardar un usuario creador
        Usuario creador = new Usuario();
        creador.setNombreReal("Test User");
        creador.setNombreUsuario("testuser");
        creador.setEmail("test@example.com");
        creador.setPassword("password123");
        creador.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        creador.setPremium(false);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(creador);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }

        // Crear y guardar un bloque primero
        BloqueContenido bloque = crearYGuardarBloque("Bloque de prueba", "Descripción del bloque de prueba");
        
        // Crear curso con el bloque
        Curso curso = crearCurso(
            "Curso de Java",
            "Aprende Java desde cero",
            "Programación",
            Dificultad.PRINCIPIANTE,
            creador,
            bloque
        );
        
        // Guardar el curso
        Curso guardado = cursoDAO.guardar(curso);
        assertNotNull("El curso guardado no debería ser null", guardado);
        assertNotNull("El ID del curso debería haberse generado", guardado.getId());
        
        // Recuperar el curso
        Optional<Curso> recuperado = cursoDAO.buscarPorId(guardado.getId());
        assertTrue("El curso debería existir en la base de datos", recuperado.isPresent());
        
        Curso cursoRecuperado = recuperado.get();
        assertEquals("El título debería coincidir", curso.getTitulo(), cursoRecuperado.getTitulo());
        assertEquals("La descripción debería coincidir", curso.getDescripcion(), cursoRecuperado.getDescripcion());
        assertEquals("La categoría debería coincidir", curso.getCategoria(), cursoRecuperado.getCategoria());
        assertEquals("La dificultad debería coincidir", curso.getDificultad(), cursoRecuperado.getDificultad());
        assertEquals("El número de bloques debería coincidir", 1, cursoRecuperado.getBloques().size());
    }
    
    @Test
    public void testActualizarCurso() {
        // Crear y guardar un usuario creador
        Usuario creador = new Usuario();
        creador.setNombreReal("Test User");
        creador.setNombreUsuario("testuser");
        creador.setEmail("test@example.com");
        creador.setPassword("password123");
        creador.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        creador.setPremium(false);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(creador);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }

        // Crear y guardar un bloque primero
        BloqueContenido bloque = crearYGuardarBloque("Bloque original", "Descripción original");
        
        // Crear y guardar curso inicial
        Curso curso = crearCurso(
            "Curso Original",
            "Descripción original",
            "Categoría Original",
            Dificultad.PRINCIPIANTE,
            creador,
            bloque
        );
        Curso guardado = cursoDAO.guardar(curso);
        
        // Crear un nuevo bloque
        BloqueContenido nuevoBloque = crearYGuardarBloque("Nuevo bloque", "Nueva descripción");
        
        // Actualizar curso - mantener el bloque original y agregar el nuevo
        guardado.setTitulo("Curso Actualizado");
        guardado.setDescripcion("Nueva descripción");
        guardado.setCategoria("Nueva Categoría");
        guardado.setDificultad(Dificultad.INTERMEDIO);
        // No limpiar los bloques existentes, solo agregar el nuevo
        guardado.agregarBloque(nuevoBloque);
        
        Curso actualizado = cursoDAO.actualizar(guardado);
        assertEquals("El título debería haberse actualizado", "Curso Actualizado", actualizado.getTitulo());
        assertEquals("La descripción debería haberse actualizado", "Nueva descripción", actualizado.getDescripcion());
        assertEquals("La categoría debería haberse actualizado", "Nueva Categoría", actualizado.getCategoria());
        assertEquals("La dificultad debería haberse actualizado", Dificultad.INTERMEDIO, actualizado.getDificultad());
        assertEquals("Debería tener 2 bloques", 2, actualizado.getBloques().size());
    }
    
    @Test
    public void testEliminarCurso() {
        // Crear y guardar un usuario creador
        Usuario creador = new Usuario();
        creador.setNombreReal("Test User");
        creador.setNombreUsuario("testuser");
        creador.setEmail("test@example.com");
        creador.setPassword("password123");
        creador.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        creador.setPremium(false);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(creador);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }

        // Crear y guardar un bloque primero
        BloqueContenido bloque = crearYGuardarBloque("Bloque a eliminar", "Descripción del bloque");
        
        // Crear y guardar curso
        Curso curso = crearCurso(
            "Curso a eliminar",
            "Este curso será eliminado",
            "Categoría",
            Dificultad.PRINCIPIANTE,
            creador,
            bloque
        );
        Curso guardado = cursoDAO.guardar(curso);
        
        // Eliminar el curso
        boolean eliminado = cursoDAO.eliminar(guardado.getId());
        assertTrue("El curso debería haberse eliminado", eliminado);
        
        // Verificar que ya no existe
        Optional<Curso> recuperado = cursoDAO.buscarPorId(guardado.getId());
        assertFalse("El curso no debería existir", recuperado.isPresent());
    }
    
    @Test
    public void testBuscarPorTitulo() {
        // Crear y guardar un usuario creador
        Usuario creador = new Usuario();
        creador.setNombreReal("Test User");
        creador.setNombreUsuario("testuser");
        creador.setEmail("test@example.com");
        creador.setPassword("password123");
        creador.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        creador.setPremium(false);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(creador);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }

        // Crear y guardar bloques primero
        BloqueContenido bloque1 = crearYGuardarBloque("Bloque 1", "Descripción 1");
        BloqueContenido bloque2 = crearYGuardarBloque("Bloque 2", "Descripción 2");
        
        // Crear y guardar cursos
        Curso curso1 = crearCurso("Java Básico", "Curso básico de Java", "Programación", Dificultad.PRINCIPIANTE, creador, bloque1);
        Curso curso2 = crearCurso("Java Avanzado", "Curso avanzado de Java", "Programación", Dificultad.AVANZADO, creador, bloque2);
        
        cursoDAO.guardar(curso1);
        cursoDAO.guardar(curso2);
        
        // Buscar por título
        List<Curso> resultados = cursoDAO.buscarPorTitulo("Java");
        assertEquals("Debería encontrar 2 cursos", 2, resultados.size());
        
        resultados = cursoDAO.buscarPorTitulo("Básico");
        assertEquals("Debería encontrar 1 curso", 1, resultados.size());
        assertEquals("El título debería coincidir", "Java Básico", resultados.get(0).getTitulo());
    }
    
    @Test
    public void testBuscarPorCategoria() {
        // Crear y guardar un usuario creador
        Usuario creador = new Usuario();
        creador.setNombreReal("Test User");
        creador.setNombreUsuario("testuser");
        creador.setEmail("test@example.com");
        creador.setPassword("password123");
        creador.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        creador.setPremium(false);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(creador);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }

        // Crear y guardar bloques primero
        BloqueContenido bloque1 = crearYGuardarBloque("Bloque 1", "Descripción 1");
        BloqueContenido bloque2 = crearYGuardarBloque("Bloque 2", "Descripción 2");
        
        // Crear y guardar cursos
        Curso curso1 = crearCurso("Curso 1", "Descripción 1", "Programación", Dificultad.PRINCIPIANTE, creador, bloque1);
        Curso curso2 = crearCurso("Curso 2", "Descripción 2", "Diseño", Dificultad.INTERMEDIO, creador, bloque2);
        
        cursoDAO.guardar(curso1);
        cursoDAO.guardar(curso2);
        
        // Buscar por categoría
        List<Curso> resultados = cursoDAO.buscarPorCategoria("Programación");
        assertEquals("Debería encontrar 1 curso", 1, resultados.size());
        assertEquals("La categoría debería coincidir", "Programación", resultados.get(0).getCategoria());
    }
    
    @Test
    public void testBuscarPorDificultad() {
        // Crear y guardar un usuario creador
        Usuario creador = new Usuario();
        creador.setNombreReal("Test User");
        creador.setNombreUsuario("testuser");
        creador.setEmail("test@example.com");
        creador.setPassword("password123");
        creador.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        creador.setPremium(false);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(creador);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }

        // Crear y guardar bloques primero
        BloqueContenido bloque1 = crearYGuardarBloque("Bloque 1", "Descripción 1");
        BloqueContenido bloque2 = crearYGuardarBloque("Bloque 2", "Descripción 2");
        
        // Crear y guardar cursos
        Curso curso1 = crearCurso("Curso 1", "Descripción 1", "Categoría 1", Dificultad.PRINCIPIANTE, creador, bloque1);
        Curso curso2 = crearCurso("Curso 2", "Descripción 2", "Categoría 2", Dificultad.PRINCIPIANTE, creador, bloque2);
        
        cursoDAO.guardar(curso1);
        cursoDAO.guardar(curso2);
        
        // Buscar por dificultad
        List<Curso> resultados = cursoDAO.buscarPorDificultad(Dificultad.PRINCIPIANTE);
        assertEquals("Debería encontrar 2 cursos", 2, resultados.size());
    }
    
    @Test
    public void testBuscarPorBloqueContenido() {
        // Crear y guardar un usuario creador
        Usuario creador = new Usuario();
        creador.setNombreReal("Test User");
        creador.setNombreUsuario("testuser");
        creador.setEmail("test@example.com");
        creador.setPassword("password123");
        creador.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        creador.setPremium(false);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(creador);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }

        // Crear y guardar un bloque
        BloqueContenido bloque = crearYGuardarBloque("Bloque compartido", "Descripción del bloque");
        
        // Crear y guardar cursos que comparten el bloque
        Curso curso1 = crearCurso("Curso 1", "Descripción 1", "Categoría 1", Dificultad.PRINCIPIANTE, creador, bloque);
        Curso curso2 = crearCurso("Curso 2", "Descripción 2", "Categoría 2", Dificultad.INTERMEDIO, creador, bloque);
        
        cursoDAO.guardar(curso1);
        cursoDAO.guardar(curso2);
        
        // Buscar cursos que contienen el bloque
        List<Curso> resultados = cursoDAO.buscarPorBloqueContenido(bloque.getId());
        assertEquals("Debería encontrar 2 cursos", 2, resultados.size());
    }
    
    @Test
    public void testBuscarTodos() {
        // Crear y guardar un usuario creador
        Usuario creador = new Usuario();
        creador.setNombreReal("Test User");
        creador.setNombreUsuario("testuser");
        creador.setEmail("test@example.com");
        creador.setPassword("password123");
        creador.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        creador.setPremium(false);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(creador);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }

        // Crear y guardar bloques primero
        BloqueContenido bloque1 = crearYGuardarBloque("Bloque 1", "Descripción 1");
        BloqueContenido bloque2 = crearYGuardarBloque("Bloque 2", "Descripción 2");
        
        // Crear y guardar cursos
        Curso curso1 = crearCurso("Curso 1", "Descripción 1", "Categoría 1", Dificultad.PRINCIPIANTE, creador, bloque1);
        Curso curso2 = crearCurso("Curso 2", "Descripción 2", "Categoría 2", Dificultad.INTERMEDIO, creador, bloque2);
        
        cursoDAO.guardar(curso1);
        cursoDAO.guardar(curso2);
        
        // Buscar todos los cursos
        List<Curso> todos = cursoDAO.buscarTodos();
        assertTrue("Debería haber al menos 2 cursos", todos.size() >= 2);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testActualizarCursoInexistente() {
        // Crear y guardar un usuario creador
        Usuario creador = new Usuario();
        creador.setNombreReal("Test User");
        creador.setNombreUsuario("testuser");
        creador.setEmail("test@example.com");
        creador.setPassword("password123");
        creador.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        creador.setPremium(false);
        
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(creador);
            em.getTransaction().commit();
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }

        Curso curso = new Curso();
        curso.setId(999L); // ID que no existe
        curso.setTitulo("Curso Inexistente");
        curso.setDescripcion("Este curso no existe en la base de datos");
        curso.setCategoria("Test");
        curso.setDificultad(Dificultad.PRINCIPIANTE);
        curso.setCreador(creador);
        
        // Crear y agregar un bloque válido
        BloqueContenido bloque = crearYGuardarBloque("Bloque Test", "Descripción Test");
        curso.agregarBloque(bloque);
        
        cursoDAO.actualizar(curso);
    }
} 