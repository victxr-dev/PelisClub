package com.proyecto.vista;

/**
 * Interfaz para paneles que necesitan "saber" cuándo son seleccionados
 * en el JTabbedPane.
 * * @author Joel Delcompare
 */
public interface ITabPanel {
    
    /**
     * El FramePrincipal llamará a este método cada vez que
     * la pestaña que contiene este panel sea seleccionada.
     */
    void onTabSelected();
}
