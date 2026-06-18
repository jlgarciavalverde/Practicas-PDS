package um.pds.view;

import um.pds.estrategia.*;
import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class SeleccionEstrategiaView extends JDialog {
    private final JComboBox<EstrategiaAprendizaje> estrategiaCombo;
    private final JTextArea descripcionArea;
    private Consumer<EstrategiaAprendizaje> onEstrategiaSeleccionada;
    private Consumer<EstrategiaAprendizaje> callback;

    public SeleccionEstrategiaView(Frame parent) {
        super(parent, "Seleccionar Estrategia de Aprendizaje", true);
        
        // Crear estrategias disponibles
        EstrategiaAprendizaje[] estrategias = new EstrategiaAprendizaje[] {
            new EstrategiaSecuencial(),
            new EstrategiaAleatoria(),
            new EstrategiaRepeticionEspaciada()
        };
        
        // Configurar componentes
        estrategiaCombo = new JComboBox<>(estrategias);
        descripcionArea = new JTextArea(3, 40);
        descripcionArea.setEditable(false);
        descripcionArea.setLineWrap(true);
        descripcionArea.setWrapStyleWord(true);
        descripcionArea.setBackground(new Color(240, 240, 240));
        
        // Actualizar descripción cuando cambie la selección
        estrategiaCombo.addActionListener(e -> {
            EstrategiaAprendizaje estrategia = (EstrategiaAprendizaje) estrategiaCombo.getSelectedItem();
            descripcionArea.setText(estrategia.getDescripcion());
        });
        
        // Seleccionar primera estrategia por defecto
        estrategiaCombo.setSelectedIndex(0);
        
        // Crear panel principal
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Título
        JLabel titleLabel = new JLabel("Selecciona una estrategia de aprendizaje");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));
        
        // ComboBox de estrategias
        estrategiaCombo.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(estrategiaCombo);
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Área de descripción
        JScrollPane scrollPane = new JScrollPane(descripcionArea);
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(scrollPane);
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Botón de confirmar
        JButton confirmButton = new JButton("Comenzar Curso");
        confirmButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        confirmButton.addActionListener(e -> {
            if (callback != null) {
                callback.accept((EstrategiaAprendizaje) estrategiaCombo.getSelectedItem());
            } else if (onEstrategiaSeleccionada != null) {
                onEstrategiaSeleccionada.accept((EstrategiaAprendizaje) estrategiaCombo.getSelectedItem());
            }
            dispose();
        });
        mainPanel.add(confirmButton);
        
        // Configurar diálogo
        add(mainPanel);
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    public void setOnEstrategiaSeleccionada(Consumer<EstrategiaAprendizaje> listener) {
        this.onEstrategiaSeleccionada = listener;
    }

    public void setCallback(Consumer<EstrategiaAprendizaje> callback) {
        this.callback = callback;
    }

    private void onConfirmarClick() {
        if (callback != null) {
            callback.accept((EstrategiaAprendizaje) estrategiaCombo.getSelectedItem());
        }
        dispose();
    }
} 