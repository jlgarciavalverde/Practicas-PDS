package um.pds.util;

import um.pds.model.Usuario;
import um.pds.dao.UsuarioDAO;
import um.pds.dao.UsuarioDAOFactory;

import javax.swing.*;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * Gestor centralizado del tiempo de estudio en la aplicación.
 * Maneja el tiempo en tiempo real, la persistencia y la sincronización
 * entre diferentes partes de la aplicación.
 */
public class TiempoEstudioManager {
    private static TiempoEstudioManager instance;
    private final Usuario usuario;
    private final UsuarioDAO usuarioDAO;
    private final Timer timerTiempoReal;
    private final AtomicLong tiempoInicioSesion;
    private final AtomicLong tiempoAcumuladoSesion;
    private final AtomicLong tiempoAnteriorEnMinutos;
    private Consumer<Long> onTiempoActualizado;
    private boolean isRunning = false;

    private TiempoEstudioManager(Usuario usuario) {
        this.usuario = usuario;
        this.usuarioDAO = UsuarioDAOFactory.crearDAO();
        this.tiempoInicioSesion = new AtomicLong(System.currentTimeMillis());
        this.tiempoAcumuladoSesion = new AtomicLong(0);
        this.tiempoAnteriorEnMinutos = new AtomicLong(usuario.getEstadisticas().getTotalTiempoEstudioMinutos());
        
        // Crear timer que se ejecuta cada segundo
        this.timerTiempoReal = new Timer(1000, e -> actualizarTiempoEnTiempoReal());
    }

    /**
     * Obtiene la instancia singleton del gestor de tiempo.
     * @param usuario El usuario para el cual gestionar el tiempo
     * @return La instancia del gestor de tiempo
     */
    public static synchronized TiempoEstudioManager getInstance(Usuario usuario) {
        if (instance == null) {
            instance = new TiempoEstudioManager(usuario);
        }
        return instance;
    }

    /**
     * Inicia el seguimiento del tiempo de estudio.
     */
    public void iniciarSeguimiento() {
        if (!isRunning) {
            System.out.println("[DEBUG] Iniciando seguimiento de tiempo de estudio");
            tiempoInicioSesion.set(System.currentTimeMillis());
            timerTiempoReal.start();
            isRunning = true;
        }
    }

    /**
     * Detiene el seguimiento del tiempo de estudio.
     */
    public void detenerSeguimiento() {
        if (isRunning) {
            System.out.println("[DEBUG] Deteniendo seguimiento de tiempo de estudio");
            timerTiempoReal.stop();
            isRunning = false;
        }
    }

    /**
     * Registra el tiempo acumulado y lo guarda en la base de datos.
     */
    public void registrarTiempoAcumulado() {
        detenerSeguimiento();
        
        long tiempoFin = System.currentTimeMillis();
        long tiempoTotalMs = tiempoFin - tiempoInicioSesion.get() + tiempoAcumuladoSesion.get();
        long tiempoTotalSegundos = tiempoTotalMs / 1000;
        int minutos = (int) (tiempoTotalSegundos / 60);
        
        System.out.println("[DEBUG] Registrando tiempo acumulado - Total: " + tiempoTotalSegundos + " seg (" + minutos + " min)");
        
        if (minutos > 0) {
            try {
                // Registrar el tiempo en las estadísticas del usuario
                usuario.registrarTiempoEstudio(LocalDate.now(), minutos);
                
                // Guardar en la base de datos
                usuarioDAO.actualizar(usuario);
                
                System.out.println("[DEBUG] Tiempo registrado exitosamente: " + minutos + " minutos");
                
                // Actualizar el tiempo anterior para la próxima sesión
                tiempoAnteriorEnMinutos.set(usuario.getEstadisticas().getTotalTiempoEstudioMinutos());
                
            } catch (Exception e) {
                System.err.println("[ERROR] Error al registrar tiempo: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        // Reiniciar para la próxima sesión
        tiempoInicioSesion.set(System.currentTimeMillis());
        tiempoAcumuladoSesion.set(0);
    }

    /**
     * Obtiene el tiempo total de estudio en segundos (incluyendo el tiempo temporal).
     * @return El tiempo total en segundos
     */
    public long getTiempoTotalSegundos() {
        if (!isRunning) {
            return tiempoAnteriorEnMinutos.get() * 60;
        }
        
        long tiempoSesionActualSegundos = (System.currentTimeMillis() - tiempoInicioSesion.get()) / 1000;
        long tiempoAnteriorSegundos = tiempoAnteriorEnMinutos.get() * 60;
        return tiempoAnteriorSegundos + tiempoSesionActualSegundos;
    }

    /**
     * Obtiene el tiempo total de estudio en minutos (incluyendo el tiempo temporal).
     * @return El tiempo total en minutos
     */
    public int getTiempoTotalMinutos() {
        return (int) (getTiempoTotalSegundos() / 60);
    }

    /**
     * Obtiene el tiempo de la sesión actual en segundos.
     * @return El tiempo de la sesión actual en segundos
     */
    public long getTiempoSesionActualSegundos() {
        if (!isRunning) {
            return 0;
        }
        return (System.currentTimeMillis() - tiempoInicioSesion.get()) / 1000;
    }

    /**
     * Formatea el tiempo total en formato HH:MM:SS.
     * @return El tiempo formateado
     */
    public String getTiempoFormateado() {
        long tiempoTotal = getTiempoTotalSegundos();
        long horas = tiempoTotal / 3600;
        long minutos = (tiempoTotal % 3600) / 60;
        long segundos = tiempoTotal % 60;
        return String.format("%02d:%02d:%02d", horas, minutos, segundos);
    }

    /**
     * Establece un callback que se ejecuta cada vez que se actualiza el tiempo.
     * @param callback El callback a ejecutar
     */
    public void setOnTiempoActualizado(Consumer<Long> callback) {
        this.onTiempoActualizado = callback;
    }

    /**
     * Actualiza el tiempo en tiempo real y notifica a los listeners.
     */
    private void actualizarTiempoEnTiempoReal() {
        long tiempoTotalSegundos = getTiempoTotalSegundos();
        
        // Actualizar el tiempo temporal en las estadísticas para mostrar en la interfaz
        usuario.getEstadisticas().setTiempoTemporalSegundos(tiempoTotalSegundos);
        
        // Notificar a los listeners
        if (onTiempoActualizado != null) {
            SwingUtilities.invokeLater(() -> onTiempoActualizado.accept(tiempoTotalSegundos));
        }
        
        System.out.println("[DEBUG] Tiempo actualizado - Total: " + tiempoTotalSegundos + "s (" + getTiempoFormateado() + ")");
    }

    /**
     * Limpia la instancia singleton (útil para testing o cambio de usuario).
     */
    public static void limpiarInstancia() {
        if (instance != null) {
            instance.detenerSeguimiento();
            instance = null;
        }
    }

    /**
     * Obtiene el usuario asociado a este gestor de tiempo.
     * @return El usuario
     */
    public Usuario getUsuario() {
        return usuario;
    }

    /**
     * Verifica si el seguimiento está activo.
     * @return true si está activo, false en caso contrario
     */
    public boolean isActivo() {
        return isRunning;
    }
} 