package um.pds.controller;

import um.pds.model.Usuario;
import um.pds.model.Curso;
import um.pds.model.ProgresoUsuario;
import um.pds.model.Dificultad;
import um.pds.model.Pregunta;
import um.pds.dao.CursoDAO;
import um.pds.dao.CursoDAOFactory;
import um.pds.dao.UsuarioDAO;
import um.pds.dao.UsuarioDAOFactory;
import um.pds.util.CursoJsonImporter;
import um.pds.util.EntityManagerUtil;
import um.pds.util.TiempoEstudioManager;
import um.pds.view.MainView;
import um.pds.view.SeleccionEstrategiaView;
import um.pds.view.CursoEnProgresoView;
import javax.swing.*;
import java.util.Optional;
import java.util.List;
import java.time.LocalDate;
import java.util.stream.Collectors;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainController {
    private final MainView view;
    private Usuario usuario;
    private final CursoDAO cursoDAO;
    private final UsuarioDAO usuarioDAO;
    private TiempoEstudioManager tiempoManager;

    public MainController(Usuario usuario) {
        this.usuario = usuario;
        this.cursoDAO = CursoDAOFactory.crearDAO();
        this.usuarioDAO = UsuarioDAOFactory.crearDAO();
        this.view = new MainView(usuario);
        
        // Inicializar el gestor de tiempo
        this.tiempoManager = TiempoEstudioManager.getInstance(usuario);
        
        // Configurar listeners
        configurarListeners();
        configurarCierreSesion();
        configurarCierreVentana();
        iniciarSeguimientoTiempo();
    }

    private void configurarListeners() {
        // Configurar listener de cierre de sesión
        view.setLogoutActionListener(e -> {
            tiempoManager.registrarTiempoAcumulado();
            // Cerrar la ventana principal
            view.dispose();
            // Volver a la pantalla de login
            new LoginController();
        });

        // Configurar listeners de la sección de explorar
        configurarExplorarListeners();

        // Configurar listeners de la sección de mis cursos
        configurarMisCursosListeners();

        // Configurar listeners de la sección de perfil
        configurarPerfilListeners();

        // Configurar listeners de la sección de importar
        configurarImportarListeners();

        // Configurar listeners de la sección de crear
        configurarCrearListeners();

        // Configurar listeners de navegación
        configurarNavegacionListeners();
    }

    private void configurarExplorarListeners() {
        view.setEnrollCourseListener(curso -> {
            try {
                // Siempre cargar el curso gestionado por la sesión actual
                Optional<Curso> cursoConPreguntasOpt = cursoDAO.buscarPorIdConPreguntas(curso.getId());
                if (!cursoConPreguntasOpt.isPresent()) {
                    throw new IllegalArgumentException("No se pudo cargar el curso con preguntas");
                }
                Curso cursoConPreguntas = cursoConPreguntasOpt.get();

                // Verificar si el usuario ya está inscrito
                if (usuario.getCursosInscritos().contains(cursoConPreguntas)) {
                    throw new IllegalArgumentException("Ya estás inscrito en este curso");
                }

                // Inscribir al usuario en el curso gestionado
                usuario.inscribirseEnCurso(cursoConPreguntas);

                // Crear un nuevo progreso para el usuario en este curso gestionado
                ProgresoUsuario progreso = new ProgresoUsuario();
                progreso.setUsuario(usuario);
                progreso.setCurso(cursoConPreguntas);
                usuario.addProgreso(progreso);

                // Actualizar en la base de datos
                usuarioDAO.actualizar(usuario);
                
                // Recargar el usuario desde la base de datos para obtener el estado completo
                this.usuario = usuarioDAO.buscarPorId(usuario.getId())
                    .orElseThrow(() -> new IllegalStateException("No se pudo recargar el usuario"));

                JOptionPane.showMessageDialog(view, 
                    "Te has inscrito en el curso: " + cursoConPreguntas.getTitulo(), 
                    "Inscripción Exitosa", 
                    JOptionPane.INFORMATION_MESSAGE);
                view.actualizarVistaCursos(this.usuario);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(view, 
                    ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(view, 
                    "Error al inscribirse en el curso: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void configurarMisCursosListeners() {
        view.setContinueCourseListener(curso -> {
            try {
                System.out.println("[DEBUG] Listener de continuar curso ejecutado para: " + curso.getTitulo());
                System.out.println("[DEBUG] Usuario: " + usuario.getNombreUsuario());
                
                // Cargar el curso con los usuarios inscritos para evitar LazyInitializationException
                Optional<Curso> cursoConUsuariosOpt = cursoDAO.buscarPorIdConUsuariosInscritos(curso.getId());
                if (!cursoConUsuariosOpt.isPresent()) {
                    throw new IllegalArgumentException("No se pudo cargar el curso con usuarios inscritos");
                }
                Curso cursoConUsuarios = cursoConUsuariosOpt.get();
                
                // Verificar si el usuario está inscrito en el curso
                if (!cursoConUsuarios.estaInscrito(usuario)) {
                    System.out.println("[DEBUG] Usuario no inscrito, mostrando diálogo de inscripción");
                    // Si no está inscrito, mostrar diálogo de inscripción
                    int opcion = JOptionPane.showConfirmDialog(view,
                        "¿Deseas inscribirte en este curso?",
                        "Inscripción al curso",
                        JOptionPane.YES_NO_OPTION);
                    
                    if (opcion == JOptionPane.YES_OPTION) {
                        System.out.println("[DEBUG] Usuario aceptó inscribirse");
                        cursoConUsuarios.inscribirUsuario(usuario);
                        cursoDAO.actualizar(cursoConUsuarios);
                    } else {
                        System.out.println("[DEBUG] Usuario canceló la inscripción");
                        return;
                    }
                } else {
                    System.out.println("[DEBUG] Usuario ya inscrito en el curso");
                }

                System.out.println("[DEBUG] Mostrando diálogo de selección de estrategia");
                // Mostrar diálogo de selección de estrategia
                SeleccionEstrategiaView estrategiaView = new SeleccionEstrategiaView(view);
                System.out.println("[DEBUG] SeleccionEstrategiaView creada");
                estrategiaView.setCallback(estrategia -> {
                    try {
                        System.out.println("[DEBUG] Estrategia seleccionada: " + estrategia.getClass().getSimpleName());
                        
                        // Obtener el progreso actual del usuario
                        final ProgresoUsuario progreso;
                        ProgresoUsuario progresoActual = usuario.getProgresoEnCurso(cursoConUsuarios.getId());
                        
                        if (progresoActual == null) {
                            System.out.println("[DEBUG] Creando nuevo progreso para el usuario");
                            progreso = new ProgresoUsuario(usuario, cursoConUsuarios);
                            usuario.addProgreso(progreso);
                        } else {
                            System.out.println("[DEBUG] Usando progreso existente");
                            progreso = progresoActual;
                        }

                        // Setear e inicializar la estrategia seleccionada en el curso
                        cursoConUsuarios.setEstrategiaAprendizaje(estrategia);
                        estrategia.inicializar(cursoConUsuarios, progreso);

                        // Obtener todas las preguntas del curso
                        List<Pregunta> preguntas = cursoConUsuarios.getBloques().stream()
                            .flatMap(bloque -> bloque.getPreguntas().stream())
                            .collect(Collectors.toList());

                        // Mensaje de depuración
                        System.out.println("[DEBUG] El curso '" + cursoConUsuarios.getTitulo() + "' tiene " + preguntas.size() + " preguntas.");
                        JOptionPane.showMessageDialog(view,
                            "[DEBUG] El curso '" + cursoConUsuarios.getTitulo() + "' tiene " + preguntas.size() + " preguntas.",
                            "Depuración",
                            JOptionPane.INFORMATION_MESSAGE);

                        if (preguntas.isEmpty()) {
                            System.out.println("[DEBUG] No hay preguntas disponibles");
                            JOptionPane.showMessageDialog(view,
                                "Este curso no tiene preguntas disponibles.",
                                "Sin preguntas",
                                JOptionPane.WARNING_MESSAGE);
                            return;
                        }

                        System.out.println("[DEBUG] Creando vista de curso en progreso");
                        // Inicializar la vista del curso con la estrategia seleccionada
                        SwingUtilities.invokeLater(() -> {
                            try {
                                CursoEnProgresoView cursoView = new CursoEnProgresoView(
                                    cursoConUsuarios, usuario, preguntas, 0, progreso, () -> {});
                                
                                System.out.println("[DEBUG] Mostrando vista de curso en progreso");
                                cursoView.setVisible(true);
                                cursoView.toFront();
                                cursoView.requestFocus();
                                cursoView.pack();
                                System.out.println("[DEBUG] Vista de curso en progreso mostrada");
                                
                                // Configurar el listener para cuando se cierre el curso
                                cursoView.setCierreListener(tiempoEstudio -> {
                                    try {
                                        System.out.println("[DEBUG] Curso cerrado, tiempo de estudio: " + tiempoEstudio + " minutos");
                                        
                                        // Actualizar el progreso del curso
                                        progreso.actualizarTiempoEstudio(tiempoEstudio);
                                        cursoDAO.actualizarProgreso(progreso);

                                        // Actualizar las estadísticas del usuario con el tiempo de estudio
                                        if (tiempoEstudio > 0) {
                                            usuario.registrarTiempoEstudio(LocalDate.now(), tiempoEstudio);
                                            System.out.println("[DEBUG] Tiempo registrado en estadísticas: " + tiempoEstudio + " minutos");
                                        }
                                        
                                        // Si se completó el curso, actualizar estadísticas adicionales
                                        if (progreso.estaCompletado()) {
                                            usuario.getEstadisticas().registrarCursoCompletado(cursoConUsuarios);
                                            System.out.println("[DEBUG] Curso marcado como completado en estadísticas");
                                        }
                                        
                                        // Guardar los cambios en la base de datos
                                        usuarioDAO.actualizar(usuario);
                                        System.out.println("[DEBUG] Cambios guardados en la base de datos");
                                        
                                        // Actualizar la vista de cursos para reflejar el progreso
                                        view.actualizarVistaCursos(usuario);

                                        // Si además estamos en la sección de stats, actualizar los valores
                                        if ("stats".equals(view.getSeccionActual())) {
                                            view.actualizarValoresEstadisticas(usuario.getEstadisticas());
                                            System.out.println("[DEBUG] Vista de estadísticas actualizada");
                                        }
                                        
                                        // Mostrar confirmación al usuario
                                        JOptionPane.showMessageDialog(view,
                                            "Progreso guardado correctamente. Tiempo de estudio: " + tiempoEstudio + " minutos",
                                            "Progreso Guardado",
                                            JOptionPane.INFORMATION_MESSAGE);
                                        
                                    } catch (Exception ex) {
                                        System.err.println("[ERROR] Error al guardar progreso: " + ex.getMessage());
                                        ex.printStackTrace();
                                        JOptionPane.showMessageDialog(view,
                                            "Error al guardar el progreso: " + ex.getMessage(),
                                            "Error",
                                            JOptionPane.ERROR_MESSAGE);
                                    }
                                });
                            } catch (Exception ex) {
                                System.err.println("[ERROR] Error al crear vista de curso: " + ex.getMessage());
                                ex.printStackTrace();
                                JOptionPane.showMessageDialog(view,
                                    "Error al crear la vista del curso: " + ex.getMessage(),
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE);
                            }
                        });
                        
                    } catch (Exception ex) {
                        System.err.println("[ERROR] Error en callback de estrategia: " + ex.getMessage());
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(view,
                            "Error al iniciar el curso: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                });
                
                System.out.println("[DEBUG] Haciendo visible el diálogo de estrategia");
                estrategiaView.setVisible(true);
                
            } catch (Exception ex) {
                System.err.println("[ERROR] Error inesperado en listener de continuar curso: " + ex.getMessage());
                ex.printStackTrace();
                JOptionPane.showMessageDialog(view, 
                    "Error inesperado: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void configurarPerfilListeners() {
        view.setSaveProfileListener(datosPerfil -> {
            try {
                usuario.setNombreReal(datosPerfil.getNombreReal());
                usuario.setEmail(datosPerfil.getEmail());
                if (datosPerfil.getPassword() != null && !datosPerfil.getPassword().equals("********")) {
                    usuario.setPassword(datosPerfil.getPassword());
                }
                usuario.setFechaNacimiento(datosPerfil.getFechaNacimiento());
                usuario.setPremium(datosPerfil.isPremium());
                
                usuarioDAO.actualizar(usuario);
                JOptionPane.showMessageDialog(view, 
                    "Cambios guardados correctamente", 
                    "Éxito", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(view, 
                    ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void configurarImportarListeners() {
        view.setImportFileListener(file -> {
            try {
                CursoJsonImporter importer = new CursoJsonImporter(
                    EntityManagerUtil.getEntityManagerFactory(),
                    usuario
                );
                Curso curso = importer.importarCurso(file);

                // Recargar el curso desde la base de datos con todas las colecciones inicializadas
                Curso cursoRecargado = cursoDAO.buscarPorIdConPreguntas(curso.getId())
                    .orElseThrow(() -> new IllegalStateException("No se pudo recargar el curso importado"));

                JOptionPane.showMessageDialog(view,
                    "Curso importado exitosamente: " + cursoRecargado.getTitulo(),
                    "Importación Exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

                // Refrescar la vista de cursos y mostrar la sección "Explorar".
                view.actualizarVistaCursos(usuario);
                view.mostrarSeccion("explore");

            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(view,
                    "Error en el formato del archivo: " + e.getMessage(),
                    "Error de Importación",
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(view,
                    "Error al importar el curso: " + e.getMessage(),
                    "Error de Importación",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void configurarCrearListeners() {
        view.setCreateCourseListener(datosCurso -> {
            try {
                Curso nuevoCurso = new Curso();
                nuevoCurso.setTitulo(datosCurso.getTitulo());
                nuevoCurso.setDescripcion(datosCurso.getDescripcion());
                nuevoCurso.setCategoria(datosCurso.getCategoria());
                nuevoCurso.setDificultad(Dificultad.valueOf(datosCurso.getDificultad().toUpperCase()));
                nuevoCurso.setCreador(usuario);
                
                cursoDAO.guardar(nuevoCurso);
                JOptionPane.showMessageDialog(view,
                    "Curso creado exitosamente: " + nuevoCurso.getTitulo(),
                    "Creación Exitosa",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Al crear, refrescamos la vista de cursos y mostramos "Mis Cursos".
                view.actualizarVistaCursos(usuario);
                view.mostrarSeccion("mis_cursos");

            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(view,
                    "Error al crear el curso: " + e.getMessage(),
                    "Error de Creación",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void configurarNavegacionListeners() {
        view.setNavigationListener(seccion -> {
            view.mostrarSeccion(seccion);
            switch (seccion) {
                case "stats":
                case "ranking":
                case "profile":
                    view.actualizarValoresEstadisticas(usuario.getEstadisticas());
                    break;
                case "explore":
                case "mis_cursos":
                    view.actualizarVistaCursos(usuario);
                    break;
            }
        });
    }

    private void configurarCierreSesion() {
        view.setLogoutActionListener(e -> {
            tiempoManager.registrarTiempoAcumulado();
            // Limpiar la instancia del gestor de tiempo
            TiempoEstudioManager.limpiarInstancia();
            // Cerrar la ventana principal
            view.dispose();
            // Volver a la pantalla de login
            new LoginController();
        });
    }

    private void configurarCierreVentana() {
        view.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                tiempoManager.registrarTiempoAcumulado();
                // Limpiar la instancia del gestor de tiempo
                TiempoEstudioManager.limpiarInstancia();
            }
        });
    }

    private void iniciarSeguimientoTiempo() {
        System.out.println("[DEBUG] Iniciando seguimiento de tiempo");
        
        // Configurar callback para actualizar la vista cuando cambie el tiempo
        tiempoManager.setOnTiempoActualizado(tiempoTotalSegundos -> {
            String seccion = view.getSeccionActual();
            if (seccion != null && (seccion.equals("stats") || seccion.equals("ranking"))) {
                view.actualizarValoresEstadisticas(usuario.getEstadisticas());
            }
        });
        
        tiempoManager.iniciarSeguimiento();
        System.out.println("[DEBUG] Seguimiento de tiempo iniciado correctamente");
    }

    public void mostrarVista() {
        view.setVisible(true);
    }
} 