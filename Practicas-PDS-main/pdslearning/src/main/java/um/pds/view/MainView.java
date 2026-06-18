package um.pds.view;

import um.pds.model.Usuario;
import um.pds.model.Curso;
import um.pds.model.EstadisticasUsuario;
import um.pds.model.ProgresoUsuario;
import um.pds.model.DatosPerfil;
import um.pds.model.DatosCurso;
import um.pds.view.components.StyledInputField;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.dnd.*;
import java.awt.datatransfer.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.List;
import java.io.File;
import javax.swing.TransferHandler;
import um.pds.dao.CursoDAO;
import um.pds.dao.CursoDAOFactory;
import java.util.Optional;
import java.util.function.Consumer;
import java.time.LocalDate;
import um.pds.dao.UsuarioDAO;
import um.pds.dao.UsuarioDAOFactory;
import java.util.ArrayList;

public class MainView extends JFrame {
    private Usuario usuario;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private Map<String, JPanel> sections;
    private JPanel sidebar;
    private JPanel welcomePanel;
    private CursoDAO cursoDAO;
    
    // Listeners
    private Consumer<Curso> enrollCourseListener;
    private Consumer<Curso> continueCourseListener;
    private Consumer<DatosPerfil> saveProfileListener;
    private Consumer<File> importFileListener;
    private Consumer<DatosCurso> createCourseListener;

    private String seccionActual = "courses";
    private Consumer<String> navigationListener;

    private JLabel cursosCompletadosLabel, respuestasCorrectasLabel, precisionLabel, tiempoTotalLabel, rachaActualLabel, rachaMaximaLabel;
    private javax.swing.table.DefaultTableModel tiempoEstudioTableModel;

