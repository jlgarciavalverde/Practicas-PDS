package um.pds;

import um.pds.controller.LoginController;
import um.pds.util.DefaultCoursesInitializer;
import um.pds.util.EntityManagerUtil;
import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        // Configurar look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Configurar tema de colores global
        UIManager.put("Panel.background", new Color(240, 240, 240));
        UIManager.put("Button.background", new Color(52, 152, 219));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("TextField.font", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("PasswordField.font", new Font("Segoe UI", Font.PLAIN, 14));
        
        // Inicializar cursos por defecto
        try {
            DefaultCoursesInitializer.initializeDefaultCourses(EntityManagerUtil.getEntityManagerFactory());
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Error al inicializar los cursos por defecto: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
        
        // Iniciar aplicación en el EDT
        SwingUtilities.invokeLater(() -> {
            new LoginController();
        });
        
        // Registrar shutdown hook para cerrar EntityManagerFactory
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            EntityManagerUtil.cerrarEntityManagerFactory();
        }));
    }
}