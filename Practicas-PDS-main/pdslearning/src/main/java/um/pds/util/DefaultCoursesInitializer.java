package um.pds.util;

import um.pds.model.*;
import um.pds.dao.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.Arrays;
import java.util.List;

public class DefaultCoursesInitializer {
    private static final List<Curso> DEFAULT_COURSES = Arrays.asList(
        createCurso(
            "Introducción a la Programación",
            "Aprende los fundamentos de la programación desde cero",
            "Programación",
            Dificultad.PRINCIPIANTE,
            Arrays.asList(
                createBloque(
                    "¿Qué es la Programación?",
                    "Introducción a los conceptos básicos de la programación",
                    "La programación es el proceso de crear un conjunto de instrucciones que le dicen a una computadora cómo realizar una tarea. La programación puede hacerse usando una variedad de lenguajes de programación, como JavaScript, Python y C++.",
                    Arrays.asList(
                        createPreguntaVF("¿La programación es el proceso de crear instrucciones para computadoras?", true),
                        createPreguntaVF("¿Solo existe un lenguaje de programación?", false),
                        createPreguntaVF("¿Python es un lenguaje de programación?", true)
                    )
                ),
                createBloque(
                    "Variables y Tipos de Datos",
                    "Aprende sobre variables y los diferentes tipos de datos",
                    "Las variables son contenedores para almacenar valores de datos. En programación, existen diferentes tipos de datos como números enteros, decimales, texto (strings) y booleanos.",
                    Arrays.asList(
                        createPreguntaVF("¿Las variables son contenedores para almacenar datos?", true),
                        createPreguntaVF("¿Los strings son un tipo de dato numérico?", false),
                        createPreguntaVF("¿Los booleanos solo pueden ser true o false?", true)
                    )
                )
            )
        ),
        createCurso(
            "Estructuras de Datos Básicas",
            "Aprende sobre arrays, listas y otras estructuras de datos fundamentales",
            "Programación",
            Dificultad.INTERMEDIO,
            Arrays.asList(
                createBloque(
                    "Arrays y Listas",
                    "Introducción a las estructuras de datos lineales",
                    "Los arrays y las listas son estructuras de datos que permiten almacenar múltiples valores en una sola variable. Los arrays tienen un tamaño fijo, mientras que las listas pueden crecer o disminuir dinámicamente.",
                    Arrays.asList(
                        createPreguntaVF("¿Los arrays tienen un tamaño fijo?", true),
                        createPreguntaVF("¿Las listas pueden cambiar de tamaño?", true),
                        createPreguntaVF("¿Los arrays y las listas son estructuras de datos no lineales?", false)
                    )
                ),
                createBloque(
                    "Pilas y Colas",
                    "Estructuras de datos LIFO y FIFO",
                    "Las pilas (LIFO - Last In First Out) y las colas (FIFO - First In First Out) son estructuras de datos que siguen principios específicos de inserción y eliminación de elementos.",
                    Arrays.asList(
                        createPreguntaVF("¿En una pila, el último elemento en entrar es el primero en salir?", true),
                        createPreguntaVF("¿En una cola, el primer elemento en entrar es el último en salir?", false),
                        createPreguntaVF("¿Las pilas y colas son estructuras de datos lineales?", true)
                    )
                )
            )
        ),
        createCurso(
            "Algoritmos de Ordenamiento",
            "Aprende los algoritmos más comunes para ordenar datos",
            "Algoritmos",
            Dificultad.AVANZADO,
            Arrays.asList(
                createBloque(
                    "Bubble Sort",
                    "El algoritmo de ordenamiento más simple",
                    "Bubble Sort es un algoritmo de ordenamiento simple que compara elementos adyacentes y los intercambia si están en el orden incorrecto. Aunque es fácil de implementar, no es eficiente para grandes conjuntos de datos.",
                    Arrays.asList(
                        createPreguntaVF("¿Bubble Sort compara elementos adyacentes?", true),
                        createPreguntaVF("¿Bubble Sort es el algoritmo más eficiente para grandes conjuntos de datos?", false),
                        createPreguntaVF("¿Bubble Sort es un algoritmo de ordenamiento estable?", true)
                    )
                ),
                createBloque(
                    "Quick Sort",
                    "Un algoritmo de ordenamiento eficiente",
                    "Quick Sort es un algoritmo de ordenamiento eficiente que utiliza la estrategia divide y vencerás. Selecciona un elemento como pivote y particiona el array alrededor del pivote.",
                    Arrays.asList(
                        createPreguntaVF("¿Quick Sort utiliza la estrategia divide y vencerás?", true),
                        createPreguntaVF("¿Quick Sort siempre selecciona el primer elemento como pivote?", false),
                        createPreguntaVF("¿Quick Sort es más eficiente que Bubble Sort en promedio?", true)
                    )
                )
            )
        )
    );

    private static Curso createCurso(String titulo, String descripcion, String categoria, 
                                   Dificultad dificultad, List<BloqueContenido> bloques) {
        Curso curso = new Curso();
        curso.setTitulo(titulo);
        curso.setDescripcion(descripcion);
        curso.setCategoria(categoria);
        curso.setDificultad(dificultad);
        
        for (BloqueContenido bloque : bloques) {
            curso.agregarBloque(bloque);
        }
        
        return curso;
    }

    private static BloqueContenido createBloque(String titulo, String descripcion, 
                                              String contenido, List<Pregunta> preguntas) {
        BloqueContenido bloque = new BloqueContenido();
        bloque.setTitulo(titulo);
        bloque.setDescripcion(descripcion);
        bloque.setContenido(contenido);
        
        for (Pregunta pregunta : preguntas) {
            bloque.agregarPregunta(pregunta);
        }
        
        return bloque;
    }

    private static PreguntaVerdaderoFalso createPreguntaVF(String enunciado, boolean respuestaCorrecta) {
        PreguntaVerdaderoFalso pregunta = new PreguntaVerdaderoFalso();
        pregunta.setEnunciado(enunciado);
        pregunta.setRespuestaCorrecta(respuestaCorrecta);
        return pregunta;
    }

    public static void initializeDefaultCourses(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        CursoDAO cursoDAO = CursoDAOFactory.crearDAO();
        
        try {
            em.getTransaction().begin();
            
            // Verificar si ya existen cursos
            if (cursoDAO.buscarTodos().isEmpty()) {
                // Crear un usuario administrador para los cursos por defecto
                Usuario admin = new Usuario();
                admin.setNombreReal("Administrador");
                admin.setNombreUsuario("admin");
                admin.setEmail("admin@pdslearning.com");
                admin.setPassword("admin123");
                admin.setFechaNacimiento(java.time.LocalDate.of(2000, 1, 1));
                admin.setPremium(true);
                
                em.persist(admin);
                
                // Guardar los cursos por defecto
                for (Curso curso : DEFAULT_COURSES) {
                    curso.setCreador(admin);
                    em.persist(curso);
                }
            }
            
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al inicializar cursos por defecto", e);
        } finally {
            em.close();
        }
    }
} 