    public MainView(Usuario usuario) {
        this.usuario = usuario;
        this.cursoDAO = CursoDAOFactory.crearDAO();
        
        // Mover la inicialización al principio para que los componentes existan
        // antes de que se usen en los métodos `create...Section`.
        inicializarComponentesEstadisticas();

        // Configuración básica de la ventana
        setTitle("PDS Learning - " + usuario.getNombreUsuario());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 700));
        
        // Panel principal con fondo
        JPanel mainPanel = AppStyle.createGradientPanel(AppStyle.BACKGROUND_COLOR, AppStyle.BACKGROUND_COLOR);
        mainPanel.setLayout(new BorderLayout());
        
        // Panel lateral (sidebar)
        sidebar = createSidebar();
        mainPanel.add(sidebar, BorderLayout.WEST);
        
        // Panel de contenido con CardLayout
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);
        contentPanel.setBackground(AppStyle.BACKGROUND_COLOR);
        sections = new HashMap<String, JPanel>();
        
        // Crear secciones
        createWelcomePanel();
        createProfileSection();
        createStatsSection();
        createExploreSection();
        createMyCoursesSection();
        createImportSection();
        createCreateSection();
        createRankingSection();
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Mostrar panel de bienvenida por defecto
        cardLayout.show(contentPanel, "welcome");
        
        // Agregar panel principal a la ventana
        add(mainPanel);
    }
    
    private void inicializarComponentesEstadisticas() {
        // Inicializar JLabels con valores por defecto
        cursosCompletadosLabel = AppStyle.createStatValueLabel("0");
        respuestasCorrectasLabel = AppStyle.createStatValueLabel("0");
        precisionLabel = AppStyle.createStatValueLabel("0.0%");
        tiempoTotalLabel = AppStyle.createStatValueLabel("0:00:00");
        rachaActualLabel = AppStyle.createStatValueLabel("0 días");
        rachaMaximaLabel = AppStyle.createStatValueLabel("0 días");

        // Inicializar el modelo de la tabla
        tiempoEstudioTableModel = new javax.swing.table.DefaultTableModel(new Object[]{"Fecha", "Tiempo de Estudio"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hacer la tabla no editable
            }
        };
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AppStyle.SIDEBAR_BACKGROUND);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Logo/título
        JLabel logoLabel = new JLabel("PDS Learning");
        AppStyle.styleTitleLabel(logoLabel);
        logoLabel.setForeground(AppStyle.TEXT_LIGHT);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        sidebar.add(logoLabel);
        
        // Botones de navegación
        String[] navItems = {
            "Perfil", "Estadísticas", "Explorar", 
            "Mis Cursos", "Importar", "Crear", "Ranking"
        };
        
        Map<String, String> sectionMapping = new HashMap<String, String>();
        sectionMapping.put("Perfil", "profile");
        sectionMapping.put("Estadísticas", "stats");
        sectionMapping.put("Explorar", "explore");
        sectionMapping.put("Mis Cursos", "mis_cursos");
        sectionMapping.put("Importar", "importar");
        sectionMapping.put("Crear", "crear");
        sectionMapping.put("Ranking", "ranking");
        
        for (String item : navItems) {
            JButton navButton = AppStyle.createModernButton(item);
            AppStyle.styleSidebarButton(navButton);
            navButton.setMaximumSize(new Dimension(250, 40));
            navButton.addActionListener(e -> {
                String sectionName = sectionMapping.get(item);
                if (sectionName != null) {
                    if (navigationListener != null) {
                        navigationListener.accept(sectionName);
                    }
                    cardLayout.show(contentPanel, sectionName);
                }
            });
            sidebar.add(navButton);
            sidebar.add(Box.createVerticalStrut(5));
        }
        
        sidebar.add(Box.createVerticalGlue());
        
        // Botón de cerrar sesión
        JButton logoutButton = AppStyle.createModernButton("Cerrar Sesión");
        AppStyle.styleSidebarButton(logoutButton);
        logoutButton.setMaximumSize(new Dimension(250, 40));
        sidebar.add(logoutButton);
        
        return sidebar;
    }
    
    private void createWelcomePanel() {
        welcomePanel = AppStyle.createCardPanel();
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        // Título de bienvenida
        JLabel welcomeTitle = new JLabel("Bienvenido a PDS Learning");
        AppStyle.styleTitleLabel(welcomeTitle);
        welcomeTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomePanel.add(welcomeTitle);
        
        JLabel subtitle = new JLabel("Aprende a otro nivel");
        AppStyle.styleSubtitleLabel(subtitle);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomePanel.add(Box.createVerticalStrut(10));
        welcomePanel.add(subtitle);
        welcomePanel.add(Box.createVerticalStrut(40));
        
        // Grid de características
        JPanel featuresGrid = new JPanel(new GridLayout(2, 2, 20, 20));
        featuresGrid.setOpaque(false);
        featuresGrid.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        String[][] features = {
            {"Aprende a tu ritmo", "Estudia cuando quieras y a tu propio ritmo"},
            {"Contenido interactivo", "Aprende con ejercicios prácticos y evaluaciones"},
            {"Seguimiento de progreso", "Mantén un registro de tu avance"},
            {"Comunidad activa", "Comparte y aprende con otros estudiantes"}
        };
        
        for (String[] feature : features) {
            featuresGrid.add(createFeatureCard(feature[0], feature[1]));
        }
        
        welcomePanel.add(featuresGrid);
        welcomePanel.add(Box.createVerticalStrut(40));
        
        // Botón de comenzar
        JButton startButton = AppStyle.createModernButton("Comenzar a aprender");
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.addActionListener(e -> {
            cardLayout.show(contentPanel, "explore");
            // Asegurarse de que el panel de explorar sea visible
            for (Component comp : contentPanel.getComponents()) {
                if (comp.getName() != null && comp.getName().equals("explore")) {
                    comp.setVisible(true);
                    break;
                }
            }
        });
        welcomePanel.add(startButton);
        
        sections.put("welcome", welcomePanel);
        contentPanel.add(welcomePanel, "welcome");
    }
    
    private JPanel createFeatureCard(String title, String description) {
        JPanel card = AppStyle.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel(title);
        AppStyle.styleHeadingLabel(titleLabel);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);
        
        card.add(Box.createVerticalStrut(10));
        
        JLabel descLabel = new JLabel("<html><body style='text-align: center'>" + description + "</body></html>");
        AppStyle.styleBodyLabel(descLabel);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(descLabel);
        
        return card;
    }
    
    private void createProfileSection() {
        JPanel profilePanel = new JPanel();
        profilePanel.setName("profile");
        profilePanel.setLayout(new BoxLayout(profilePanel, BoxLayout.Y_AXIS));
        profilePanel.setBackground(AppStyle.BACKGROUND_COLOR);
        profilePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Título con icono
        JLabel titleLabel = new JLabel("👤 Perfil de Usuario");
        AppStyle.styleTitleLabel(titleLabel);
        titleLabel.setForeground(AppStyle.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        profilePanel.add(titleLabel);
        profilePanel.add(Box.createVerticalStrut(30));

        // Panel principal con dos columnas
        JPanel mainContentPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        mainContentPanel.setOpaque(false);

        // Panel izquierdo - Información personal
        JPanel personalInfoPanel = createPersonalInfoPanel();
        mainContentPanel.add(personalInfoPanel);

        // Panel derecho - Configuración de cuenta
        JPanel accountPanel = createAccountSettingsPanel();
        mainContentPanel.add(accountPanel);

        profilePanel.add(mainContentPanel);
        profilePanel.add(Box.createVerticalStrut(30));

        // Panel de estadísticas rápidas
        JPanel quickStatsPanel = createQuickStatsPanel();
        profilePanel.add(quickStatsPanel);

        sections.put("profile", profilePanel);
        contentPanel.add(profilePanel, "profile");
    }

    private JPanel createPersonalInfoPanel() {
        JPanel panel = AppStyle.createCardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Título del panel
        JLabel panelTitle = new JLabel("📝 Información Personal");
        panelTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panelTitle.setForeground(AppStyle.PRIMARY_COLOR);
        panelTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(panelTitle);
        panel.add(Box.createVerticalStrut(20));

        // Campo Nombre Real
        JPanel nombrePanel = createFieldPanel("👤 Nombre Real", usuario.getNombreReal());
        panel.add(nombrePanel);
        panel.add(Box.createVerticalStrut(15));

        // Campo Email
        JPanel emailPanel = createFieldPanel("📧 Email", usuario.getEmail());
        panel.add(emailPanel);
        panel.add(Box.createVerticalStrut(15));

        // Campo Contraseña
        JPanel passwordPanel = createFieldPanel("🔒 Contraseña", "********");
        panel.add(passwordPanel);
        panel.add(Box.createVerticalStrut(15));

        // Campo Fecha de Nacimiento
        JPanel fechaPanel = createDateFieldPanel();
        panel.add(fechaPanel);

        return panel;
    }

    private JPanel createAccountSettingsPanel() {
        JPanel panel = AppStyle.createCardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Título del panel
        JLabel panelTitle = new JLabel("⚙️ Configuración de Cuenta");
        panelTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panelTitle.setForeground(AppStyle.PRIMARY_COLOR);
        panelTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(panelTitle);
        panel.add(Box.createVerticalStrut(20));

        // Estado de la cuenta
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));
        statusPanel.setOpaque(false);
        statusPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel statusLabel = new JLabel("Estado de la Cuenta");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusLabel.setForeground(AppStyle.TEXT_PRIMARY);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusPanel.add(statusLabel);
        statusPanel.add(Box.createVerticalStrut(10));

        // Badge de estado
        JLabel statusBadge = new JLabel(usuario.isPremium() ? "🌟 PREMIUM" : "📱 BÁSICA");
        statusBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusBadge.setForeground(usuario.isPremium() ? new Color(255, 193, 7) : AppStyle.TEXT_SECONDARY);
        statusBadge.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusPanel.add(statusBadge);
        panel.add(statusPanel);
        panel.add(Box.createVerticalStrut(20));

        // Checkbox Premium con mejor diseño
        JPanel premiumPanel = new JPanel();
        premiumPanel.setLayout(new BoxLayout(premiumPanel, BoxLayout.Y_AXIS));
        premiumPanel.setOpaque(false);
        premiumPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JCheckBox premiumCheckBox = new JCheckBox("🌟 Actualizar a Premium");
        premiumCheckBox.setSelected(usuario.isPremium());
        premiumCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        premiumCheckBox.setForeground(AppStyle.TEXT_PRIMARY);
        premiumCheckBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        premiumPanel.add(premiumCheckBox);

        JLabel premiumDesc = new JLabel("Acceso a contenido exclusivo y funciones avanzadas");
        premiumDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        premiumDesc.setForeground(AppStyle.TEXT_SECONDARY);
        premiumDesc.setAlignmentX(Component.CENTER_ALIGNMENT);
        premiumPanel.add(Box.createVerticalStrut(5));
        premiumPanel.add(premiumDesc);
        panel.add(premiumPanel);
        panel.add(Box.createVerticalStrut(30));

        // Botón de guardar con mejor diseño
        JButton saveButton = createModernSaveButton();
        panel.add(saveButton);

        return panel;
    }

    private JPanel createQuickStatsPanel() {
        JPanel panel = AppStyle.createCardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("📊 Resumen de Actividad");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(AppStyle.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(15));

        // Grid de estadísticas rápidas
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 15, 0));
        statsGrid.setOpaque(false);

        EstadisticasUsuario stats = usuario.getEstadisticas();
        
        // Cursos completados con porcentaje
        int totalCursos = usuario.getCursosInscritos().size();
        int completados = stats.getTotalCursosCompletados();
        double porcentajeCompletados = totalCursos > 0 ? 
            (double) completados / totalCursos * 100 : 0;
        
        statsGrid.add(createQuickStatCard("🎯 Cursos Completados", 
            String.format("%d de %d\n(%.1f%%)", completados, totalCursos, porcentajeCompletados), 
            new Color(52, 152, 219)));
        
        // Tiempo total con promedio diario
        double promedioDiario = stats.getTiempoPromedioEstudioPorDia();
        statsGrid.add(createQuickStatCard("⏱️ Tiempo Total", 
            String.format("%s\n(%.1f min/día)", 
                formatearTiempoUsuario(stats, false),
                promedioDiario), 
            new Color(46, 204, 113)));
        
        // Precisión con total de respuestas
        int totalRespuestas = stats.getTotalRespuestasCorrectas() + stats.getTotalRespuestasIncorrectas();
        statsGrid.add(createQuickStatCard("✅ Precisión", 
            String.format("%.1f%%\n(%d de %d)", 
                stats.getPorcentajeRespuestasCorrectas(),
                stats.getTotalRespuestasCorrectas(),
                totalRespuestas), 
            new Color(155, 89, 182)));
        
        // Racha con máxima
        statsGrid.add(createQuickStatCard("🔥 Racha", 
            String.format("%d días\n(Máx: %d)", 
                stats.getRachaActual(),
                stats.getRachaMaxima()), 
            new Color(231, 76, 60)));

        panel.add(statsGrid);

        return panel;
    }

    private JPanel createQuickStatCard(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(AppStyle.TEXT_SECONDARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);

        card.add(Box.createVerticalStrut(8));

        // Separar el valor en líneas si contiene \n
        String[] lines = value.split("\n");
        for (int i = 0; i < lines.length; i++) {
            JLabel valueLabel = new JLabel(lines[i]);
            valueLabel.setFont(new Font("Segoe UI", Font.BOLD, i == 0 ? 16 : 12));
            valueLabel.setForeground(i == 0 ? color : AppStyle.TEXT_SECONDARY);
            valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.add(valueLabel);
            
            if (i < lines.length - 1) {
                card.add(Box.createVerticalStrut(4));
            }
        }

        return card;
    }

    private JPanel createFieldPanel(String label, String value) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelComponent.setForeground(AppStyle.TEXT_SECONDARY);
        panel.add(labelComponent);
        panel.add(Box.createVerticalStrut(5));

        StyledInputField inputField = new StyledInputField("", value, true);
        inputField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        panel.add(inputField);

        return panel;
    }

    private JPanel createDateFieldPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel label = new JLabel("🎂 Fecha de Nacimiento");
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(AppStyle.TEXT_SECONDARY);
        panel.add(label);
        panel.add(Box.createVerticalStrut(5));

        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datePanel.setOpaque(false);
        
        SpinnerDateModel dateModel = new SpinnerDateModel(
            java.sql.Date.valueOf(usuario.getFechaNacimiento()),
            null, null, java.util.Calendar.YEAR
        );
        JSpinner fechaSpinner = new JSpinner(dateModel);
        fechaSpinner.setEditor(new JSpinner.DateEditor(fechaSpinner, "dd/MM/yyyy"));
        fechaSpinner.setPreferredSize(new Dimension(150, 35));
        fechaSpinner.setFont(AppStyle.BODY_FONT);
        
        // Estilo del spinner
        fechaSpinner.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        datePanel.add(fechaSpinner);
        panel.add(datePanel);

        return panel;
    }

    private JButton createModernSaveButton() {
        JButton button = new JButton("💾 Guardar Cambios");
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(52, 152, 219));
        button.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 45));

        // Efectos hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(52, 152, 219));
            }
        });

        // Action listener
        button.addActionListener(e -> {
            if (saveProfileListener != null) {
                // Obtener valores de los campos (simplificado)
                DatosPerfil datos = new DatosPerfil(
                    usuario.getNombreReal(), // Usar valores actuales por simplicidad
                    usuario.getEmail(),
                    null, // No cambiar contraseña por defecto
                    usuario.getFechaNacimiento(),
                    false // Mantener estado actual
                );
                saveProfileListener.accept(datos);
            }
        });

        return button;
    }
    
    private void createStatsSection() {
        JPanel statsPanel = new JPanel();
        statsPanel.setName("stats");
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBackground(AppStyle.BACKGROUND_COLOR);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Título
        JLabel titleLabel = new JLabel("Estadísticas");
        AppStyle.styleTitleLabel(titleLabel);
        titleLabel.setForeground(AppStyle.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsPanel.add(titleLabel);
        statsPanel.add(Box.createVerticalStrut(30));

        // Panel de estadísticas principales
        JPanel statsGrid = new JPanel(new GridLayout(2, 3, 20, 20));
        statsGrid.setBackground(AppStyle.BACKGROUND_COLOR);

        // Usar los JLabels ya creados
        statsGrid.add(createStatCard("Cursos Completados", cursosCompletadosLabel));
        statsGrid.add(createStatCard("Respuestas Correctas", respuestasCorrectasLabel));
        statsGrid.add(createStatCard("Precisión", precisionLabel));
        statsGrid.add(createStatCard("Tiempo Total de Estudio", tiempoTotalLabel));
        statsGrid.add(createStatCard("Racha Actual", rachaActualLabel));
        statsGrid.add(createStatCard("Racha Máxima", rachaMaximaLabel));

        statsPanel.add(statsGrid);
        statsPanel.add(Box.createVerticalStrut(30));

        // Panel de tiempo de estudio por día
        JPanel tiempoPanel = new JPanel();
        tiempoPanel.setLayout(new BoxLayout(tiempoPanel, BoxLayout.Y_AXIS));
        tiempoPanel.setBackground(AppStyle.BACKGROUND_COLOR);
        
        JLabel tiempoTitle = new JLabel("Tiempo de Estudio por Día");
        tiempoTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tiempoTitle.setForeground(AppStyle.TEXT_PRIMARY);
        tiempoTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        tiempoPanel.add(tiempoTitle);
        tiempoPanel.add(Box.createVerticalStrut(15));

        // Usar el TableModel ya creado
        JTable tiempoTable = new JTable(tiempoEstudioTableModel);
        tiempoTable.setFillsViewportHeight(true);
        tiempoTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tiempoTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tiempoTable.setRowHeight(25);
        
        // Centrar columnas
        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tiempoTable.getColumnCount(); i++) {
            tiempoTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(tiempoTable);
        scrollPane.setPreferredSize(new Dimension(400, 200));
        scrollPane.setMaximumSize(new Dimension(400, 200));
        tiempoPanel.add(scrollPane);
        tiempoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statsPanel.add(tiempoPanel);
        statsPanel.add(Box.createVerticalStrut(30));

        sections.put("stats", statsPanel);
        contentPanel.add(statsPanel, "stats");
    }
    
    private JPanel createStatCard(String title, JLabel valueLabel) {
        JPanel card = AppStyle.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);
        AppStyle.styleHeadingLabel(titleLabel);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);

        card.add(Box.createVerticalStrut(10));
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(valueLabel);

        return card;
    }
    
    private void createExploreSection() {
        JPanel explorePanel = new JPanel();
        explorePanel.setName("explore");
        explorePanel.setLayout(new BoxLayout(explorePanel, BoxLayout.Y_AXIS));
        explorePanel.setBackground(AppStyle.BACKGROUND_COLOR);
        explorePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Título
        JLabel titleLabel = new JLabel("Explorar Cursos");
        AppStyle.styleTitleLabel(titleLabel);
        titleLabel.setForeground(AppStyle.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        explorePanel.add(titleLabel);
        explorePanel.add(Box.createVerticalStrut(30));

        // Panel de cursos
        JPanel coursesPanel = new JPanel();
        coursesPanel.setLayout(new BoxLayout(coursesPanel, BoxLayout.Y_AXIS));
        coursesPanel.setBackground(AppStyle.BACKGROUND_COLOR);

        // Obtener todos los cursos de la base de datos
        List<Curso> todosLosCursos = cursoDAO.buscarTodos();
        Set<Curso> cursosCompletados = usuario.getEstadisticas().getCursosCompletadosMap().entrySet().stream()
            .filter(Map.Entry::getValue)
            .map(Map.Entry::getKey)
            .collect(Collectors.toSet());

        // Filtrar cursos disponibles (no inscritos y no completados)
        List<Curso> cursosDisponibles = todosLosCursos.stream()
            .filter(curso -> !usuario.getCursosInscritos().contains(curso) && !cursosCompletados.contains(curso))
            .collect(Collectors.toList());

        if (cursosDisponibles.isEmpty()) {
            JLabel noCoursesLabel = new JLabel("No hay cursos disponibles en este momento");
            AppStyle.styleBodyLabel(noCoursesLabel);
            noCoursesLabel.setForeground(AppStyle.TEXT_SECONDARY);
            noCoursesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            coursesPanel.add(noCoursesLabel);
        } else {
            for (Curso curso : cursosDisponibles) {
                JPanel courseCard = createCourseCard(curso.getTitulo(), curso.getDescripcion());
                
                // Información adicional del curso
                JLabel categoryLabel = new JLabel("Categoría: " + curso.getCategoria());
                AppStyle.styleBodyLabel(categoryLabel);
                categoryLabel.setForeground(AppStyle.TEXT_SECONDARY);
                courseCard.add(categoryLabel);
                
                JLabel difficultyLabel = new JLabel("Dificultad: " + curso.getDificultad());
                AppStyle.styleBodyLabel(difficultyLabel);
                difficultyLabel.setForeground(AppStyle.TEXT_SECONDARY);
                courseCard.add(difficultyLabel);
                
                // Botón de inscripción
                JButton enrollButton = AppStyle.createModernButton("Inscribirse");
                enrollButton.setAlignmentX(Component.CENTER_ALIGNMENT);
                enrollButton.addActionListener(e -> {
                    if (enrollCourseListener != null) {
                        enrollCourseListener.accept(curso);
                    }
                });
                
                courseCard.add(Box.createVerticalStrut(10));
                courseCard.add(enrollButton);
                coursesPanel.add(courseCard);
                coursesPanel.add(Box.createVerticalStrut(20));
            }
        }

        // Scroll pane para los cursos
        JScrollPane scrollPane = new JScrollPane(coursesPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(AppStyle.BACKGROUND_COLOR);
        AppStyle.styleScrollPane(scrollPane);

        explorePanel.add(scrollPane);
        sections.put("explore", explorePanel);
        contentPanel.add(explorePanel, "explore");
    }
    
    private JPanel createCourseCard(String title, String description) {
        JPanel card = AppStyle.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JLabel titleLabel = new JLabel(title);
        AppStyle.styleHeadingLabel(titleLabel);
        titleLabel.setForeground(AppStyle.TEXT_PRIMARY);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(10));

        JLabel descLabel = new JLabel("<html><body style='width: 300px'>" + description + "</body></html>");
        AppStyle.styleBodyLabel(descLabel);
        descLabel.setForeground(AppStyle.TEXT_SECONDARY);
        card.add(descLabel);

        return card;
    }
    
    private void createMyCoursesSection() {
        JPanel myCoursesPanel = AppStyle.createCardPanel();
        myCoursesPanel.setName("mis_cursos");
        myCoursesPanel.setLayout(new BoxLayout(myCoursesPanel, BoxLayout.Y_AXIS));
        myCoursesPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        myCoursesPanel.setBackground(AppStyle.BACKGROUND_COLOR);

        // Título
        JLabel titleLabel = new JLabel("Mis Cursos");
        AppStyle.styleTitleLabel(titleLabel);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        myCoursesPanel.add(titleLabel);
        myCoursesPanel.add(Box.createVerticalStrut(40));

        // Obtener cursos inscritos del usuario
        List<Curso> cursosInscritos = usuario.getCursosInscritos();

        if (cursosInscritos.isEmpty()) {
            JPanel emptyPanel = new JPanel();
            emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
            emptyPanel.setOpaque(false);
            emptyPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel noCoursesLabel = new JLabel("No estás inscrito en ningún curso");
            AppStyle.styleHeadingLabel(noCoursesLabel);
            noCoursesLabel.setForeground(AppStyle.TEXT_SECONDARY);
            noCoursesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            emptyPanel.add(noCoursesLabel);

            JLabel suggestionLabel = new JLabel("¡Explora los cursos disponibles para comenzar a aprender!");
            AppStyle.styleBodyLabel(suggestionLabel);
            suggestionLabel.setForeground(AppStyle.TEXT_SECONDARY);
            suggestionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            emptyPanel.add(Box.createVerticalStrut(10));
            emptyPanel.add(suggestionLabel);

            JButton exploreButton = AppStyle.createModernButton("Explorar Cursos");
            exploreButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            exploreButton.addActionListener(e -> cardLayout.show(contentPanel, "explore"));
            emptyPanel.add(Box.createVerticalStrut(20));
            emptyPanel.add(exploreButton);

            myCoursesPanel.add(Box.createVerticalGlue());
            myCoursesPanel.add(emptyPanel);
            myCoursesPanel.add(Box.createVerticalGlue());
        } else {
            // Grid de dos columnas para las tarjetas de curso
            JPanel cardsPanel = new JPanel();
            cardsPanel.setOpaque(false);
            cardsPanel.setLayout(new GridLayout(0, 2, 32, 32)); // 2 columnas, buen espaciado

            for (Curso curso : cursosInscritos) {
                cardsPanel.add(createModernCourseCard(curso));
            }

            JScrollPane scrollPane = new JScrollPane(cardsPanel);
            scrollPane.setBorder(null);
            scrollPane.setBackground(AppStyle.BACKGROUND_COLOR);
            AppStyle.styleScrollPane(scrollPane);
            scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
            myCoursesPanel.add(scrollPane);
        }

        sections.put("mis_cursos", myCoursesPanel);
        contentPanel.add(myCoursesPanel, "mis_cursos");
    }

    private JPanel createModernCourseCard(Curso curso) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
            )
        ));
        card.setMaximumSize(new Dimension(400, 260));
        card.setPreferredSize(new Dimension(380, 260));
        card.setAlignmentY(Component.CENTER_ALIGNMENT);
        card.setOpaque(true);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.setFocusable(false);
        card.setToolTipText(curso.getDescripcion());
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Sombra (simulada)
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 8, 0, new Color(230, 230, 230)),
            card.getBorder()
        ));

        // Título del curso
        JLabel titleLabel = new JLabel(curso.getTitulo());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(33, 47, 60));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));

        // Descripción del curso
        JLabel descLabel = new JLabel("<html><div style='width:320px; color:#566573;'>" + curso.getDescripcion() + "</div></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(descLabel);
        card.add(Box.createVerticalStrut(12));

        // Info con iconos grandes
        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 18, 0));

        JLabel categoryLabel = new JLabel("<html><span style='font-size:18px;'>📚</span> <span style='color:#2980b9;'>" + curso.getCategoria() + "</span></html>");
        categoryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        infoPanel.add(categoryLabel);

        JLabel difficultyLabel = new JLabel("<html><span style='font-size:18px;'>🎯</span> <span style='color:#27ae60;'>" + curso.getDificultad() + "</span></html>");
        difficultyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        infoPanel.add(difficultyLabel);

        card.add(infoPanel);
        card.add(Box.createVerticalStrut(18));

        // Barra de progreso personalizada
        Optional<ProgresoUsuario> progresoOpt = usuario.getProgresoPorCurso(curso);
        double porcentajeCompletado = progresoOpt.map(ProgresoUsuario::getPorcentajeCompletado).orElse(0.0);

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue((int) porcentajeCompletado);
        progressBar.setStringPainted(true);
        progressBar.setString(String.format("%.1f%%", porcentajeCompletado));
        progressBar.setForeground(new Color(41, 128, 185));
        progressBar.setBackground(new Color(230, 230, 230));
        progressBar.setPreferredSize(new Dimension(320, 28));
        progressBar.setMaximumSize(new Dimension(320, 28));
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        progressBar.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        card.add(progressBar);
        card.add(Box.createVerticalStrut(18));

        // Botón de continuar con icono
        JButton continueButton = new JButton("▶ Continuar Curso");
        continueButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        continueButton.setBackground(new Color(41, 128, 185));
        continueButton.setForeground(Color.WHITE);
        continueButton.setFocusPainted(false);
        continueButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        continueButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        continueButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        continueButton.addActionListener(e -> {
            if (continueCourseListener != null) {
                continueCourseListener.accept(curso);
            }
        });
        continueButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                continueButton.setBackground(new Color(21, 67, 96));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                continueButton.setBackground(new Color(41, 128, 185));
            }
        });
        card.add(continueButton);

        return card;
    }
    
    private void createImportSection() {
        JPanel importPanel = AppStyle.createCardPanel();
        importPanel.setName("importar");
        importPanel.setLayout(new BoxLayout(importPanel, BoxLayout.Y_AXIS));
        importPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Título
        JLabel titleLabel = new JLabel("Importar Curso");
        AppStyle.styleTitleLabel(titleLabel);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        importPanel.add(titleLabel);
        importPanel.add(Box.createVerticalStrut(40));

        // Área de arrastrar y soltar
        JPanel dropPanel = AppStyle.createCardPanel();
        dropPanel.setPreferredSize(new Dimension(600, 200));
        dropPanel.setMaximumSize(new Dimension(600, 200));
        dropPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        dropPanel.setBorder(BorderFactory.createDashedBorder(AppStyle.PRIMARY_COLOR, 2, 5));

        JLabel dropLabel = new JLabel("Arrastra y suelta tu archivo JSON aquí");
        AppStyle.styleBodyLabel(dropLabel);
        dropLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        dropPanel.add(dropLabel);

        // Implementar drag & drop
        dropPanel.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            public boolean importData(TransferSupport support) {
                if (!canImport(support)) {
                    return false;
                }

                try {
                    List<File> files = (List<File>) support.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    if (files.size() > 0) {
                        File file = files.get(0);
                        if (file.getName().toLowerCase().endsWith(".json")) {
                            importarArchivo(file);
                            return true;
                        } else {
                            JOptionPane.showMessageDialog(importPanel,
                                "Por favor, selecciona un archivo JSON",
                                "Formato no válido",
                                JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return false;
            }
        });

        // Hacer el panel droppable
        new DropTarget(dropPanel, new DropTargetAdapter() {
            @Override
            public void dragEnter(DropTargetDragEvent dtde) {
                dropPanel.setBorder(BorderFactory.createDashedBorder(AppStyle.ACCENT_COLOR, 2, 5));
                dropPanel.repaint();
            }

            @Override
            public void dragExit(DropTargetEvent dte) {
                dropPanel.setBorder(BorderFactory.createDashedBorder(AppStyle.PRIMARY_COLOR, 2, 5));
                dropPanel.repaint();
            }

            @Override
            public void drop(DropTargetDropEvent dtde) {
                dropPanel.setBorder(BorderFactory.createDashedBorder(AppStyle.PRIMARY_COLOR, 2, 5));
                dropPanel.repaint();
            }
        });

        importPanel.add(dropPanel);
        importPanel.add(Box.createVerticalStrut(20));

        // Botón de seleccionar archivo
        JButton selectButton = AppStyle.createModernButton("Seleccionar Archivo");
        selectButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        selectButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
                @Override
                public boolean accept(File f) {
                    return f.isDirectory() || f.getName().toLowerCase().endsWith(".json");
                }

                @Override
                public String getDescription() {
                    return "Archivos JSON (*.json)";
                }
            });

            int result = fileChooser.showOpenDialog(importPanel);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                importarArchivo(selectedFile);
            }
        });
        importPanel.add(selectButton);

        sections.put("importar", importPanel);
        contentPanel.add(importPanel, "importar");
    }

    private void importarArchivo(File file) {
        if (importFileListener != null) {
            importFileListener.accept(file);
        }
    }
    
    private void createCreateSection() {
        JPanel createPanel = AppStyle.createCardPanel();
        createPanel.setName("crear");
        createPanel.setLayout(new BoxLayout(createPanel, BoxLayout.Y_AXIS));
        createPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Título
        JLabel titleLabel = new JLabel("Crear Curso");
        AppStyle.styleTitleLabel(titleLabel);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        createPanel.add(titleLabel);
        createPanel.add(Box.createVerticalStrut(40));

        // Formulario
        JPanel formPanel = new JPanel(new GridLayout(0, 1, 0, 10));
        formPanel.setOpaque(false);
        
        StyledInputField tituloField = new StyledInputField("Título del curso", "Ingresa el título del curso", false);
        JTextArea descripcionArea = new JTextArea("Descripción detallada del curso");
        JComboBox<String> categoryCombo = new JComboBox<>(new String[]{"Programación", "Matemáticas", "Ciencias", "Idiomas"});
        JComboBox<String> dificultadCombo = new JComboBox<>(new String[]{"PRINCIPIANTE", "INTERMEDIO", "AVANZADO"});
        
        AppStyle.styleInputField(descripcionArea);
        AppStyle.styleComboBox(categoryCombo);
        AppStyle.styleComboBox(dificultadCombo);
        
        formPanel.add(tituloField);
        formPanel.add(descripcionArea);
        formPanel.add(categoryCombo);
        formPanel.add(dificultadCombo);

        createPanel.add(formPanel);
        createPanel.add(Box.createVerticalStrut(40));

        // Botón de crear
        JButton createButton = AppStyle.createModernButton("Crear Curso");
        createButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        createPanel.add(createButton);

        sections.put("crear", createPanel);
        contentPanel.add(createPanel, "crear");

        createButton.addActionListener(e -> {
            if (createCourseListener != null) {
                DatosCurso datos = new DatosCurso(
                    tituloField.getText(),
                    descripcionArea.getText(),
                    (String)categoryCombo.getSelectedItem(),
                    (String)dificultadCombo.getSelectedItem()
                );
                createCourseListener.accept(datos);
            }
        });
    }
    
    private void createRankingSection() {
        JPanel rankingPanel = new JPanel();
        rankingPanel.setName("ranking");
        rankingPanel.setLayout(new BoxLayout(rankingPanel, BoxLayout.Y_AXIS));
        rankingPanel.setBackground(AppStyle.BACKGROUND_COLOR);
        rankingPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Título con mejor diseño
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("🏆 Ranking de Usuarios");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(52, 73, 94));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("¡Compite con otros estudiantes y alcanza la cima!");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(AppStyle.TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitleLabel);

        rankingPanel.add(titlePanel);
        rankingPanel.add(Box.createVerticalStrut(30));

        // Panel de filtros mejorado
        JPanel filterPanel = createModernFilterPanel();
        rankingPanel.add(filterPanel);
        rankingPanel.add(Box.createVerticalStrut(25));

        // Panel principal con dos columnas
        JPanel mainContentPanel = new JPanel(new GridLayout(1, 2, 25, 0));
        mainContentPanel.setOpaque(false);

        // Panel izquierdo - Tabla de ranking
        JPanel rankingTablePanel = createRankingTablePanel();
        mainContentPanel.add(rankingTablePanel);

        // Panel derecho - Estadísticas del usuario
        JPanel userStatsPanel = createUserStatsPanel();
        mainContentPanel.add(userStatsPanel);

        rankingPanel.add(mainContentPanel);

        sections.put("ranking", rankingPanel);
        contentPanel.add(rankingPanel, "ranking");
    }

    private JPanel createModernFilterPanel() {
        JPanel panel = AppStyle.createCardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel filterTitle = new JLabel("📊 Seleccionar Criterio de Ranking");
        filterTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        filterTitle.setForeground(AppStyle.PRIMARY_COLOR);
        filterTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(filterTitle);
        panel.add(Box.createVerticalStrut(15));

        JPanel filterContent = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        filterContent.setOpaque(false);

        JLabel filterLabel = new JLabel("Ordenar por:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        filterLabel.setForeground(AppStyle.TEXT_PRIMARY);
        filterContent.add(filterLabel);

        String[] rankingOptions = {"⏱️ Tiempo de Estudio", "🎯 Porcentaje de Aciertos", "📚 Cursos Completados"};
        JComboBox<String> rankingCombo = new JComboBox<>(rankingOptions);
        rankingCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rankingCombo.setPreferredSize(new Dimension(220, 40));
        rankingCombo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        filterContent.add(rankingCombo);

        panel.add(filterContent);

        // Action listener para el combo box
        rankingCombo.addActionListener(e -> {
            String selectedOption = (String) rankingCombo.getSelectedItem();
            Object[][] newData = getRankingData(selectedOption);
            
            // Actualizar la tabla (necesitamos acceder a la tabla desde el panel padre)
            updateRankingTable(selectedOption, newData);
        });

        return panel;
    }

    private void updateRankingTable(String rankingType, Object[][] newData) {
        // Buscar la tabla en el panel de ranking
        JPanel rankingPanel = sections.get("ranking");
        if (rankingPanel != null) {
            // Buscar el JTable en el panel
            JTable rankingTable = findTableInPanel(rankingPanel);
            if (rankingTable != null) {
                String[] columnNames = {"Posición", "Usuario", "Valor", "Detalles"};
                javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(newData, columnNames);
                rankingTable.setModel(model);
                
                // Reaplicar los estilos
                styleRankingTable(rankingTable);
                
                // Actualizar posición del usuario
                JLabel userPositionLabel = findUserPositionLabel(rankingPanel);
                if (userPositionLabel != null) {
                    updateUserPosition(userPositionLabel, rankingType, newData);
                }
            }
        }
    }

    private JTable findTableInPanel(JPanel panel) {
        for (Component comp : panel.getComponents()) {
            if (comp instanceof JTable) {
                return (JTable) comp;
            } else if (comp instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) comp;
                if (scrollPane.getViewport().getView() instanceof JTable) {
                    return (JTable) scrollPane.getViewport().getView();
                }
            } else if (comp instanceof JPanel) {
                JTable found = findTableInPanel((JPanel) comp);
                if (found != null) return found;
            }
        }
        return null;
    }

    private JLabel findUserPositionLabel(JPanel panel) {
        for (Component comp : panel.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                if (label.getText().contains("Cargando") || label.getText().contains("Posición")) {
                    return label;
                }
            } else if (comp instanceof JPanel) {
                JLabel found = findUserPositionLabel((JPanel) comp);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void styleRankingTable(JTable table) {
        // Estilo general de la tabla
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setGridColor(new Color(230, 230, 230));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(5, 5));
        
        // Header de la tabla
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(52, 73, 94));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

        // Renderer personalizado para las posiciones con medallas
        table.getColumnModel().getColumn(0).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                
                if (value != null) {
                    String pos = value.toString();
                    if (pos.equals("#1")) {
                        setText("🥇 " + pos);
                        setForeground(new Color(255, 215, 0)); // Dorado
                        setFont(AppStyle.BODY_FONT.deriveFont(Font.BOLD, 16f));
                    } else if (pos.equals("#2")) {
                        setText("🥈 " + pos);
                        setForeground(new Color(192, 192, 192)); // Plateado
                        setFont(AppStyle.BODY_FONT.deriveFont(Font.BOLD, 16f));
                    } else if (pos.equals("#3")) {
                        setText("🥉 " + pos);
                        setForeground(new Color(205, 127, 50)); // Bronce
                        setFont(AppStyle.BODY_FONT.deriveFont(Font.BOLD, 16f));
                    } else {
                        setText(pos);
                        setForeground(AppStyle.TEXT_PRIMARY);
                        setFont(AppStyle.BODY_FONT.deriveFont(Font.BOLD, 14f));
                    }
                }
                
                return c;
            }
        });
        
        // Renderer para otras columnas
        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                setFont(AppStyle.BODY_FONT.deriveFont(Font.PLAIN, 13f));
                return c;
            }
        };
        
        for (int i = 1; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Ajustar anchos de columnas
        table.getColumnModel().getColumn(0).setPreferredWidth(80);   // Posición
        table.getColumnModel().getColumn(1).setPreferredWidth(150);  // Usuario
        table.getColumnModel().getColumn(2).setPreferredWidth(100);  // Valor
        table.getColumnModel().getColumn(3).setPreferredWidth(150);  // Detalles
    }

    private JPanel createUserStatsPanel() {
        JPanel panel = AppStyle.createCardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel statsTitle = new JLabel("👤 Tu Posición");
        statsTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        statsTitle.setForeground(AppStyle.PRIMARY_COLOR);
        statsTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(statsTitle);
        panel.add(Box.createVerticalStrut(20));

        // Posición actual del usuario
        JLabel userPositionLabel = new JLabel("Cargando...");
        userPositionLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        userPositionLabel.setForeground(AppStyle.TEXT_PRIMARY);
        userPositionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(userPositionLabel);
        panel.add(Box.createVerticalStrut(25));

        // Estadísticas del usuario
        EstadisticasUsuario stats = usuario.getEstadisticas();
        
        // Tiempo total con promedio diario
        double promedioDiario = stats.getTiempoPromedioEstudioPorDia();
        panel.add(createUserStatCard("⏱️ Tiempo Total", 
            String.format("%s\n%.1f min/día", 
                formatearTiempoUsuario(stats, false),
                promedioDiario), 
            new Color(52, 152, 219)));
        panel.add(Box.createVerticalStrut(10));
        
        // Precisión con detalles
        int totalRespuestas = stats.getTotalRespuestasCorrectas() + stats.getTotalRespuestasIncorrectas();
        panel.add(createUserStatCard("🎯 Precisión", 
            String.format("%.1f%%\n%d correctas de %d", 
                stats.getPorcentajeRespuestasCorrectas(),
                stats.getTotalRespuestasCorrectas(),
                totalRespuestas), 
            new Color(46, 204, 113)));
        panel.add(Box.createVerticalStrut(10));
        
        // Cursos completados con porcentaje
        int totalCursos = usuario.getCursosInscritos().size();
        int completados = stats.getTotalCursosCompletados();
        double porcentajeCompletados = totalCursos > 0 ? 
            (double) completados / totalCursos * 100 : 0;
        panel.add(createUserStatCard("📚 Cursos", 
            String.format("%d completados\n%d en progreso (%.1f%%)", 
                completados,
                totalCursos - completados,
                porcentajeCompletados), 
            new Color(155, 89, 182)));
        panel.add(Box.createVerticalStrut(10));
        
        // Racha con máxima
        panel.add(createUserStatCard("🔥 Racha", 
            String.format("%d días\nMáxima: %d días", 
                stats.getRachaActual(),
                stats.getRachaMaxima()), 
            new Color(231, 76, 60)));

        return panel;
    }

    private JPanel createUserStatCard(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.setMaximumSize(new Dimension(300, 80));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(AppStyle.TEXT_SECONDARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);

        card.add(Box.createVerticalStrut(5));

        // Separar el valor en líneas si contiene \n
        String[] lines = value.split("\n");
        for (int i = 0; i < lines.length; i++) {
            JLabel valueLabel = new JLabel(lines[i]);
            valueLabel.setFont(new Font("Segoe UI", Font.BOLD, i == 0 ? 14 : 12));
            valueLabel.setForeground(i == 0 ? color : AppStyle.TEXT_SECONDARY);
            valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.add(valueLabel);
            
            if (i < lines.length - 1) {
                card.add(Box.createVerticalStrut(4));
            }
        }

        return card;
    }

    public void setLogoutActionListener(ActionListener listener) {
        // Buscar el botón de cerrar sesión en el sidebar
        for (Component comp : sidebar.getComponents()) {
            if (comp instanceof JButton && ((JButton)comp).getText().equals("Cerrar Sesión")) {
                ((JButton)comp).addActionListener(listener);
                break;
            }
        }
    }

    // Métodos para configurar listeners
    public void setEnrollCourseListener(Consumer<Curso> listener) {
        this.enrollCourseListener = listener;
    }

    public void setContinueCourseListener(Consumer<Curso> listener) {
        this.continueCourseListener = listener;
    }

    public void setSaveProfileListener(Consumer<DatosPerfil> listener) {
        this.saveProfileListener = listener;
    }

    public void setImportFileListener(Consumer<File> listener) {
        this.importFileListener = listener;
    }

    public void setCreateCourseListener(Consumer<DatosCurso> listener) {
        this.createCourseListener = listener;
    }

    public void setNavigationListener(Consumer<String> listener) {
        this.navigationListener = listener;
    }

    public String getSeccionActual() {
        return seccionActual;
    }

    public void mostrarSeccion(String seccion) {
        this.seccionActual = seccion;
        cardLayout.show(contentPanel, seccion);
    }

    public void actualizarValoresEstadisticas(EstadisticasUsuario stats) {
        // Actualizar el texto de los JLabels
        cursosCompletadosLabel.setText(String.valueOf(stats.getTotalCursosCompletados()));
        respuestasCorrectasLabel.setText(String.valueOf(stats.getTotalRespuestasCorrectas()));
        precisionLabel.setText(String.format("%.1f%%", stats.getPorcentajeRespuestasCorrectas()));
        tiempoTotalLabel.setText(formatearTiempoUsuario(stats, false));
        rachaActualLabel.setText(stats.getRachaActual() + " días");
        rachaMaximaLabel.setText(stats.getRachaMaxima() + " días");

        // Actualizar los datos de la tabla
        tiempoEstudioTableModel.setRowCount(0); // Limpiar datos anteriores
        stats.getTiempoEstudioPorDia().entrySet().stream()
            .sorted(Map.Entry.<LocalDate, Integer>comparingByKey().reversed())
            .forEach(entry -> {
                tiempoEstudioTableModel.addRow(new Object[]{
                    entry.getKey().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    formatearTiempoDesdeSegundos((long) entry.getValue() * 60)
                });
            });
    }

    private Object[][] getRankingData(String rankingType) {
        try {
            UsuarioDAO usuarioDAO = UsuarioDAOFactory.crearDAO();
            List<Usuario> todosLosUsuarios = usuarioDAO.buscarTodos();
            
            // Crear lista de usuarios con sus estadísticas
            List<RankingEntry> rankingEntries = new ArrayList<>();
            
            for (Usuario user : todosLosUsuarios) {
                EstadisticasUsuario stats = user.getEstadisticas();
                if (stats != null) {
                    RankingEntry entry = new RankingEntry();
                    entry.usuario = user;
                    entry.estadisticas = stats;
                    
                    switch (rankingType) {
                        case "⏱️ Tiempo de Estudio":
                            entry.valor = stats.getTotalTiempoEstudioMinutos();
                            entry.valorFormateado = formatearTiempoUsuario(stats, false);
                            entry.detalles = String.format("Promedio diario: %.1f min", stats.getTiempoPromedioEstudioPorDia());
                            break;
                        case "🎯 Porcentaje de Aciertos":
                            double porcentaje = stats.getPorcentajeRespuestasCorrectas();
                            entry.valor = (int) Math.round(porcentaje);
                            entry.valorFormateado = String.format("%.1f%%", porcentaje);
                            entry.detalles = String.format("%d correctas de %d totales", 
                                stats.getTotalRespuestasCorrectas(),
                                stats.getTotalRespuestasCorrectas() + stats.getTotalRespuestasIncorrectas());
                            break;
                        case "📚 Cursos Completados":
                            entry.valor = stats.getTotalCursosCompletados();
                            entry.valorFormateado = String.valueOf(entry.valor);
                            entry.detalles = String.format("%d en progreso", 
                                user.getCursosInscritos().size() - stats.getTotalCursosCompletados());
                            break;
                    }
                    
                    rankingEntries.add(entry);
                }
            }
            
            // Ordenar por valor (descendente)
            rankingEntries.sort((a, b) -> Integer.compare(b.valor, a.valor));
            
            // Crear matriz de datos para la tabla
            Object[][] data = new Object[rankingEntries.size()][4];
            for (int i = 0; i < rankingEntries.size(); i++) {
                RankingEntry entry = rankingEntries.get(i);
                data[i][0] = "#" + (i + 1);
                data[i][1] = entry.usuario.getNombreUsuario();
                data[i][2] = entry.valorFormateado;
                data[i][3] = entry.detalles;
            }
            
            return data;
            
        } catch (Exception e) {
            System.err.println("Error al obtener datos de ranking: " + e.getMessage());
            e.printStackTrace();
            return new Object[][]{{"Error", "Error al cargar datos", "", ""}};
        }
    }

    private JPanel createRankingTablePanel() {
        JPanel panel = AppStyle.createCardPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel tableTitle = new JLabel("🏅 Top Usuarios");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(AppStyle.PRIMARY_COLOR);
        tableTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(tableTitle);
        panel.add(Box.createVerticalStrut(15));

        // Crear tabla de ranking
        String[] columnNames = {"Posición", "Usuario", "Valor", "Detalles"};
        Object[][] data = getRankingData("⏱️ Tiempo de Estudio");
        
        JTable rankingTable = new JTable(data, columnNames);
        styleRankingTable(rankingTable);
        rankingTable.setRowHeight(55);

        JScrollPane scrollPane = new JScrollPane(rankingTable);
        scrollPane.setPreferredSize(new Dimension(500, 350));
        scrollPane.setMaximumSize(new Dimension(500, 350));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        panel.add(scrollPane);

        return panel;
    }

    // Clase auxiliar para el ranking
    private static class RankingEntry {
        Usuario usuario;
        EstadisticasUsuario estadisticas;
        int valor;
        String valorFormateado;
        String detalles;
    }

    // Método auxiliar para formatear tiempo en formato H:MM:SS (versión con segundos)
    private String formatearTiempoCompleto(int minutos) {
        // Convertir minutos a segundos para mayor precisión
        long segundos = (long) minutos * 60;
        return formatearTiempoDesdeSegundos(segundos);
    }

    // Método auxiliar para formatear tiempo desde segundos en formato H:MM:SS
    private String formatearTiempoDesdeSegundos(long segundos) {
        long horas = segundos / 3600;
        long min = (segundos % 3600) / 60;
        long seg = segundos % 60;
        
        return String.format("%d:%02d:%02d", horas, min, seg);
    }

    // Método para formatear el tiempo de estudio del usuario
    private String formatearTiempoUsuario(EstadisticasUsuario stats) {
        return formatearTiempoUsuario(stats, false);
    }
    private String formatearTiempoUsuario(EstadisticasUsuario stats, boolean usarTemporal) {
        long segundos;
        if (usarTemporal && stats.getTiempoEstudioTemporalSegundos() >= 0) {
            segundos = stats.getTiempoEstudioTemporalSegundos();
        } else {
            segundos = stats.getTotalTiempoEstudioSegundos();
        }
        return formatearTiempoDesdeSegundos(segundos);
    }

    private void updateUserPosition(JLabel positionLabel, String rankingType, Object[][] data) {
        String currentUser = usuario.getNombreUsuario();
        for (int i = 0; i < data.length; i++) {
            if (data[i][1].equals(currentUser)) {
                String position = data[i][0].toString();
                String value = data[i][2].toString();
                String details = data[i][3].toString();
                
                String displayText = String.format("Posición %s - %s (%s)", position, value, details);
                positionLabel.setText(displayText);
                return;
            }
        }
        positionLabel.setText("No estás en el ranking actual");
    }

    public void actualizarVistaCursos(Usuario usuario) {
        // Actualiza el objeto usuario de la vista y recrea las secciones de cursos.
        this.usuario = usuario;
        
        // Eliminar las secciones antiguas para evitar duplicados
        contentPanel.remove(sections.get("explore"));
        contentPanel.remove(sections.get("mis_cursos"));
        
        // Recrear con datos frescos
        createExploreSection();
        createMyCoursesSection();
        
        contentPanel.revalidate();
        contentPanel.repaint();
    }
} 