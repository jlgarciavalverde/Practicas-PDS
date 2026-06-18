package um.pds.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import um.pds.model.Curso;
import um.pds.model.Dificultad;
import um.pds.model.BloqueContenido;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.NoResultException;
import um.pds.util.SessionManager;
import jakarta.persistence.EntityTransaction;
import um.pds.model.ProgresoUsuario;


/**
 * Implementación del DAO de cursos.
 * Proporciona la lógica para todas las operaciones CRUD y búsquedas específicas.
 */
public class CursoDAOImpl implements CursoDAO {
    private final EntityManagerFactory emf;

    public CursoDAOImpl(EntityManagerFactory emf) {
        this.emf = emf;
    }

    private EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    @Override
    public Curso guardar(Curso curso) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            
            // Si el curso tiene bloques, asegurarse de que estén en el contexto de persistencia
            if (curso.getBloques() != null && !curso.getBloques().isEmpty()) {
                java.util.Set<BloqueContenido> bloquesPersistidos = curso.getBloques().stream()
                    .map(bloque -> {
                        if (bloque.getId() == null) {
                            em.persist(bloque);
                            return bloque;
                        } else {
                            return em.merge(bloque);
                        }
                    })
                    .collect(java.util.stream.Collectors.toSet());
                curso.setBloques(bloquesPersistidos);
            }
            
            // Persistir o hacer merge del curso según corresponda
            Curso cursoGuardado;
            if (curso.getId() == null) {
                em.persist(curso);
                cursoGuardado = curso;
            } else {
                cursoGuardado = em.merge(curso);
            }
            
            em.getTransaction().commit();
            return cursoGuardado;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al guardar el curso: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public Curso actualizar(Curso curso) {
        if (curso == null) {
            throw new IllegalArgumentException("El curso no puede ser null");
        }
        if (curso.getId() == null) {
            throw new IllegalArgumentException("El curso debe tener un ID para ser actualizado");
        }

        return SessionManager.executeInTransaction(emf, em -> {
            try {
                // Cargar el curso existente con sus colecciones
                Curso cursoExistente = em.createQuery(
                    "SELECT c FROM Curso c LEFT JOIN FETCH c.bloques WHERE c.id = :id", 
                    Curso.class)
                    .setParameter("id", curso.getId())
                    .getSingleResult();

                // Actualizar los campos básicos
                cursoExistente.setTitulo(curso.getTitulo());
                cursoExistente.setDescripcion(curso.getDescripcion());
                cursoExistente.setCategoria(curso.getCategoria());
                cursoExistente.setDificultad(curso.getDificultad());
                
                // Asegurarse de que el creador esté en el contexto de persistencia actual
                if (curso.getCreador() != null && curso.getCreador().getId() != null) {
                    if (!em.contains(curso.getCreador())) {
                        // Si el creador no está en la sesión, obtenemos una referencia manejada
                        cursoExistente.setCreador(em.getReference(um.pds.model.Usuario.class, curso.getCreador().getId()));
                    } else {
                        // Si ya está en la sesión, lo usamos directamente
                        cursoExistente.setCreador(curso.getCreador());
                    }
                }

                // Manejar los bloques - agregar los nuevos sin eliminar los existentes
                if (curso.getBloques() != null) {
                    // Asegurarse de que todos los bloques estén en el contexto de persistencia
                    for (BloqueContenido bloque : curso.getBloques()) {
                        BloqueContenido bloquePersistido;
                        if (bloque.getId() == null) {
                            em.persist(bloque);
                            bloquePersistido = bloque;
                        } else {
                            bloquePersistido = em.merge(bloque);
                        }
                        // Solo agregar si no existe ya
                        if (!cursoExistente.getBloques().contains(bloquePersistido)) {
                            cursoExistente.agregarBloque(bloquePersistido);
                        }
                    }
                }

                return cursoExistente;
            } catch (NoResultException e) {
                throw new IllegalArgumentException("No existe un curso con el ID: " + curso.getId());
            }
        });
    }

    @Override
    public boolean eliminar(Long id) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            
            Curso curso = em.find(Curso.class, id);
            if (curso == null) {
                return false;
            }
            
