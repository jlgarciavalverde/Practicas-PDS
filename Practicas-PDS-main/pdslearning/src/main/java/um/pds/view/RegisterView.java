package um.pds.view;

import um.pds.view.components.StyledInputField;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.Timer;
import java.util.TimerTask;

public class RegisterView extends JFrame {
    private StyledInputField nombreRealField;
    private StyledInputField nombreUsuarioField;
    private StyledInputField emailField;
    private StyledInputField passwordField;
    private StyledInputField confirmPasswordField;
    private JSpinner fechaNacimientoSpinner;
    private JCheckBox premiumCheckBox;
    private JButton registerButton;
    private JLabel loginLink;
    private JLabel errorLabel;
    private JPanel contentPanel;
    private Timer animationTimer;
    private float opacity = 0f;
    private boolean isAnimating = false;
    
    public RegisterView() {
        setTitle("PDS Learning - Registro");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 800);
        setMinimumSize(new Dimension(500, 800));
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal con fondo degradado
        contentPanel = AppStyle.createGradientPanel(AppStyle.PRIMARY_COLOR, AppStyle.SECONDARY_COLOR);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Título
        JLabel titleLabel = new JLabel("Crear Cuenta");
        AppStyle.styleTitleLabel(titleLabel);
        titleLabel.setForeground(AppStyle.TEXT_LIGHT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(40));

        // Campos de entrada
        nombreRealField = new StyledInputField("Nombre real", "Ingresa tu nombre completo", false);
        nombreRealField.setMaximumSize(new Dimension(400, 60));
        nombreRealField.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(nombreRealField);
        contentPanel.add(Box.createVerticalStrut(20));

        nombreUsuarioField = new StyledInputField("Nombre de usuario", "Elige un nombre de usuario", false);
        nombreUsuarioField.setMaximumSize(new Dimension(400, 60));
        nombreUsuarioField.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(nombreUsuarioField);
        contentPanel.add(Box.createVerticalStrut(20));

        emailField = new StyledInputField("Email", "Ingresa tu correo electrónico", false);
        emailField.setMaximumSize(new Dimension(400, 60));
        emailField.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(emailField);
        contentPanel.add(Box.createVerticalStrut(20));

        passwordField = new StyledInputField("Contraseña", "Ingresa tu contraseña", true);
        passwordField.setMaximumSize(new Dimension(400, 60));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(passwordField);
        contentPanel.add(Box.createVerticalStrut(20));

        confirmPasswordField = new StyledInputField("Confirmar Contraseña", "Repite tu contraseña", true);
        confirmPasswordField.setMaximumSize(new Dimension(400, 60));
        confirmPasswordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(confirmPasswordField);
        contentPanel.add(Box.createVerticalStrut(30));

        // Fecha de nacimiento con estilo moderno
        JPanel fechaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        fechaPanel.setBackground(AppStyle.CARD_BACKGROUND);
        fechaPanel.setOpaque(false);
        
        JLabel fechaLabel = new JLabel("Fecha de nacimiento:");
        AppStyle.styleBodyLabel(fechaLabel);
        fechaPanel.add(fechaLabel);
        
