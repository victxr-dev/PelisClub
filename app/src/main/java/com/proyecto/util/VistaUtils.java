package com.proyecto.util;

import javax.swing.JTextField;
import javax.swing.text.PlainDocument;

/**
 * Clase de utilidad (herramientas) para operaciones comunes
 * relacionadas con las Vistas de Swing.
 *
 * Esta clase no se puede instanciar (constructor privado).
 * @author Joel Delcompare
 */
public final class VistaUtils {

    /**
     * Constructor privado para prevenir que esta clase de utilidad
     * sea instanciada.
     */
    private VistaUtils() {
        // Clase no instanciable
    }

    /**
     * Método de utilidad estático para asignar un filtro de límite de caracteres
     * a un componente JTextField específico.
     *
     * Utiliza la clase {@link LimitadorDeCaracteres}
     * para restringir la entrada del usuario (tecleo y pegado) al límite
     * especificado.
     *
     * @param campo El componente JTextField al que se le aplicará el filtro.
     * @param limite El número máximo de caracteres permitidos.
     */
    public static void limitarCaracteres(JTextField campo, Integer limite) {
        // Obtenemos el documento del JTextComponent y le asignamos el filtro
        ((PlainDocument) campo.getDocument()).setDocumentFilter(new LimitadorDeCaracteres(limite));
    }
    
}
