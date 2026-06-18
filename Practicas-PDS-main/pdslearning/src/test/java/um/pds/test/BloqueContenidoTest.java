package um.pds.test;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import um.pds.model.*;
import um.pds.dao.*;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import um.pds.util.EntityManagerUtil;

public class BloqueContenidoTest extends BaseTest {
    
    private BloqueContenidoDAO dao;
    private EntityManagerFactory emf;
    
    @Before
    public void setUp() {
        emf = EntityManagerUtil.getEntityManagerFactory();
        dao = BloqueContenidoDAOFactory.crearDAO();
    }
    
    @Test
    public void testCrearBloqueContenido() {
        // Crear preguntas
        PreguntaVerdaderoFalso preguntaVF = new PreguntaVerdaderoFalso();
        preguntaVF.setEnunciado("¿Java es un lenguaje orientado a objetos?");
        preguntaVF.setRespuestaCorrecta(true);

        PreguntaCompletar preguntaComp = new PreguntaCompletar();
        preguntaComp.setEnunciado("Java es un lenguaje de programación ___");
        preguntaComp.setRespuestaCorrecta("orientado a objetos");

        // Crear bloque de contenido
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("Introducción a Java");
        bloque.setDescripcion("Conceptos básicos de Java y programación orientada a objetos");
        bloque.setContenido("Java es un lenguaje de programación orientado a objetos que permite crear aplicaciones multiplataforma. En este bloque aprenderemos los conceptos fundamentales de Java y la programación orientada a objetos.");
        bloque.setPreguntas(new HashSet<>(Arrays.asList(preguntaVF, preguntaComp)));

        // Guardar usando el DAO
        BloqueContenido guardado = dao.guardar(bloque);
        assertNotNull("El bloque guardado no debería ser null", guardado);
        assertNotNull("El ID del bloque debería haberse generado", guardado.getId());

        // Verificar persistencia usando EntityManager para asegurar la carga de la colección
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            BloqueContenido recuperado = em.find(BloqueContenido.class, guardado.getId());
            // Forzar la carga de la colección
            recuperado.getPreguntas().size();
            em.getTransaction().commit();
            
            assertNotNull("El bloque debería existir en la base de datos", recuperado);
            assertEquals("El título debería coincidir", bloque.getTitulo(), recuperado.getTitulo());
            assertEquals("La descripción debería coincidir", bloque.getDescripcion(), recuperado.getDescripcion());
            assertEquals("El contenido debería coincidir", bloque.getContenido(), recuperado.getContenido());
            assertEquals("El número de preguntas debería coincidir", 2, recuperado.getPreguntas().size());
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }

