package um.pds.view.components;

import um.pds.view.AppStyle;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.*;

public class StyledInputField extends JPanel {
    private JLabel label;
    private JTextField textField;
    private JPasswordField passwordField;
    private JLabel errorLabel;
    private JLabel iconLabel;
    private boolean isPassword;
    private String placeholder;
    private javax.swing.Timer validationTimer;
    private Border defaultBorder;
    private Border focusBorder;
    private Border errorBorder;
    private Color defaultLabelColor;
    
    public StyledInputField(String labelText, String placeholder, boolean isPassword) {
        this.isPassword = isPassword;
        this.placeholder = placeholder;
        
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(AppStyle.CARD_BACKGROUND);
        
        // Configurar bordes
        defaultBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        );
        focusBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppStyle.PRIMARY_COLOR, 2),
            BorderFactory.createEmptyBorder(7, 11, 7, 11)
        );
        errorBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppStyle.ERROR_COLOR, 2),
            BorderFactory.createEmptyBorder(7, 11, 7, 11)
        );
        
        // Panel superior con label e icono
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(AppStyle.CARD_BACKGROUND);
        
        // Label
        label = new JLabel(labelText);
        defaultLabelColor = AppStyle.TEXT_PRIMARY;
        label.setForeground(defaultLabelColor);
        label.setFont(AppStyle.BODY_FONT);
        topPanel.add(label, BorderLayout.WEST);
        
        // Icono (inicialmente invisible)
        iconLabel = new JLabel();
        iconLabel.setPreferredSize(new Dimension(16, 16));
        iconLabel.setVisible(false);
        topPanel.add(iconLabel, BorderLayout.EAST);
        
        add(topPanel);
        add(Box.createVerticalStrut(5));
        
        // Panel del campo de texto
        JPanel fieldPanel = new JPanel(new BorderLayout());
        fieldPanel.setBackground(AppStyle.CARD_BACKGROUND);
        
        // Campo de texto
        if (isPassword) {
            passwordField = new JPasswordField();
            passwordField.setEchoChar('•');
            passwordField.setBorder(defaultBorder);
            passwordField.setFont(AppStyle.BODY_FONT);
            passwordField.setBackground(AppStyle.CARD_BACKGROUND);
            passwordField.setForeground(AppStyle.TEXT_PRIMARY);
            fieldPanel.add(passwordField, BorderLayout.CENTER);
            
            // Configurar placeholder y eventos
            setupPasswordField();
        } else {
            textField = new JTextField();
            textField.setBorder(defaultBorder);
            textField.setFont(AppStyle.BODY_FONT);
            textField.setBackground(AppStyle.CARD_BACKGROUND);
            textField.setForeground(AppStyle.TEXT_PRIMARY);
            fieldPanel.add(textField, BorderLayout.CENTER);
            
            // Configurar placeholder y eventos
            setupTextField();
        }
        
        add(fieldPanel);
        
        // Label de error
        errorLabel = new JLabel("");
        errorLabel.setFont(AppStyle.SMALL_FONT);
        errorLabel.setForeground(AppStyle.ERROR_COLOR);
        errorLabel.setVisible(false);
        add(Box.createVerticalStrut(2));
        add(errorLabel);
        
        // Configurar validación en tiempo real
        setupValidation();
    }
    
    private void setupPasswordField() {
        passwordField.putClientProperty("JTextField.placeholderText", placeholder);
        
        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                animateBorder(focusBorder);
                if (new String(passwordField.getPassword()).equals(placeholder)) {
                    passwordField.setText("");
                    passwordField.setEchoChar('•');
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                animateBorder(defaultBorder);
                if (passwordField.getPassword().length == 0) {
                    passwordField.setEchoChar((char)0);
                    passwordField.setText(placeholder);
                }
            }
        });
        
        // Mostrar placeholder inicialmente
        passwordField.setEchoChar((char)0);
        passwordField.setText(placeholder);
    }
    
    private void setupTextField() {
        textField.putClientProperty("JTextField.placeholderText", placeholder);
        
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                animateBorder(focusBorder);
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                animateBorder(defaultBorder);
                if (textField.getText().isEmpty()) {
                    textField.setText(placeholder);
                }
            }
        });
        
        // Mostrar placeholder inicialmente
        textField.setText(placeholder);
    }
    
    private void setupValidation() {
        validationTimer = new javax.swing.Timer(500, e -> {
            String text = isPassword ? new String(passwordField.getPassword()) : textField.getText();
            validateInput(text);
        });
        validationTimer.setRepeats(false);

        KeyListener keyListener = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (validationTimer != null) {
                    validationTimer.restart();
                }
            }
        };
        
        if (isPassword) {
            passwordField.addKeyListener(keyListener);
        } else {
            textField.addKeyListener(keyListener);
        }
    }
    
    private void validateInput(String text) {
        if (isPassword) {
            if (text.length() < 8) {
                showError("La contraseña debe tener al menos 8 caracteres");
            } else {
                clearError();
            }
        } else if (label.getText().toLowerCase().contains("email")) {
            if (!text.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                showError("Ingresa un correo electrónico válido");
            } else {
                clearError();
            }
        }
    }
    
    private void animateBorder(Border targetBorder) {
        if (isPassword) {
            passwordField.setBorder(targetBorder);
        } else {
            textField.setBorder(targetBorder);
        }
    }
    
    public String getText() {
        if (isPassword) {
            String text = new String(passwordField.getPassword());
            return text.equals(placeholder) ? "" : text;
        } else {
            String text = textField.getText();
            return text.equals(placeholder) ? "" : text;
        }
    }
    
    public void setText(String text) {
        if (isPassword) {
            passwordField.setText(text);
            passwordField.setEchoChar('•');
        } else {
            textField.setText(text);
        }
    }
    
    public void setError(String errorMessage) {
        if (errorMessage != null && !errorMessage.isEmpty()) {
            showError(errorMessage);
        } else {
            clearError();
        }
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setIcon(UIManager.getIcon("OptionPane.errorIcon"));
        animateBorder(errorBorder);
    }
    
    private void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        label.setForeground(defaultLabelColor);
        animateBorder(defaultBorder);
        iconLabel.setVisible(false);
    }
    
    public void setEnabled(boolean enabled) {
        if (isPassword) {
            passwordField.setEnabled(enabled);
            passwordField.setBackground(enabled ? AppStyle.CARD_BACKGROUND : new Color(245, 245, 245));
        } else {
            textField.setEnabled(enabled);
            textField.setBackground(enabled ? AppStyle.CARD_BACKGROUND : new Color(245, 245, 245));
        }
        label.setEnabled(enabled);
        if (!enabled) {
            label.setForeground(new Color(189, 195, 199));
        } else {
            label.setForeground(defaultLabelColor);
        }
    }
    
    public void requestFocus() {
        if (isPassword) {
            passwordField.requestFocus();
        } else {
            textField.requestFocus();
        }
    }
} 