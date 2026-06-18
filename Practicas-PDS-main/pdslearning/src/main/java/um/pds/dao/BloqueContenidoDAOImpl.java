package um.pds.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import um.pds.model.BloqueContenido;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del DAO de bloques de contenido.
 * Proporciona la lógica para todas las operaciones CRUD y búsquedas específicas.
 */
public class BloqueContenidoDAOImpl implements BloqueContenidoDAO {
    private final EntityManagerFactory emf;

    public BloqueContenidoDAOImpl(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public BloqueContenido guardar(BloqueContenido bloque) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(bloque);
            em.getTransaction().commit();
            return bloque;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al guardar el bloque de contenido: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public BloqueContenido actualizar(BloqueContenido bloque) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (em.find(BloqueContenido.class, bloque.getId()) == null) {
                throw new IllegalArgumentException("El bloque de contenido con ID " + bloque.getId() + " no existe");
            }
            BloqueContenido bloqueActualizado = em.merge(bloque);
            em.getTransaction().commit();
            return bloqueActualizado;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al actualizar el bloque de contenido: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean eliminar(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            BloqueContenido bloque = em.find(BloqueContenido.class, id);
            if (bloque != null) {
                em.remove(bloque);
                em.getTransaction().commit();
                return true;
            }
            em.getTransaction().rollback();
            return false;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al eliminar el bloque de contenido: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<BloqueContenido> buscarPorId(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            BloqueContenido bloque = em.find(BloqueContenido.class, id);
            return Optional.ofNullable(bloque);
        } finally {
            em.close();
        }
    }

    @Override
    public List<BloqueContenido> buscarTodos() {
        EntityManager em = emf.createEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<BloqueContenido> cq = cb.createQuery(BloqueContenido.class);
            Root<BloqueContenido> root = cq.from(BloqueContenido.class);
            cq.select(root);
            TypedQuery<BloqueContenido> query = em.createQuery(cq);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<BloqueContenido> buscarPorTitulo(String titulo) {
        EntityManager em = emf.createEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<BloqueContenido> cq = cb.createQuery(BloqueContenido.class);
            Root<BloqueContenido> root = cq.from(BloqueContenido.class);
            cq.select(root)
              .where(cb.like(cb.lower(root.get("titulo")), 
                           "%" + titulo.toLowerCase() + "%"));
            TypedQuery<BloqueContenido> query = em.createQuery(cq);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<BloqueContenido> buscarPorDescripcion(String descripcion) {
        EntityManager em = emf.createEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<BloqueContenido> cq = cb.createQuery(BloqueContenido.class);
            Root<BloqueContenido> root = cq.from(BloqueContenido.class);
            cq.select(root)
              .where(cb.like(cb.lower(root.get("descripcion")), 
                           "%" + descripcion.toLowerCase() + "%"));
            TypedQuery<BloqueContenido> query = em.createQuery(cq);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
} 