    @Test
    public void testAgregarYEliminarPregunta() {
        // Crear bloque
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("Test de Preguntas");
        bloque.setDescripcion("Bloque para probar agregar y eliminar preguntas");
        bloque.setContenido("Este es un bloque de prueba para verificar la funcionalidad de agregar y eliminar preguntas. El contenido es necesario para la validación.");

        // Crear pregunta
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Java es un lenguaje compilado?");
        pregunta.setRespuestaCorrecta(true);

        // Agregar pregunta
        bloque.agregarPregunta(pregunta);
        assertEquals("Debería tener una pregunta", 1, bloque.getPreguntas().size());

        // Guardar el bloque
        BloqueContenido guardado = dao.guardar(bloque);
        assertNotNull("El bloque guardado no debería ser null", guardado);

        // Eliminar pregunta
        bloque.eliminarPregunta(pregunta);
        assertEquals("No debería tener preguntas", 0, bloque.getPreguntas().size());

        // Actualizar el bloque
        BloqueContenido actualizado = dao.actualizar(bloque);
        assertEquals("El bloque actualizado no debería tener preguntas", 0, actualizado.getPreguntas().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTituloVacio() {
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTituloDemasiadoCorto() {
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("AB");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDescripcionVacia() {
        BloqueContenido bloque = new BloqueContenido();
        bloque.setDescripcion("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDescripcionDemasiadoCorta() {
        BloqueContenido bloque = new BloqueContenido();
        bloque.setDescripcion("Corta");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPreguntasVacias() {
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("Test");
        bloque.setDescripcion("Descripción de prueba");
        bloque.setPreguntas(new HashSet<>());
    }

    @Test
    public void testActualizarBloque() {
        // Crear bloque inicial
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("Título Original");
        bloque.setDescripcion("Descripción original del bloque de contenido");
        bloque.setContenido("Contenido original del bloque de contenido. Este es el material de estudio inicial.");
        
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado("¿Java es un lenguaje orientado a objetos?");
        pregunta.setRespuestaCorrecta(true);
        bloque.agregarPregunta(pregunta);

        // Guardar usando el DAO
        BloqueContenido guardado = dao.guardar(bloque);
        assertNotNull("El bloque guardado no debería ser null", guardado);

        // Actualizar bloque
        String nuevoTitulo = "Título Actualizado";
        String nuevaDescripcion = "Nueva descripción del bloque de contenido";
        String nuevoContenido = "Nuevo contenido del bloque de contenido. Este es el material de estudio actualizado.";
        guardado.setTitulo(nuevoTitulo);
        guardado.setDescripcion(nuevaDescripcion);
        guardado.setContenido(nuevoContenido);

        // Actualizar usando el DAO
        BloqueContenido actualizado = dao.actualizar(guardado);
        assertEquals("El título debería haberse actualizado", nuevoTitulo, actualizado.getTitulo());
        assertEquals("La descripción debería haberse actualizado", nuevaDescripcion, actualizado.getDescripcion());
        assertEquals("El contenido debería haberse actualizado", nuevoContenido, actualizado.getContenido());
    }

    @Test
    public void testBuscarPorTitulo() {
        // Crear y guardar bloques de prueba
        BloqueContenido bloque1 = new BloqueContenido();
        bloque1.setTitulo("Java Básico");
        bloque1.setDescripcion("Conceptos básicos de Java");
        bloque1.setContenido("Contenido del bloque Java Básico. Aquí se explican los conceptos fundamentales de Java.");
        dao.guardar(bloque1);

        BloqueContenido bloque2 = new BloqueContenido();
        bloque2.setTitulo("Java Avanzado");
        bloque2.setDescripcion("Conceptos avanzados de Java");
        bloque2.setContenido("Contenido del bloque Java Avanzado. Aquí se explican los conceptos avanzados de Java.");
        dao.guardar(bloque2);

        // Buscar por título
        List<BloqueContenido> resultados = dao.buscarPorTitulo("Java");
        assertEquals("Debería encontrar 2 bloques", 2, resultados.size());

        resultados = dao.buscarPorTitulo("Básico");
        assertEquals("Debería encontrar 1 bloque", 1, resultados.size());
        assertEquals("El título debería coincidir", "Java Básico", resultados.get(0).getTitulo());
    }

    @Test
    public void testBuscarPorDescripcion() {
        // Crear y guardar bloques de prueba
        BloqueContenido bloque1 = new BloqueContenido();
        bloque1.setTitulo("Bloque 1");
        bloque1.setDescripcion("Conceptos básicos de programación");
        bloque1.setContenido("Contenido del Bloque 1. Aquí se explican los conceptos básicos de programación.");
        dao.guardar(bloque1);

        BloqueContenido bloque2 = new BloqueContenido();
        bloque2.setTitulo("Bloque 2");
        bloque2.setDescripcion("Conceptos avanzados de programación");
        bloque2.setContenido("Contenido del Bloque 2. Aquí se explican los conceptos avanzados de programación.");
        dao.guardar(bloque2);

        // Buscar por descripción
        List<BloqueContenido> resultados = dao.buscarPorDescripcion("programación");
        assertEquals("Debería encontrar 2 bloques", 2, resultados.size());

        resultados = dao.buscarPorDescripcion("básicos");
        assertEquals("Debería encontrar 1 bloque", 1, resultados.size());
        assertEquals("La descripción debería coincidir", "Conceptos básicos de programación", resultados.get(0).getDescripcion());
    }

    @Test
    public void testEliminarBloque() {
        // Crear y guardar un bloque
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo("Bloque a eliminar");
        bloque.setDescripcion("Este bloque será eliminado");
        bloque.setContenido("Contenido del bloque que será eliminado. Este es un bloque de prueba.");
        BloqueContenido guardado = dao.guardar(bloque);

        // Eliminar el bloque
        boolean eliminado = dao.eliminar(guardado.getId());
        assertTrue("El bloque debería haberse eliminado", eliminado);

        // Verificar que ya no existe
        Optional<BloqueContenido> recuperado = dao.buscarPorId(guardado.getId());
        assertFalse("El bloque no debería existir", recuperado.isPresent());
    }

    @Test
    public void testBuscarTodos() {
        // Crear y guardar varios bloques
        BloqueContenido bloque1 = new BloqueContenido();
        bloque1.setTitulo("Bloque 1");
        bloque1.setDescripcion("Descripción 1");
        bloque1.setContenido("Contenido del Bloque 1. Este es el primer bloque de prueba.");
        dao.guardar(bloque1);

        BloqueContenido bloque2 = new BloqueContenido();
        bloque2.setTitulo("Bloque 2");
        bloque2.setDescripcion("Descripción 2");
        bloque2.setContenido("Contenido del Bloque 2. Este es el segundo bloque de prueba.");
        dao.guardar(bloque2);

        // Buscar todos los bloques
        List<BloqueContenido> todos = dao.buscarTodos();
        assertTrue("Debería haber al menos 2 bloques", todos.size() >= 2);
    }
} 