            em.remove(curso);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al eliminar el curso: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Curso> buscarPorId(Long id) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            // Usar JPQL para hacer fetch join de los bloques
            Curso curso = em.createQuery(
                "SELECT c FROM Curso c LEFT JOIN FETCH c.bloques WHERE c.id = :id", 
                Curso.class)
                .setParameter("id", id)
                .getSingleResult();
            em.getTransaction().commit();
            return Optional.ofNullable(curso);
        } catch (NoResultException e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            return Optional.empty();
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al buscar curso por ID: " + e.getMessage(), e);
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    @Override
    public List<Curso> buscarTodos() {
        EntityManager em = getEntityManager();
        try {
            // Usar JOIN FETCH para cargar los bloques y evitar LazyInitializationException
            return em.createQuery(
                "SELECT DISTINCT c FROM Curso c LEFT JOIN FETCH c.bloques", 
                Curso.class)
                .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Curso> buscarPorTitulo(String titulo) {
        EntityManager em = getEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Curso> cq = cb.createQuery(Curso.class);
            Root<Curso> root = cq.from(Curso.class);
            
            cq.select(root)
              .where(cb.like(cb.lower(root.get("titulo")), "%" + titulo.toLowerCase() + "%"));
            
            return em.createQuery(cq).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Curso> buscarPorCategoria(String categoria) {
        EntityManager em = getEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Curso> cq = cb.createQuery(Curso.class);
            Root<Curso> root = cq.from(Curso.class);
            
            cq.select(root)
              .where(cb.equal(cb.lower(root.get("categoria")), categoria.toLowerCase()));
            
            return em.createQuery(cq).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Curso> buscarPorDificultad(Dificultad dificultad) {
        EntityManager em = getEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Curso> cq = cb.createQuery(Curso.class);
            Root<Curso> root = cq.from(Curso.class);
            
            cq.select(root)
              .where(cb.equal(root.get("dificultad"), dificultad));
            
            return em.createQuery(cq).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Curso> buscarPorBloqueContenido(Long bloqueId) {
        EntityManager em = getEntityManager();
        try {
            String jpql = "SELECT c FROM Curso c JOIN c.bloques b WHERE b.id = :bloqueId";
            return em.createQuery(jpql, Curso.class)
                    .setParameter("bloqueId", bloqueId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Curso> buscarPorIdConPreguntas(Long id) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            
            // Usar JPQL para hacer fetch join de los bloques y sus preguntas
            Curso curso = em.createQuery(
                "SELECT DISTINCT c FROM Curso c " +
                "LEFT JOIN FETCH c.bloques b " +
                "LEFT JOIN FETCH b.preguntas p " +
                "WHERE c.id = :id", 
                Curso.class)
                .setParameter("id", id)
                .getSingleResult();

            // Inicializar opciones de preguntas de opción múltiple
            for (var bloque : curso.getBloques()) {
                for (var pregunta : bloque.getPreguntas()) {
                    if (pregunta instanceof um.pds.model.PreguntaOpcionMultiple) {
                        ((um.pds.model.PreguntaOpcionMultiple) pregunta).getOpciones().size();
                    }
                }
            }
            
            em.getTransaction().commit();
            return Optional.ofNullable(curso);
        } catch (NoResultException e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            return Optional.empty();
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al buscar curso por ID con preguntas: " + e.getMessage(), e);
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    @Override
    public Optional<Curso> buscarPorIdConUsuariosInscritos(Long id) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            
            // Usar JPQL para hacer fetch join de los usuarios inscritos y los bloques
            Curso curso = em.createQuery(
                "SELECT DISTINCT c FROM Curso c " +
                "LEFT JOIN FETCH c.usuariosInscritos " +
                "LEFT JOIN FETCH c.bloques b " +
                "LEFT JOIN FETCH b.preguntas " +
                "WHERE c.id = :id", 
                Curso.class)
                .setParameter("id", id)
                .getSingleResult();

            // Inicializar opciones de preguntas de opción múltiple
            for (var bloque : curso.getBloques()) {
                for (var pregunta : bloque.getPreguntas()) {
                    if (pregunta instanceof um.pds.model.PreguntaOpcionMultiple) {
                        ((um.pds.model.PreguntaOpcionMultiple) pregunta).getOpciones().size();
                    }
                }
            }
            
            em.getTransaction().commit();
            return Optional.ofNullable(curso);
        } catch (NoResultException e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            return Optional.empty();
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al buscar curso por ID con usuarios inscritos: " + e.getMessage(), e);
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    /**
     * Ejecuta una operación dentro de una transacción.
     * @param <T> El tipo de retorno de la operación
     * @param em El EntityManager a usar
     * @param operacion La operación a ejecutar
     * @return El resultado de la operación
     */
    private <T> T ejecutarEnTransaccion(EntityManager em, java.util.function.Supplier<T> operacion) {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T resultado = operacion.get();
            tx.commit();
            return resultado;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    @Override
    public void actualizarProgreso(ProgresoUsuario progreso) {
        ProgresoUsuarioDAO progresoDAO = ProgresoUsuarioDAOFactory.crearDAO();
        progresoDAO.actualizar(progreso);
    }
} 