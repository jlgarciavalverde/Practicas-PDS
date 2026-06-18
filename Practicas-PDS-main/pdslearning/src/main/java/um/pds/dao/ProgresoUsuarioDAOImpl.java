package um.pds.dao;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;
import um.pds.model.ProgresoUsuario;
import um.pds.util.SessionManager;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del DAO de progreso de usuario.
 * Proporciona la lógica para todas las operaciones CRUD y búsquedas específicas.
 */
public class ProgresoUsuarioDAOImpl implements ProgresoUsuarioDAO {
    private final EntityManagerFactory emf;

    public ProgresoUsuarioDAOImpl(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public ProgresoUsuario guardar(ProgresoUsuario progreso) {
        if (progreso == null) {
            throw new IllegalArgumentException("El progreso no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> {
            // Verificar si ya existe un progreso para este usuario y curso
            try {
                ProgresoUsuario progresoExistente = em.createQuery(
                    "SELECT p FROM ProgresoUsuario p WHERE p.usuario.id = :usuarioId AND p.curso.id = :cursoId",
                    ProgresoUsuario.class)
                    .setParameter("usuarioId", progreso.getUsuario().getId())
                    .setParameter("cursoId", progreso.getCurso().getId())
                    .getSingleResult();
                if (progresoExistente != null) {
                    throw new IllegalArgumentException("Ya existe un progreso para este usuario en este curso");
                }
            } catch (NoResultException e) {
                // No existe progreso, continuamos
            }

            // Persistir el progreso
            em.persist(progreso);
            return progreso;
        });
    }

    @Override
    public ProgresoUsuario actualizar(ProgresoUsuario progreso) {
        if (progreso == null) {
            throw new IllegalArgumentException("El progreso no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> {
            // Usar merge directamente para manejar las colecciones de manera segura
            ProgresoUsuario progresoActualizado = em.merge(progreso);
            em.flush();
            return progresoActualizado;
        });
    }

    @Override
    public boolean eliminar(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> {
            ProgresoUsuario progreso = em.find(ProgresoUsuario.class, id);
            if (progreso == null) {
                return false;
            }
            em.remove(progreso);
            return true;
        });
    }

    @Override
    public Optional<ProgresoUsuario> buscarPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> {
            try {
                ProgresoUsuario progreso = em.find(ProgresoUsuario.class, id);
                return Optional.ofNullable(progreso);
            } catch (Exception e) {
                throw new IllegalArgumentException("Error al buscar el progreso por ID: " + e.getMessage(), e);
            }
        });
    }

    @Override
    public List<ProgresoUsuario> buscarTodos() {
        return SessionManager.executeInTransaction(emf, em -> 
            em.createQuery("SELECT p FROM ProgresoUsuario p", ProgresoUsuario.class).getResultList()
        );
    }

    @Override
    public Optional<ProgresoUsuario> buscarPorUsuarioYCurso(Long usuarioId, Long cursoId) {
        if (usuarioId == null || cursoId == null) {
            throw new IllegalArgumentException("Los IDs no pueden ser nulos");
        }

        return SessionManager.executeInTransaction(emf, em -> {
            try {
                ProgresoUsuario progreso = em.createQuery(
                    "SELECT p FROM ProgresoUsuario p WHERE p.usuario.id = :usuarioId AND p.curso.id = :cursoId",
                    ProgresoUsuario.class)
                    .setParameter("usuarioId", usuarioId)
                    .setParameter("cursoId", cursoId)
                    .getSingleResult();
                return Optional.of(progreso);
            } catch (NoResultException e) {
                return Optional.empty();
            }
        });
    }

    @Override
    public List<ProgresoUsuario> buscarPorUsuario(Long usuarioId) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("El ID de usuario no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> 
            em.createQuery(
                "SELECT p FROM ProgresoUsuario p WHERE p.usuario.id = :usuarioId",
                ProgresoUsuario.class)
                .setParameter("usuarioId", usuarioId)
                .getResultList()
        );
    }

    @Override
    public List<ProgresoUsuario> buscarPorCurso(Long cursoId) {
        if (cursoId == null) {
            throw new IllegalArgumentException("El ID de curso no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> 
            em.createQuery(
                "SELECT p FROM ProgresoUsuario p WHERE p.curso.id = :cursoId",
                ProgresoUsuario.class)
                .setParameter("cursoId", cursoId)
                .getResultList()
        );
    }

    @Override
    public List<ProgresoUsuario> buscarCompletadosPorUsuario(Long usuarioId) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("El ID de usuario no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> 
            em.createQuery(
                "SELECT p FROM ProgresoUsuario p WHERE p.usuario.id = :usuarioId AND p.completado = true",
                ProgresoUsuario.class)
                .setParameter("usuarioId", usuarioId)
                .getResultList()
        );
    }

    @Override
    public List<ProgresoUsuario> buscarNoCompletadosPorUsuario(Long usuarioId) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("El ID de usuario no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> 
            em.createQuery(
                "SELECT p FROM ProgresoUsuario p WHERE p.usuario.id = :usuarioId AND p.completado = false",
                ProgresoUsuario.class)
                .setParameter("usuarioId", usuarioId)
                .getResultList()
        );
    }
} 