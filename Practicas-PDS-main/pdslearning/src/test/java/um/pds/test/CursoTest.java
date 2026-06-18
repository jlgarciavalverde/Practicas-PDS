package um.pds.test;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.*;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.time.LocalDateTime;
import java.time.LocalDate;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import um.pds.util.EntityManagerUtil;

public class CursoTest extends BaseTest {
    
    private EntityManagerFactory emf;
    
    @Before
    public void setUp() {
        emf = EntityManagerUtil.getEntityManagerFactory();
    }
    
    @Test
    public void testCrearCurso() {
        // Crear usuario creador
        Usuario creador = new Usuario();
        creador.setNombreReal("Test User");
        creador.setNombreUsuario("testuser");
        creador.setEmail("test@example.com");
        creador.setPassword("password123");
        creador.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        creador.setPremium(false);

        // Persistir el creador primero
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

        // Crear bloque de contenido
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("Introducción a Java");
        bloque.setDescripcion("Conceptos básicos de Java y programación orientada a objetos");
        bloque.setContenido("Java es un lenguaje de programación orientado a objetos que permite crear aplicaciones multiplataforma. En este bloque aprenderemos los conceptos fundamentales de Java y la programación orientada a objetos.");
        
        // Crear y agregar una pregunta para cumplir con la validación
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Java es un lenguaje orientado a objetos?");
        pregunta.setRespuestaCorrecta(true);
        bloque.agregarPregunta(pregunta);

        // Crear curso
        Curso curso = new Curso();
        curso.setTitulo("Java para Principiantes");
        curso.setDescripcion("Aprende los fundamentos de Java desde cero");
        curso.setCategoria("Programación");
        curso.setDificultad(Dificultad.PRINCIPIANTE);
        curso.setBloques(new HashSet<>(Arrays.asList(bloque)));
        curso.setCreador(creador); // Asignar el creador

        // Verificar atributos
        assertEquals("El título debería coincidir", "Java para Principiantes", curso.getTitulo());
        assertEquals("La descripción debería coincidir", "Aprende los fundamentos de Java desde cero", curso.getDescripcion());
        assertEquals("La categoría debería coincidir", "Programación", curso.getCategoria());
        assertEquals("La dificultad debería coincidir", Dificultad.PRINCIPIANTE, curso.getDificultad());
        assertEquals("Debería tener un bloque", 1, curso.getBloques().size());
        assertEquals("El creador debería coincidir", creador, curso.getCreador());

        // Persistir y verificar fechas
        em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(curso);
            em.getTransaction().commit();
            
            // Recargar el curso para verificar las fechas
            em.clear();
            Curso cursoRecargado = em.find(Curso.class, curso.getId());
            assertNotNull("La fecha de creación no debería ser nula", cursoRecargado.getFechaCreacion());
            assertNotNull("La fecha de actualización no debería ser nula", cursoRecargado.getFechaActualizacion());
            assertTrue("La fecha de creación debería ser anterior o igual a la actual", 
                      cursoRecargado.getFechaCreacion().isBefore(LocalDateTime.now().plusSeconds(1)));
            assertTrue("La fecha de actualización debería ser anterior o igual a la actual", 
                      cursoRecargado.getFechaActualizacion().isBefore(LocalDateTime.now().plusSeconds(1)));
            assertNotNull("El creador no debería ser nulo", cursoRecargado.getCreador());
            assertEquals("El creador debería coincidir", creador.getId(), cursoRecargado.getCreador().getId());
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTituloVacio() {
        Curso curso = new Curso();
        curso.setTitulo("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTituloDemasiadoCorto() {
        Curso curso = new Curso();
        curso.setTitulo("AB");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDescripcionVacia() {
        Curso curso = new Curso();
        curso.setDescripcion("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDescripcionDemasiadoCorta() {
        Curso curso = new Curso();
        curso.setDescripcion("Corta");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCategoriaVacia() {
        Curso curso = new Curso();
        curso.setCategoria("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDificultadNula() {
        Curso curso = new Curso();
        curso.setDificultad(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBloquesVacios() {
        Curso curso = new Curso();
        curso.setBloques(new HashSet<>());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBloquesNulos() {
        Curso curso = new Curso();
        curso.setBloques(null);
    }

    @Test
    public void testAgregarYEliminarBloque() {
        // Crear curso
        Curso curso = new Curso();
        curso.setTitulo("Java Avanzado");
        curso.setDescripcion("Conceptos avanzados de Java y programación orientada a objetos");
        curso.setCategoria("Programación");
        curso.setDificultad(Dificultad.AVANZADO);

        // Crear bloque
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("Patrones de Diseño");
        bloque.setDescripcion("Aprende los patrones de diseño más comunes en Java");
        bloque.setContenido("Los patrones de diseño son soluciones reutilizables a problemas comunes en el desarrollo de software. En este bloque aprenderemos los patrones de diseño más utilizados en Java y cómo implementarlos correctamente.");
        
        // Crear y agregar una pregunta para cumplir con la validación
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿El patrón Singleton garantiza una única instancia?");
        pregunta.setRespuestaCorrecta(true);
        bloque.agregarPregunta(pregunta);

        // Agregar bloque
        curso.agregarBloque(bloque);
        assertEquals("Debería tener un bloque", 1, curso.getBloques().size());

        // Eliminar bloque
        curso.eliminarBloque(bloque);
        assertEquals("No debería tener bloques", 0, curso.getBloques().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAgregarBloqueNulo() {
        Curso curso = new Curso();
        curso.setTitulo("Java Básico");
        curso.setDescripcion("Conceptos básicos de Java");
        curso.setCategoria("Programación");
        curso.setDificultad(Dificultad.PRINCIPIANTE);
        curso.agregarBloque(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEliminarBloqueNulo() {
        Curso curso = new Curso();
        curso.setTitulo("Java Básico");
        curso.setDescripcion("Conceptos básicos de Java");
        curso.setCategoria("Programación");
        curso.setDificultad(Dificultad.PRINCIPIANTE);
        curso.eliminarBloque(null);
    }
} 