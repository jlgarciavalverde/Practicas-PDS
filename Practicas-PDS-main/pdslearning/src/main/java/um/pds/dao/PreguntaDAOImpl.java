package um.pds.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import um.pds.model.Pregunta;
import java.util.List;
import java.util.Optional;

/**
 * Implementación base del DAO de preguntas.
 * Proporciona la lógica común para todas las operaciones CRUD.
 */
public abstract class PreguntaDAOImpl implements PreguntaDAO {
    protected final EntityManagerFactory emf;

    protected PreguntaDAOImpl(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public Pregunta guardar(Pregunta pregunta) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(pregunta);
            em.getTransaction().commit();
            return pregunta;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al guardar la pregunta: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public Pregunta actualizar(Pregunta pregunta) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (em.find(pregunta.getClass(), pregunta.getId()) == null) {
                throw new IllegalArgumentException("La pregunta con ID " + pregunta.getId() + " no existe");
            }
            Pregunta preguntaActualizada = em.merge(pregunta);
            em.getTransaction().commit();
            return preguntaActualizada;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al actualizar la pregunta: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean eliminar(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Pregunta pregunta = em.find(Pregunta.class, id);
            if (pregunta != null) {
                em.remove(pregunta);
                em.getTransaction().commit();
                return true;
            }
            em.getTransaction().rollback();
            return false;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al eliminar la pregunta: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Pregunta> buscarPorId(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            Pregunta pregunta = em.find(Pregunta.class, id);
            return Optional.ofNullable(pregunta);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Pregunta> buscarTodas() {
        EntityManager em = emf.createEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Pregunta> cq = cb.createQuery(Pregunta.class);
            Root<Pregunta> root = cq.from(Pregunta.class);
            cq.select(root);
            TypedQuery<Pregunta> query = em.createQuery(cq);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Pregunta> buscarPorTipo(String tipoPregunta) {
        EntityManager em = emf.createEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Pregunta> cq = cb.createQuery(Pregunta.class);
            Root<Pregunta> root = cq.from(Pregunta.class);
            cq.select(root)
              .where(cb.equal(root.get("tipoPregunta"), tipoPregunta));
            TypedQuery<Pregunta> query = em.createQuery(cq);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Pregunta> buscarPorEnunciado(String texto) {
        EntityManager em = emf.createEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Pregunta> cq = cb.createQuery(Pregunta.class);
            Root<Pregunta> root = cq.from(Pregunta.class);
            cq.select(root)
              .where(cb.like(cb.lower(root.get("enunciado")), 
                           "%" + texto.toLowerCase() + "%"));
            TypedQuery<Pregunta> query = em.createQuery(cq);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
} 