        SpinnerDateModel dateModel = new SpinnerDateModel();
        fechaNacimientoSpinner = new JSpinner(dateModel) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                super.paintComponent(g);
            }
        };
        fechaNacimientoSpinner.setEditor(new JSpinner.DateEditor(fechaNacimientoSpinner, "dd/MM/yyyy"));
        fechaNacimientoSpinner.setPreferredSize(new Dimension(150, 35));
        fechaNacimientoSpinner.setFont(AppStyle.BODY_FONT);
        fechaNacimientoSpinner.setBackground(AppStyle.CARD_BACKGROUND);
        fechaNacimientoSpinner.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        fechaPanel.add(fechaNacimientoSpinner);
        fechaPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(fechaPanel);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Checkbox premium con estilo moderno
        premiumCheckBox = new JCheckBox("Quiero una cuenta premium") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                super.paintComponent(g);
            }
        };
        premiumCheckBox.setFont(AppStyle.BODY_FONT);
        premiumCheckBox.setBackground(AppStyle.CARD_BACKGROUND);
        premiumCheckBox.setForeground(AppStyle.TEXT_PRIMARY);
        premiumCheckBox.setFocusPainted(false);
        premiumCheckBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(premiumCheckBox);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Botón de registro
        registerButton = AppStyle.createModernButton("Registrarse");
        registerButton.setPreferredSize(new Dimension(400, 45));
        registerButton.setMaximumSize(new Dimension(400, 45));
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(registerButton);
        contentPanel.add(Box.createVerticalStrut(30));

        // Enlace de login
        loginLink = new JLabel("¿Ya tienes una cuenta? Inicia sesión aquí");
        AppStyle.styleLinkLabel(loginLink);
        loginLink.setForeground(AppStyle.TEXT_LIGHT);
        loginLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(loginLink);
        contentPanel.add(Box.createVerticalStrut(20));

        // Label de error
        errorLabel = new JLabel("");
        AppStyle.styleBodyLabel(errorLabel);
        errorLabel.setForeground(AppStyle.ERROR_COLOR);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        errorLabel.setVisible(false);
        contentPanel.add(errorLabel);

        add(contentPanel);
        startFadeInAnimation();
    }
    
    private void startFadeInAnimation() {
        if (animationTimer != null) {
            animationTimer.cancel();
        }
        
        animationTimer = new Timer();
        TimerTask fadeTask = new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    opacity += 0.1f;
                    if (opacity >= 1f) {
                        opacity = 1f;
                        animationTimer.cancel();
                        isAnimating = false;
                    }
                    contentPanel.setOpaque(true);
                    contentPanel.setBackground(new Color(
                        AppStyle.CARD_BACKGROUND.getRed(),
                        AppStyle.CARD_BACKGROUND.getGreen(),
                        AppStyle.CARD_BACKGROUND.getBlue(),
                        (int)(255 * opacity)
                    ));
                    repaint();
                });
            }
        };
        animationTimer.schedule(fadeTask, 0, 16); // ~60 FPS
    }
    
    public void setRegisterActionListener(ActionListener listener) {
        registerButton.addActionListener(listener);
    }
    
    public void setLoginActionListener(ActionListener listener) {
        loginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                listener.actionPerformed(new ActionEvent(this, 
                    ActionEvent.ACTION_PERFORMED, "login"));
            }
        });
    }
    
    public String getNombreReal() {
        return nombreRealField.getText();
    }
    
    public String getNombreUsuario() {
        return nombreUsuarioField.getText();
    }
    
    public String getEmail() {
        return emailField.getText();
    }
    
    public String getPassword() {
        return passwordField.getText();
    }
    
    public String getConfirmPassword() {
        return confirmPasswordField.getText();
    }
    
    public LocalDate getFechaNacimiento() {
        return ((java.util.Date)fechaNacimientoSpinner.getValue()).toInstant()
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate();
    }
    
    public boolean isPremium() {
        return premiumCheckBox.isSelected();
    }
    
    public void setError(String error) {
        errorLabel.setText(error);
        if (error != null && !error.isEmpty()) {
            nombreRealField.setError(error);
            nombreUsuarioField.setError(error);
            emailField.setError(error);
            passwordField.setError(error);
            confirmPasswordField.setError(error);
        } else {
            nombreRealField.setError(null);
            nombreUsuarioField.setError(null);
            emailField.setError(null);
            passwordField.setError(null);
            confirmPasswordField.setError(null);
        }
    }
    
    public void clearFields() {
        nombreRealField.setText("");
        nombreUsuarioField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        fechaNacimientoSpinner.setValue(new java.util.Date());
        premiumCheckBox.setSelected(false);
        setError(null);
    }
    
    @Override
    public void dispose() {
        if (animationTimer != null) {
            animationTimer.cancel();
        }
        super.dispose();
    }
} 