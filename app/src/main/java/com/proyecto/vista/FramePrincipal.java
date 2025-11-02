package com.proyecto.vista;

import java.awt.BorderLayout;
import java.awt.Component;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * Vista Principal (JFrame) de la aplicación.
 * * Esta clase actúa como el contenedor principal y gestiona la navegación
 * por pestañas (JTabbedPane). Es una vista "tonta" que simplemente
 * recibe los paneles (JPanels) que debe mostrar.
 */
public class FramePrincipal extends JFrame {

    private JTabbedPane tabbedPane;

    /**
     * Constructor que inicializa la ventana principal.
     */
    public FramePrincipal() {
        setTitle("Gestor de Videoclub (CineGest)");
        setSize(1200, 800); // Tamaño inicial
        setMinimumSize(new java.awt.Dimension(700, 500)); // Tamaño mínimo
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrar en pantalla

        // Usamos BorderLayout para organizar
        setLayout(new BorderLayout());

        // Crear el contenedor de pestañas
        tabbedPane = new JTabbedPane();

        // Añadir el contenedor de pestañas al centro del JFrame
        add(tabbedPane, BorderLayout.CENTER);

        tabbedPane.setFont(new java.awt.Font("Segoe UI", 1, 14));

        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                // Obtenemos el componente (panel) que acaba de ser seleccionado
                Component selectedComponent = tabbedPane.getSelectedComponent();

                // Verificamos si este panel sabe cómo manejar el evento "onTabSelected"
                if (selectedComponent instanceof ITabPanel) {
                    // Si sabe, le decimos que fue seleccionado
                    ((ITabPanel) selectedComponent).onTabSelected();
                }
            }
        });
    }

    /**
     * Método de "inyección" para agregar un panel como una nueva pestaña.
     * Este método es llamado desde MainApp.
     * * @param titulo El título de la pestaña.
     * 
     * @param panel El JPanel que se mostrará en esa pestaña.
     */
    public void agregarPanel(String titulo, JPanel panel) {
        // Asegurarnos de que la adición se hace en el hilo de Swing
        if (SwingUtilities.isEventDispatchThread()) {
            tabbedPane.addTab(titulo, panel);
        } else {
            SwingUtilities.invokeLater(() -> {
                tabbedPane.addTab(titulo, panel);
            });
        }
    }
}
