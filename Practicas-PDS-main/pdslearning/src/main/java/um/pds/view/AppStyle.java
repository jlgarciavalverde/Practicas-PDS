package um.pds.view;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class AppStyle {
    // Colores principales
    public static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    public static final Color SECONDARY_COLOR = new Color(44, 62, 80);
    public static final Color ACCENT_COLOR = new Color(52, 152, 219);
    public static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    public static final Color ERROR_COLOR = new Color(231, 76, 60);
    public static final Color WARNING_COLOR = new Color(241, 196, 15);
    public static final Color INFO_COLOR = new Color(52, 152, 219);
    
    // Colores de fondo
    public static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    public static final Color CARD_BACKGROUND = new Color(255, 255, 255);
    public static final Color SIDEBAR_BACKGROUND = new Color(44, 62, 80);
    
    // Colores de texto
    public static final Color TEXT_PRIMARY = new Color(44, 62, 80);
    public static final Color TEXT_SECONDARY = new Color(127, 140, 141);
    public static final Color TEXT_LIGHT = new Color(255, 255, 255);
    
    // Fuentes
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 32);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    
    // Bordes
    public static final Border DEFAULT_BORDER = BorderFactory.createEmptyBorder(10, 10, 10, 10);
    public static final Border CARD_BORDER = BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(189, 195, 199, 50), 1),
        BorderFactory.createEmptyBorder(15, 15, 15, 15)
    );
    
    // Métodos de utilidad para estilizar componentes
    public static void styleButton(JButton button) {
        button.setFont(BUTTON_FONT);
        button.setForeground(TEXT_LIGHT);
        button.setBackground(PRIMARY_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Efecto hover y click
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR.darker());
            }
        });
    }
    
    public static void styleCard(JPanel panel) {
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(CARD_BORDER);
        panel.setOpaque(true);
    }
    
    public static void styleTitleLabel(JLabel label) {
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT_PRIMARY);
    }
    
    public static JLabel createStatValueLabel(String text) {
        JLabel label = new JLabel(text);
        styleTitleLabel(label); // Reutilizamos el estilo del título
        label.setForeground(PRIMARY_COLOR);
        return label;
    }
    
    public static void styleSubtitleLabel(JLabel label) {
        label.setFont(SUBTITLE_FONT);
        label.setForeground(TEXT_SECONDARY);
    }
    
    public static void styleHeadingLabel(JLabel label) {
        label.setFont(HEADING_FONT);
        label.setForeground(TEXT_PRIMARY);
    }
    
    public static void styleBodyLabel(JLabel label) {
        label.setFont(BODY_FONT);
        label.setForeground(TEXT_PRIMARY);
    }
    
    public static void styleLinkLabel(JLabel label) {
        label.setFont(BODY_FONT);
        label.setForeground(PRIMARY_COLOR);
        label.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
    
    public static void styleSidebarButton(JButton button) {
        button.setFont(BODY_FONT);
        button.setForeground(TEXT_LIGHT);
        button.setBackground(SIDEBAR_BACKGROUND);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Efecto hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(SIDEBAR_BACKGROUND);
            }
        });
    }
    
    public static void styleInputField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(CARD_BACKGROUND);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(TEXT_SECONDARY, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }
    
    public static void styleInputField(JTextArea area) {
        area.setFont(BODY_FONT);
        area.setForeground(TEXT_PRIMARY);
        area.setBackground(CARD_BACKGROUND);
        area.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(TEXT_SECONDARY, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }
    
    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD_BACKGROUND);
        scrollPane.setBackground(CARD_BACKGROUND);
        
        // Personalizar la barra de desplazamiento
        JScrollBar scrollBar = scrollPane.getVerticalScrollBar();
        scrollBar.setBackground(CARD_BACKGROUND);
        scrollBar.setForeground(PRIMARY_COLOR);
        scrollBar.setPreferredSize(new Dimension(10, 0));
    }
    
    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(BODY_FONT.deriveFont(Font.BOLD));
        table.getTableHeader().setBackground(SIDEBAR_BACKGROUND);
        table.getTableHeader().setForeground(TEXT_LIGHT);
        table.setSelectionBackground(PRIMARY_COLOR);
        table.setSelectionForeground(TEXT_LIGHT);
    }
    
    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(BODY_FONT);
        comboBox.setBackground(CARD_BACKGROUND);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(TEXT_SECONDARY, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }
    
    public static void styleCheckBox(JCheckBox checkBox) {
        checkBox.setFont(BODY_FONT);
        checkBox.setForeground(TEXT_PRIMARY);
        checkBox.setBackground(CARD_BACKGROUND);
    }
    
    public static void styleRadioButton(JRadioButton radioButton) {
        radioButton.setFont(BODY_FONT);
        radioButton.setForeground(TEXT_PRIMARY);
        radioButton.setBackground(CARD_BACKGROUND);
    }
    
    // Método para crear un botón con estilo moderno
    public static JButton createModernButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(PRIMARY_COLOR.darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(PRIMARY_COLOR.brighter());
                } else {
                    g2d.setColor(PRIMARY_COLOR);
                }
                
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                super.paintComponent(g);
            }
        };
        styleButton(button);
        return button;
    }
    
    // Método para crear un panel con estilo de tarjeta
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        styleCard(panel);
        return panel;
    }
    
    // Método para crear un panel con fondo degradado
    public static JPanel createGradientPanel(Color color1, Color color2) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
    }
} 