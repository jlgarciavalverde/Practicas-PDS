package um.pds.view;

import um.pds.model.Curso;
import um.pds.model.Pregunta;
import um.pds.model.Usuario;
import um.pds.model.ProgresoUsuario;
import um.pds.util.TiempoEstudioManager;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;
import um.pds.dao.ProgresoUsuarioDAO;
import um.pds.dao.ProgresoUsuarioDAOFactory;

public class CursoEnProgresoView extends JFrame {
    private final Curso curso;
    private final Usuario usuario;
    private final List<Pregunta> preguntas;
    private final ProgresoUsuario progreso;
    private int preguntaActual = 0;
    private final JLabel lblTitulo;
    private final JLabel lblProgreso;
    private final JPanel panelPregunta;
    private final JPanel panelOpciones;
    private final JLabel lblFeedback;
    private final JButton btnAnterior;
    private final JButton btnSiguiente;
    private final JButton btnGuardarSalir;
    private final Runnable onCursoCompletado;
    private final JLabel lblTiempoEstudio;
    private Consumer<Integer> cierreListener;
    private TiempoEstudioManager tiempoManager;

    public CursoEnProgresoView(Curso curso, Usuario usuario, List<Pregunta> preguntas, int preguntaInicial, ProgresoUsuario progreso, Runnable onCursoCompletado) {
        this.curso = curso;
        this.usuario = usuario;
        this.preguntas = preguntas;
        this.preguntaActual = preguntaInicial;
        this.progreso = progreso;
        this.onCursoCompletado = onCursoCompletado;
        
        // Obtener el gestor de tiempo
        this.tiempoManager = TiempoEstudioManager.getInstance(usuario);

        setTitle("Realizando: " + curso.getTitulo());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(600, 400));
        setAlwaysOnTop(true);
        setResizable(true);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(0, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        mainPanel.setBackground(Color.WHITE);

        // Cabecera
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        lblTitulo = new JLabel(curso.getTitulo());
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(41, 128, 185));
        header.add(lblTitulo, BorderLayout.WEST);
        
        // Panel derecho con progreso y tiempo
        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        rightPanel.setOpaque(false);
        lblProgreso = new JLabel();
        lblProgreso.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblTiempoEstudio = new JLabel();
        lblTiempoEstudio.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblTiempoEstudio.setForeground(new Color(41, 128, 185));
        rightPanel.add(lblProgreso);
        rightPanel.add(lblTiempoEstudio);
        header.add(rightPanel, BorderLayout.EAST);
        mainPanel.add(header, BorderLayout.NORTH);

        // Panel central para pregunta y opciones
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        panelPregunta = new JPanel();
        panelPregunta.setOpaque(false);
        panelPregunta.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelOpciones = new JPanel();
        panelOpciones.setOpaque(false);
        panelOpciones.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblFeedback = new JLabel("");
        lblFeedback.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblFeedback.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblFeedback.setForeground(new Color(192, 57, 43));
        centerPanel.add(panelPregunta);
        centerPanel.add(Box.createVerticalStrut(18));
        centerPanel.add(panelOpciones);
        centerPanel.add(Box.createVerticalStrut(18));
        centerPanel.add(lblFeedback);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Navegación
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        navPanel.setOpaque(false);
        btnAnterior = new JButton("⟨ Anterior");
        btnSiguiente = new JButton("Siguiente ⟩");
        btnGuardarSalir = new JButton("Guardar y salir");
        navPanel.add(btnAnterior);
        navPanel.add(btnSiguiente);
        navPanel.add(btnGuardarSalir);
        mainPanel.add(navPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        actualizarVistaPregunta();

        btnAnterior.addActionListener(e -> {
            if (preguntaActual > 0) {
                preguntaActual--;
                actualizarVistaPregunta();
            }
        });
        btnSiguiente.addActionListener(e -> {
            // Usar la estrategia de aprendizaje para obtener la siguiente pregunta
            Pregunta siguientePregunta = curso.obtenerSiguientePregunta();
            if (siguientePregunta != null) {
                // Encontrar el índice de la pregunta en la lista
                int nuevoIndice = preguntas.indexOf(siguientePregunta);
                if (nuevoIndice != -1) {
                    preguntaActual = nuevoIndice;
                    actualizarVistaPregunta();
                }
            } else {
                comprobarFinCurso();
            }
        });
        btnGuardarSalir.addActionListener(e -> {
            if (progreso != null) {
                try {
                    ProgresoUsuarioDAO progresoDAO = ProgresoUsuarioDAOFactory.crearDAO();
                    progresoDAO.actualizar(progreso);
                    JOptionPane.showMessageDialog(this, 
                        "Progreso guardado correctamente.", 
                        "Guardado", 
                        JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, 
                        "Error al guardar el progreso: " + ex.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
            
            // Llamar al listener de cierre para actualizar la vista principal
            if (cierreListener != null) {
                // El tiempo se maneja automáticamente por el TiempoEstudioManager
                cierreListener.accept(0);
            }
            
            this.dispose();
        });

        // Configurar callback para actualizar el tiempo en la vista
        tiempoManager.setOnTiempoActualizado(tiempoTotalSegundos -> {
            SwingUtilities.invokeLater(() -> {
                lblTiempoEstudio.setText("Tiempo de estudio: " + tiempoManager.getTiempoFormateado());
            });
        });

        // Agregar listener para cuando se cierra la ventana
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (cierreListener != null) {
                    // El tiempo se maneja automáticamente por el TiempoEstudioManager
                    cierreListener.accept(0);
                }
            }
        });
    }

