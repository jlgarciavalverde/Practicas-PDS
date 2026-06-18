package um.pds.controller;

import um.pds.view.LoginView;
import um.pds.view.RegisterView;
import um.pds.dao.UsuarioDAO;
import um.pds.dao.UsuarioDAOFactory;
import um.pds.model.Usuario;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Optional;

public class LoginController {
    private LoginView loginView;
    private RegisterView registerView;
    private UsuarioDAO usuarioDAO;
    private Usuario usuarioActual;
    
    public LoginController() {
        this.usuarioDAO = UsuarioDAOFactory.crearDAO();
        this.loginView = new LoginView();
        this.registerView = new RegisterView();
        
        // Configurar listeners
        loginView.setLoginActionListener(e -> {
            String username = loginView.getUsername();
            String password = loginView.getPassword();
            
            try {
                Optional<Usuario> usuarioOpt = usuarioDAO.buscarPorNombreUsuario(username);
                if (usuarioOpt.isPresent() && usuarioOpt.get().getPassword().equals(password)) {
                    loginView.dispose();
                    new MainController(usuarioOpt.get()).mostrarVista();
                } else {
                    JOptionPane.showMessageDialog(loginView,
                        "Usuario o contraseña incorrectos",
                        "Error de autenticación",
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(loginView,
                    "Error al iniciar sesión: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        loginView.setRegisterActionListener(e -> {
            loginView.setVisible(false);
            registerView.clearFields();
            registerView.setVisible(true);
        });
        
        // Conectar el botón de 'Registrarse' de la ventana de registro
        registerView.setRegisterActionListener(new RegisterSubmitActionListener());
        // Conectar el enlace de login en la ventana de registro
        registerView.setLoginActionListener(e -> {
            registerView.setVisible(false);
            loginView.clearFields();
            loginView.setVisible(true);
        });
        
        // Mostrar ventana de login
        loginView.setVisible(true);
    }
    
    private class RegisterSubmitActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String nombreReal = registerView.getNombreReal();
            String nombreUsuario = registerView.getNombreUsuario();
            String email = registerView.getEmail();
            String password = registerView.getPassword();
            String confirmPassword = registerView.getConfirmPassword();
            
            // Validaciones
            if (nombreReal.isEmpty() || nombreUsuario.isEmpty() || 
                email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                registerView.setError("Por favor, completa todos los campos");
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                registerView.setError("Las contraseñas no coinciden");
                return;
            }
            
            if (password.length() < 8) {
                registerView.setError("La contraseña debe tener al menos 8 caracteres");
                return;
            }
            
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                registerView.setError("El correo electrónico no es válido");
                return;
            }
            
            // Verificar si el usuario ya existe
            if (usuarioDAO.buscarPorNombreUsuario(nombreUsuario).isPresent()) {
                registerView.setError("El nombre de usuario ya está en uso");
                return;
            }
            
            if (usuarioDAO.buscarPorEmail(email).isPresent()) {
                registerView.setError("El correo electrónico ya está registrado");
                return;
            }
            
            try {
                // Crear y guardar usuario
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombreReal(nombreReal);
                nuevoUsuario.setNombreUsuario(nombreUsuario);
                nuevoUsuario.setEmail(email);
                nuevoUsuario.setPassword(password);
                nuevoUsuario.setFechaNacimiento(registerView.getFechaNacimiento());
                nuevoUsuario.setPremium(registerView.isPremium());
                
                usuarioDAO.guardar(nuevoUsuario);
                
                // Mostrar mensaje de éxito y volver al login
                JOptionPane.showMessageDialog(registerView, 
                    "¡Registro exitoso! Ahora puedes iniciar sesión.", 
                    "Registro completado", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                registerView.setVisible(false);
                loginView.clearFields();
                loginView.setVisible(true);
                
            } catch (Exception ex) {
                registerView.setError("Error al registrar usuario: " + ex.getMessage());
            }
        }
    }
    
    public Usuario getUsuarioActual() {
        return usuarioActual;
    }
} 