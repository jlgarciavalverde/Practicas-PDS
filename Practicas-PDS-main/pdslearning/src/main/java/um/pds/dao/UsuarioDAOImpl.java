package um.pds.dao;


import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;
import um.pds.model.Usuario;
import um.pds.util.SessionManager;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del DAO de usuarios.
 * Proporciona la lógica para todas las operaciones CRUD y búsquedas específicas.
 */
public class UsuarioDAOImpl implements UsuarioDAO {
    private final EntityManagerFactory emf;

    public UsuarioDAOImpl(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> {
            // Verificar duplicados dentro de la misma transacción
            try {
                Usuario usuarioExistente = em.createQuery(
                    "SELECT u FROM Usuario u WHERE u.nombreUsuario = :nombreUsuario", 
                    Usuario.class)
                    .setParameter("nombreUsuario", usuario.getNombreUsuario())
                    .getSingleResult();
                if (usuarioExistente != null) {
                    throw new IllegalArgumentException("Ya existe un usuario con ese nombre de usuario");
                }
            } catch (NoResultException e) {
                // No existe usuario con ese nombre, continuamos
            }

            try {
                Usuario usuarioExistente = em.createQuery(
                    "SELECT u FROM Usuario u WHERE u.email = :email", 
                    Usuario.class)
                    .setParameter("email", usuario.getEmail().toLowerCase())
                    .getSingleResult();
                if (usuarioExistente != null) {
                    throw new IllegalArgumentException("Ya existe un usuario con ese email");
                }
            } catch (NoResultException e) {
                // No existe usuario con ese email, continuamos
            }

            // Inicializar estadísticas si no existen
            if (usuario.getEstadisticas() == null) {
                usuario.inicializarEstadisticas();
            }

            // Persistir el usuario
            em.persist(usuario);
            return usuario;
        });
    }

    @Override
    public Usuario actualizar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> {
            // Verificar si existe el usuario
            Usuario usuarioExistente = em.find(Usuario.class, usuario.getId());
            if (usuarioExistente == null) {
                throw new IllegalArgumentException("El usuario no existe");
            }

            // Verificar nombre de usuario y email únicos dentro de la misma transacción
            try {
                Usuario usuarioConNombre = em.createQuery(
                    "SELECT u FROM Usuario u WHERE u.nombreUsuario = :nombreUsuario AND u.id != :id", 
                    Usuario.class)
                    .setParameter("nombreUsuario", usuario.getNombreUsuario())
                    .setParameter("id", usuario.getId())
                    .getSingleResult();
                if (usuarioConNombre != null) {
                    throw new IllegalArgumentException("Ya existe un usuario con ese nombre de usuario");
                }
            } catch (NoResultException e) {
                // No existe otro usuario con ese nombre, continuamos
            }

            try {
                Usuario usuarioConEmail = em.createQuery(
                    "SELECT u FROM Usuario u WHERE u.email = :email AND u.id != :id", 
                    Usuario.class)
                    .setParameter("email", usuario.getEmail().toLowerCase())
                    .setParameter("id", usuario.getId())
                    .getSingleResult();
                if (usuarioConEmail != null) {
                    throw new IllegalArgumentException("Ya existe un usuario con ese email");
                }
            } catch (NoResultException e) {
                // No existe otro usuario con ese email, continuamos
            }

            // Actualizar el usuario
            return em.merge(usuario);
        });
    }

    @Override
    public boolean eliminar(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> {
            Usuario usuario = em.find(Usuario.class, id);
            if (usuario == null) {
                return false;
            }
            em.remove(usuario);
            return true;
        });
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> {
            try {
                Usuario usuario = em.find(Usuario.class, id);
                return Optional.ofNullable(usuario);
            } catch (Exception e) {
                throw new IllegalArgumentException("Error al buscar el usuario por ID: " + e.getMessage(), e);
            }
        });
    }

    @Override
    public List<Usuario> buscarTodos() {
        return SessionManager.executeInTransaction(emf, em -> 
            em.createQuery("SELECT u FROM Usuario u", Usuario.class).getResultList()
        );
    }

    @Override
    public Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario) {
        if (nombreUsuario == null) {
            throw new IllegalArgumentException("El nombre de usuario no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> {
            try {
                Usuario usuario = em.createQuery(
                    "SELECT u FROM Usuario u " +
                    "LEFT JOIN FETCH u.cursosInscritos ci " +
                    "LEFT JOIN FETCH ci.bloques " +
                    "WHERE u.nombreUsuario = :nombreUsuario", 
                    Usuario.class)
                    .setParameter("nombreUsuario", nombreUsuario)
                    .getSingleResult();
                return Optional.of(usuario);
            } catch (NoResultException e) {
                return Optional.empty();
            }
        });
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("El email no puede ser nulo");
        }

        return SessionManager.executeInTransaction(emf, em -> {
            try {
                Usuario usuario = em.createQuery(
                    "SELECT u FROM Usuario u WHERE u.email = :email", 
                    Usuario.class)
                    .setParameter("email", email.toLowerCase())
                    .getSingleResult();
                return Optional.of(usuario);
            } catch (NoResultException e) {
                return Optional.empty();
            }
        });
    }

    @Override
    public List<Usuario> buscarPorNombreReal(String nombreReal) {
        return SessionManager.executeInTransaction(emf, em -> 
            em.createQuery(
                "SELECT u FROM Usuario u WHERE LOWER(u.nombreReal) LIKE LOWER(:nombreReal)", 
                Usuario.class)
                .setParameter("nombreReal", "%" + nombreReal.toLowerCase() + "%")
                .getResultList()
        );
    }

    @Override
    public List<Usuario> buscarPremium() {
        return SessionManager.executeInTransaction(emf, em -> 
            em.createQuery(
                "SELECT u FROM Usuario u WHERE u.premium = true", 
                Usuario.class)
                .getResultList()
        );
    }

    @Override
    public List<Usuario> buscarCreadores() {
        return SessionManager.executeInTransaction(emf, em -> 
            em.createQuery(
                "SELECT DISTINCT u FROM Usuario u JOIN u.cursosCreados c", 
                Usuario.class)
                .getResultList()
        );
    }

    @Override
    public List<Usuario> buscarInscritosEnCurso(Long cursoId) {
        return SessionManager.executeInTransaction(emf, em -> 
            em.createQuery(
                "SELECT DISTINCT u FROM Usuario u JOIN u.cursosInscritos c WHERE c.id = :cursoId", 
                Usuario.class)
                .setParameter("cursoId", cursoId)
                .getResultList()
        );
    }
} 