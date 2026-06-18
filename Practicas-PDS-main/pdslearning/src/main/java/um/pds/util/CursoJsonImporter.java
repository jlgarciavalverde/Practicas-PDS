package um.pds.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import um.pds.model.*;
import um.pds.dao.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

public class CursoJsonImporter {
    private static class JsonCurso {
        public String titulo;
        public String descripcion;
        public String categoria;
        public String dificultad;
        public List<JsonBloque> bloques;
    }

    private static class JsonBloque {
        public String titulo;
        public String descripcion;
        public String contenido;
        public List<JsonPregunta> preguntas;
    }

    private static class JsonPregunta {
        public String tipo;
        public String enunciado;
        public boolean respuestaCorrecta;
        public List<String> opciones;
        public List<String> respuestasCorrectas;
    }

    private final ObjectMapper objectMapper;
    private final EntityManagerFactory emf;
    private final CursoDAO cursoDAO;
    private final Usuario creador;

    public CursoJsonImporter(EntityManagerFactory emf, Usuario creador) {
        this.emf = emf;
        this.cursoDAO = CursoDAOFactory.crearDAO();
        this.creador = creador;
        
        // Configurar ObjectMapper
        this.objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * Importa un curso desde un archivo JSON.
     * @param jsonFile El archivo JSON a importar
     * @return El curso importado
     * @throws IOException Si hay un error al leer el archivo
     * @throws IllegalArgumentException Si el formato del JSON no es válido
     */
    public Curso importarCurso(File jsonFile) throws IOException, IllegalArgumentException {
        // Leer y validar el JSON
        JsonCurso jsonCurso = objectMapper.readValue(jsonFile, JsonCurso.class);
        validarJsonCurso(jsonCurso);

        // Crear el curso
        Curso curso = new Curso();
        curso.setTitulo(jsonCurso.titulo);
        curso.setDescripcion(jsonCurso.descripcion);
        curso.setCategoria(jsonCurso.categoria);
        curso.setDificultad(Dificultad.valueOf(jsonCurso.dificultad.toUpperCase()));
        curso.setCreador(creador);

        // Crear y agregar bloques
        for (JsonBloque jsonBloque : jsonCurso.bloques) {
            BloqueContenido bloque = new BloqueContenido();
            bloque.setTitulo(jsonBloque.titulo);
            bloque.setDescripcion(jsonBloque.descripcion);
            bloque.setContenido(jsonBloque.contenido);

            // Crear y agregar preguntas
            for (JsonPregunta jsonPregunta : jsonBloque.preguntas) {
                Pregunta pregunta = crearPregunta(jsonPregunta);
                bloque.agregarPregunta(pregunta);
            }

            curso.agregarBloque(bloque);
        }

        // Guardar el curso en la base de datos
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(curso);
            em.getTransaction().commit();
            return curso;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new IllegalArgumentException("Error al guardar el curso: " + e.getMessage());
        } finally {
            em.close();
        }
    }

    private void validarJsonCurso(JsonCurso jsonCurso) throws IllegalArgumentException {
        List<String> errores = new ArrayList<>();

        if (jsonCurso.titulo == null || jsonCurso.titulo.trim().isEmpty()) {
            errores.add("El título del curso no puede estar vacío");
        }
        if (jsonCurso.descripcion == null || jsonCurso.descripcion.trim().isEmpty()) {
            errores.add("La descripción del curso no puede estar vacía");
        }
        if (jsonCurso.categoria == null || jsonCurso.categoria.trim().isEmpty()) {
            errores.add("La categoría del curso no puede estar vacía");
        }
        if (jsonCurso.dificultad == null || jsonCurso.dificultad.trim().isEmpty()) {
            errores.add("La dificultad del curso no puede estar vacía");
        } else {
            try {
                Dificultad.valueOf(jsonCurso.dificultad.toUpperCase());
            } catch (IllegalArgumentException e) {
                errores.add("La dificultad debe ser una de: PRINCIPIANTE, INTERMEDIO, AVANZADO");
            }
        }
        if (jsonCurso.bloques == null || jsonCurso.bloques.isEmpty()) {
            errores.add("El curso debe tener al menos un bloque");
        } else {
            for (int i = 0; i < jsonCurso.bloques.size(); i++) {
                JsonBloque bloque = jsonCurso.bloques.get(i);
                if (bloque.titulo == null || bloque.titulo.trim().isEmpty()) {
                    errores.add("El bloque " + (i + 1) + " debe tener un título");
                }
                if (bloque.contenido == null || bloque.contenido.trim().isEmpty()) {
                    errores.add("El bloque " + (i + 1) + " debe tener contenido");
                }
                if (bloque.preguntas == null || bloque.preguntas.isEmpty()) {
                    errores.add("El bloque " + (i + 1) + " debe tener al menos una pregunta");
                } else {
                    for (int j = 0; j < bloque.preguntas.size(); j++) {
                        JsonPregunta pregunta = bloque.preguntas.get(j);
                        if (pregunta.tipo == null || pregunta.tipo.trim().isEmpty()) {
                            errores.add("La pregunta " + (j + 1) + " del bloque " + (i + 1) + 
                                      " debe tener un tipo");
                        }
                        if (pregunta.enunciado == null || pregunta.enunciado.trim().isEmpty()) {
                            errores.add("La pregunta " + (j + 1) + " del bloque " + (i + 1) + 
                                      " debe tener un enunciado");
                        }
                    }
                }
            }
        }

        if (!errores.isEmpty()) {
            throw new IllegalArgumentException("Errores en el formato del JSON:\n" + 
                String.join("\n", errores));
        }
    }