    // Constructor anterior para compatibilidad
    public CursoEnProgresoView(Curso curso, Usuario usuario, List<Pregunta> preguntas, int preguntaInicial, ProgresoUsuario progreso) {
        this(curso, usuario, preguntas, preguntaInicial, progreso, null);
    }

    public CursoEnProgresoView(Curso curso, Usuario usuario, List<Pregunta> preguntas, int preguntaInicial) {
        this(curso, usuario, preguntas, preguntaInicial, null, null);
    }

    public CursoEnProgresoView(Curso curso, Usuario usuario, List<Pregunta> preguntas) {
        this(curso, usuario, preguntas, 0, null, null);
    }

    private void actualizarVistaPregunta() {
        try {
            Pregunta pregunta = preguntas.get(preguntaActual);
            
            lblProgreso.setText("Pregunta " + (preguntaActual + 1) + " / " + preguntas.size());
            panelPregunta.removeAll();
            panelOpciones.removeAll();
            lblFeedback.setText("");

            JLabel lblEnunciado = new JLabel("<html><b>" + pregunta.getEnunciado() + "</b></html>");
            lblEnunciado.setFont(new Font("Segoe UI", Font.PLAIN, 17));
            panelPregunta.add(lblEnunciado);

            boolean respondida = progreso != null && progreso.isPreguntaRespondida(pregunta);
            boolean correcta = progreso != null && progreso.isPreguntaCorrecta(pregunta);
            String respuestaUsuario = progreso != null ? progreso.getRespuestaUsuario(pregunta) : null;
            if (respondida) {
                if (correcta) {
                    lblFeedback.setText("¡Correcto! ✔");
                    lblFeedback.setForeground(new Color(39, 174, 96));
                } else {
                    lblFeedback.setText("Incorrecto. La respuesta correcta era: " + obtenerRespuestaCorrecta(pregunta));
                    lblFeedback.setForeground(new Color(192, 57, 43));
                }
            }

            if (pregunta instanceof um.pds.model.PreguntaOpcionMultiple) {
                um.pds.model.PreguntaOpcionMultiple pom = (um.pds.model.PreguntaOpcionMultiple) pregunta;
                ButtonGroup group = new ButtonGroup();
                JPanel opcionesPanel = new JPanel();
                opcionesPanel.setOpaque(false);
                opcionesPanel.setLayout(new BoxLayout(opcionesPanel, BoxLayout.Y_AXIS));
                java.util.List<String> opciones = pom.getOpciones();
                for (int i = 0; i < opciones.size(); i++) {
                    JRadioButton radio = new JRadioButton(opciones.get(i));
                    radio.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                    radio.setOpaque(false);
                    group.add(radio);
                    opcionesPanel.add(radio);
                    int idx = i;
                    if (!respondida) {
                        radio.addActionListener(e -> responderPreguntaOpcionMultiple(pom, idx));
                    }
                    // Marcar seleccionada si ya fue respondida
                    if (respondida && respuestaUsuario != null) {
                        try {
                            int selectedIdx = Integer.parseInt(respuestaUsuario);
                            if (selectedIdx == idx) radio.setSelected(true);
                        } catch (NumberFormatException ex) { /* ignorar */ }
                    }
                    if (respondida) {
                        radio.setEnabled(false);
                    }
                }
                panelOpciones.add(opcionesPanel);
            } else if (pregunta instanceof um.pds.model.PreguntaVerdaderoFalso) {
                um.pds.model.PreguntaVerdaderoFalso pvf = (um.pds.model.PreguntaVerdaderoFalso) pregunta;
                ButtonGroup group = new ButtonGroup();
                JPanel opcionesPanel = new JPanel();
                opcionesPanel.setOpaque(false);
                opcionesPanel.setLayout(new BoxLayout(opcionesPanel, BoxLayout.Y_AXIS));
                JRadioButton radioV = new JRadioButton("Verdadero");
                JRadioButton radioF = new JRadioButton("Falso");
                radioV.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                radioF.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                radioV.setOpaque(false);
                radioF.setOpaque(false);
                group.add(radioV);
                group.add(radioF);
                opcionesPanel.add(radioV);
                opcionesPanel.add(radioF);
                if (!respondida) {
                    radioV.addActionListener(e -> responderPreguntaVerdaderoFalso(pvf, true));
                    radioF.addActionListener(e -> responderPreguntaVerdaderoFalso(pvf, false));
                }
                // Marcar seleccionada si ya fue respondida
                if (respondida && respuestaUsuario != null) {
                    boolean respuesta = Boolean.parseBoolean(respuestaUsuario);
                    if (respuesta) radioV.setSelected(true);
                    else radioF.setSelected(true);
                }
                if (respondida) {
                    radioV.setEnabled(false);
                    radioF.setEnabled(false);
                }
                panelOpciones.add(opcionesPanel);
            } else if (pregunta instanceof um.pds.model.PreguntaCompletar) {
                um.pds.model.PreguntaCompletar pc = (um.pds.model.PreguntaCompletar) pregunta;
                JTextField textField = new JTextField(20);
                textField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                JButton btnResponder = new JButton("Responder");
                btnResponder.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                if (!respondida) {
                    btnResponder.addActionListener(e -> responderPreguntaCompletar(pc, textField.getText()));
                }
                JPanel inputPanel = new JPanel();
                inputPanel.setOpaque(false);
                inputPanel.add(textField);
                inputPanel.add(btnResponder);
                panelOpciones.add(inputPanel);
                if (respondida) {
                    textField.setText(respuestaUsuario != null ? respuestaUsuario : "");
                    textField.setEnabled(false);
                    btnResponder.setEnabled(false);
                }
            } else if (pregunta instanceof um.pds.model.PreguntaFlashcard) {
                um.pds.model.PreguntaFlashcard pf = (um.pds.model.PreguntaFlashcard) pregunta;
                JButton btnMostrarRespuesta = new JButton("Mostrar Respuesta");
                btnMostrarRespuesta.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                if (!respondida) {
                    btnMostrarRespuesta.addActionListener(e -> mostrarRespuestaFlashcard(pf, pf.getRespuesta()));
                }
                panelOpciones.add(btnMostrarRespuesta);
                if (respondida) {
                    btnMostrarRespuesta.setEnabled(false);
                    lblFeedback.setText("Respuesta: " + pf.getRespuesta());
                    lblFeedback.setForeground(new Color(41, 128, 185));
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void responderPreguntaOpcionMultiple(um.pds.model.PreguntaOpcionMultiple pom, int seleccionada) {
        int correcta = pom.getIndiceOpcionCorrecta();
        boolean esCorrecta = seleccionada == correcta;
        
        if (progreso != null) {
            progreso.marcarPreguntaRespondida(pom, esCorrecta);
            progreso.guardarRespuestaUsuario(pom, seleccionada);
        }
        
        // Marcar la pregunta como respondida en la estrategia del curso
        curso.marcarPreguntaRespondida(pom);
        
        // Informar a la estrategia que se ha respondido la pregunta
        curso.getEstrategiaAprendizaje().preguntaRespondida(pom, esCorrecta);
        
        if (esCorrecta) {
            lblFeedback.setText("¡Correcto! ✔");
            lblFeedback.setForeground(new Color(39, 174, 96));
        } else {
            lblFeedback.setText("Incorrecto. La respuesta correcta era: " + pom.getOpciones().get(correcta));
            lblFeedback.setForeground(new Color(192, 57, 43));
        }
        comprobarFinCurso();
    }

    private void responderPreguntaVerdaderoFalso(um.pds.model.PreguntaVerdaderoFalso pvf, boolean respuesta) {
        boolean correcta = pvf.esRespuestaCorrecta();
        boolean esCorrecta = respuesta == correcta;
        
        if (progreso != null) {
            progreso.marcarPreguntaRespondida(pvf, esCorrecta);
            progreso.guardarRespuestaUsuario(pvf, respuesta);
        }
        
        // Marcar la pregunta como respondida en la estrategia del curso
        curso.marcarPreguntaRespondida(pvf);
        
        // Informar a la estrategia que se ha respondido la pregunta
        curso.getEstrategiaAprendizaje().preguntaRespondida(pvf, esCorrecta);
        
        if (esCorrecta) {
            lblFeedback.setText("¡Correcto! ✔");
            lblFeedback.setForeground(new Color(39, 174, 96));
        } else {
            lblFeedback.setText("Incorrecto. La respuesta correcta era: " + (correcta ? "Verdadero" : "Falso"));
            lblFeedback.setForeground(new Color(192, 57, 43));
        }
        comprobarFinCurso();
    }

    private void responderPreguntaCompletar(um.pds.model.PreguntaCompletar pc, String respuesta) {
        boolean esCorrecta = pc.validarRespuesta(respuesta);
        if (progreso != null) {
            progreso.marcarPreguntaRespondida(pc, esCorrecta);
            progreso.guardarRespuestaUsuario(pc, respuesta);
        }
        
        // Marcar la pregunta como respondida en la estrategia del curso
        curso.marcarPreguntaRespondida(pc);
        
        // Informar a la estrategia que se ha respondido la pregunta
        curso.getEstrategiaAprendizaje().preguntaRespondida(pc, esCorrecta);
        
        if (esCorrecta) {
            lblFeedback.setText("¡Correcto! ✔");
            lblFeedback.setForeground(new Color(39, 174, 96));
        } else {
            lblFeedback.setText("Incorrecto. La respuesta correcta era: " + pc.getRespuestaCorrecta());
            lblFeedback.setForeground(new Color(192, 57, 43));
        }
        comprobarFinCurso();
    }

    private void mostrarRespuestaFlashcard(um.pds.model.PreguntaFlashcard pf, String respuesta) {
        boolean esCorrecta = pf.verificarRespuesta(respuesta);
        if (progreso != null) {
            progreso.marcarPreguntaRespondida(pf, esCorrecta);
            progreso.guardarRespuestaUsuario(pf, respuesta);
        }
        
        // Marcar la pregunta como respondida en la estrategia del curso
        curso.marcarPreguntaRespondida(pf);
        
        // Informar a la estrategia que se ha respondido la pregunta
        curso.getEstrategiaAprendizaje().preguntaRespondida(pf, esCorrecta);
        
        if (esCorrecta) {
            lblFeedback.setText("¡Correcto! ✔");
            lblFeedback.setForeground(new Color(39, 174, 96));
        } else {
            lblFeedback.setText("La respuesta correcta es: " + pf.getRespuesta() + (pf.getExplicacion() != null ? "<br>" + pf.getExplicacion() : ""));
            lblFeedback.setForeground(new Color(41, 128, 185));
        }
        comprobarFinCurso();
    }

    private String obtenerRespuestaCorrecta(Pregunta pregunta) {
        if (pregunta instanceof um.pds.model.PreguntaOpcionMultiple) {
            um.pds.model.PreguntaOpcionMultiple pom = (um.pds.model.PreguntaOpcionMultiple) pregunta;
            return pom.getOpciones().get(pom.getIndiceOpcionCorrecta());
        } else if (pregunta instanceof um.pds.model.PreguntaVerdaderoFalso) {
            um.pds.model.PreguntaVerdaderoFalso pvf = (um.pds.model.PreguntaVerdaderoFalso) pregunta;
            return pvf.esRespuestaCorrecta() ? "Verdadero" : "Falso";
        } else if (pregunta instanceof um.pds.model.PreguntaCompletar) {
            return ((um.pds.model.PreguntaCompletar) pregunta).getRespuestaCorrecta();
        } else if (pregunta instanceof um.pds.model.PreguntaFlashcard) {
            return ((um.pds.model.PreguntaFlashcard) pregunta).getRespuesta();
        }
        return "";
    }

    private void comprobarFinCurso() {
        if (progreso == null) return;

        // La decisión de finalizar el curso la toma la estrategia de aprendizaje.
        if (curso.getEstrategiaAprendizaje().haFinalizado(progreso)) {
            progreso.setCompletado(true);
            usuario.getEstadisticas().registrarCursoCompletado(curso);
            JOptionPane.showMessageDialog(this, "¡Curso completado! Tus estadísticas han sido actualizadas.", "Curso Completado", JOptionPane.INFORMATION_MESSAGE);
            
            // Llamar al listener de curso completado si existe
            if (onCursoCompletado != null) {
                onCursoCompletado.run();
            }
            
            // Cerrar la ventana de estudio
            dispose();
        }
    }

    public void setCierreListener(Consumer<Integer> listener) {
        this.cierreListener = listener;
    }

    @Override
    public void dispose() {
        if (cierreListener != null) {
            // El tiempo se maneja automáticamente por el TiempoEstudioManager
            cierreListener.accept(0);
        }
        super.dispose();
    }
} 