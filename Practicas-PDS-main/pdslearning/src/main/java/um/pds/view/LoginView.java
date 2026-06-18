package um.pds.view;

import um.pds.view.components.StyledInputField;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Timer;
import java.util.TimerTask;

public class LoginView extends JFrame {
    private StyledInputField usernameField;
    private StyledInputField passwordField;
    private JButton loginButton;
    private JLabel registerLink;
    private JLabel errorLabel;
    private JPanel contentPanel;
    private Timer animationTimer;
    private float opacity = 0f;
    private boolean isAnimating = false;
    
    public LoginView() {
        setTitle("PDS Learning - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 600);
        setMinimumSize(new Dimension(400, 600));
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Panel principal con fondo degradado
        contentPanel = AppStyle.createGradientPanel(AppStyle.PRIMARY_COLOR, AppStyle.SECONDARY_COLOR);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        // Título
        JLabel titleLabel = new JLabel("PDS Learning");
        AppStyle.styleTitleLabel(titleLabel);
        titleLabel.setForeground(AppStyle.TEXT_LIGHT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(40));
        
        // Campos de entrada
        usernameField = new StyledInputField("Usuario", "Ingresa tu nombre de usuario", false);
        usernameField.setMaximumSize(new Dimension(320, 60));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(usernameField);
        contentPanel.add(Box.createVerticalStrut(20));
        
        passwordField = new StyledInputField("Contraseña", "Ingresa tu contraseña", true);
        passwordField.setMaximumSize(new Dimension(320, 60));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(passwordField);
        contentPanel.add(Box.createVerticalStrut(30));
        
        // Botón de login
        loginButton = AppStyle.createModernButton("Iniciar Sesión");
        loginButton.setPreferredSize(new Dimension(320, 45));
        loginButton.setMaximumSize(new Dimension(320, 45));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(loginButton);
        contentPanel.add(Box.createVerticalStrut(30));
        
        // Enlace de registro
        registerLink = new JLabel("¿No tienes una cuenta? Regístrate aquí");
        AppStyle.styleLinkLabel(registerLink);
        registerLink.setForeground(AppStyle.TEXT_LIGHT);
        registerLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(registerLink);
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
    
    public void setLoginActionListener(ActionListener listener) {
        loginButton.addActionListener(listener);
    }
    
    public void setRegisterActionListener(ActionListener listener) {
        registerLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                listener.actionPerformed(new ActionEvent(this, 
                    ActionEvent.ACTION_PERFORMED, "register"));
            }
        });
    }
    
    public String getUsername() {
        return usernameField.getText();
    }
    
    public String getPassword() {
        return passwordField.getText();
    }
    
    public void setError(String error) {
        errorLabel.setText(error);
        if (error != null && !error.isEmpty()) {
            usernameField.setError(error);
            passwordField.setError(error);
        } else {
            usernameField.setError(null);
            passwordField.setError(null);
        }
    }
    
    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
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