    private Pregunta crearPregunta(JsonPregunta jsonPregunta) throws IllegalArgumentException {
        switch (jsonPregunta.tipo.toUpperCase()) {
            case "VERDADERO_FALSO":
                if (jsonPregunta.opciones != null || jsonPregunta.respuestasCorrectas != null) {
                    throw new IllegalArgumentException("Las preguntas de verdadero/falso no deben tener opciones ni respuestas múltiples");
                }
                PreguntaVerdaderoFalso preguntaVF = new PreguntaVerdaderoFalso();
                preguntaVF.setEnunciado(jsonPregunta.enunciado);
                preguntaVF.setRespuestaCorrecta(jsonPregunta.respuestaCorrecta);
                return preguntaVF;

            case "OPCION_MULTIPLE":
                if (jsonPregunta.opciones == null || jsonPregunta.opciones.isEmpty()) {
                    throw new IllegalArgumentException("Las preguntas de opción múltiple deben tener opciones");
                }
                if (jsonPregunta.respuestasCorrectas == null || jsonPregunta.respuestasCorrectas.isEmpty()) {
                    throw new IllegalArgumentException("Las preguntas de opción múltiple deben tener respuestas correctas");
                }
                PreguntaOpcionMultiple preguntaOM = new PreguntaOpcionMultiple();
                preguntaOM.setEnunciado(jsonPregunta.enunciado);
                preguntaOM.setOpciones(jsonPregunta.opciones);
                int indiceCorrecto = jsonPregunta.opciones.indexOf(jsonPregunta.respuestasCorrectas.get(0));
                if (indiceCorrecto == -1) {
                    throw new IllegalArgumentException("La respuesta correcta debe estar entre las opciones disponibles");
                }
                preguntaOM.setIndiceOpcionCorrecta(indiceCorrecto);
                return preguntaOM;

            case "COMPLETAR":
                if (jsonPregunta.respuestasCorrectas == null || jsonPregunta.respuestasCorrectas.isEmpty()) {
                    throw new IllegalArgumentException("Las preguntas de completar deben tener respuestas correctas");
                }
                PreguntaCompletar preguntaComp = new PreguntaCompletar();
                preguntaComp.setEnunciado(jsonPregunta.enunciado);
                preguntaComp.setRespuestaCorrecta(jsonPregunta.respuestasCorrectas.get(0));
                return preguntaComp;

            case "FLASHCARD":
                PreguntaFlashcard preguntaFlash = new PreguntaFlashcard();
                preguntaFlash.setEnunciado(jsonPregunta.enunciado);
                preguntaFlash.setRespuesta(jsonPregunta.respuestaCorrecta ? "Verdadero" : "Falso");
                return preguntaFlash;

            default:
                throw new IllegalArgumentException("Tipo de pregunta no válido: " + jsonPregunta.tipo);
        }
    }

    /**
     * Genera un archivo JSON de ejemplo con la estructura esperada.
     * @param outputFile El archivo donde se guardará el ejemplo
     * @throws IOException Si hay un error al escribir el archivo
     */
    public static void generarEjemploJson(File outputFile) throws IOException {
        Map<String, Object> ejemplo = new HashMap<>();
        ejemplo.put("titulo", "Ejemplo de Curso");
        ejemplo.put("descripcion", "Este es un curso de ejemplo para mostrar la estructura del JSON");
        ejemplo.put("categoria", "Programación");
        ejemplo.put("dificultad", "PRINCIPIANTE");

        List<Map<String, Object>> bloques = new ArrayList<>();
        Map<String, Object> bloque = new HashMap<>();
        bloque.put("titulo", "Bloque de Ejemplo");
        bloque.put("descripcion", "Este es un bloque de ejemplo");
        bloque.put("contenido", "Este es el contenido del bloque de ejemplo.");

        List<Map<String, Object>> preguntas = new ArrayList<>();
        
        // Pregunta de verdadero/falso
        Map<String, Object> preguntaVF = new HashMap<>();
        preguntaVF.put("tipo", "VERDADERO_FALSO");
        preguntaVF.put("enunciado", "¿Es una pregunta de ejemplo?");
        preguntaVF.put("respuestaCorrecta", true);
        preguntas.add(preguntaVF);

        // Pregunta de opción múltiple
        Map<String, Object> preguntaOM = new HashMap<>();
        preguntaOM.put("tipo", "OPCION_MULTIPLE");
        preguntaOM.put("enunciado", "Selecciona las opciones correctas:");
        preguntaOM.put("opciones", List.of("Opción 1", "Opción 2", "Opción 3", "Opción 4"));
        preguntaOM.put("respuestasCorrectas", List.of("Opción 1", "Opción 3"));
        preguntas.add(preguntaOM);

        // Pregunta de completar
        Map<String, Object> preguntaComp = new HashMap<>();
        preguntaComp.put("tipo", "COMPLETAR");
        preguntaComp.put("enunciado", "Completa la frase: La programación es ___");
        preguntaComp.put("respuestasCorrectas", List.of("divertida", "interesante", "útil"));
        preguntas.add(preguntaComp);

        // Pregunta flashcard
        Map<String, Object> preguntaFlash = new HashMap<>();
        preguntaFlash.put("tipo", "FLASHCARD");
        preguntaFlash.put("enunciado", "¿Qué es una variable?");
        preguntaFlash.put("respuestaCorrecta", true);
        preguntas.add(preguntaFlash);

        bloque.put("preguntas", preguntas);
        bloques.add(bloque);
        ejemplo.put("bloques", bloques);

        // Escribir el ejemplo en el archivo
        ObjectMapper mapper = new ObjectMapper();
        mapper.writerWithDefaultPrettyPrinter().writeValue(outputFile, ejemplo);
    }
} 