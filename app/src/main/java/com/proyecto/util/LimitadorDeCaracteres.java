package com.proyecto.util;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Un DocumentFilter que limita el número de caracteres en un componente de texto.
 * Esta es la forma robusta de limitar la entrada en un JTextField,
 * ya que maneja correctamente el tecleo, el pegado y el borrado.
 */
public class LimitadorDeCaracteres extends DocumentFilter {

    private final int limite;

    /**
     * @param limite El número máximo de caracteres permitidos.
     */
    public LimitadorDeCaracteres(int limite) {
        if (limite <= 0) {
            throw new IllegalArgumentException("El límite debe ser positivo.");
        }
        this.limite = limite;
    }

    /**
     * Se llama cuando se inserta texto (ej. tecleo).
     */
    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
            throws BadLocationException {
        
        if (string == null) {
            return;
        }

        // Longitud actual + longitud nueva <= límite
        if ((fb.getDocument().getLength() + string.length()) <= limite) {
            super.insertString(fb, offset, string, attr); // Aceptar
        } else {
            // (Opcional) sonar un "beep" si se pasa
            java.awt.Toolkit.getDefaultToolkit().beep();
        }
    }

    /**
     * Se llama cuando se reemplaza texto (ej. pegar, borrar selección).
     */
    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {
        
        if (text == null) {
            text = "";
        }

        // Longitud actual - longitud borrada + longitud nueva <= límite
        int nuevaLongitud = fb.getDocument().getLength() - length + text.length();

        if (nuevaLongitud <= limite) {
            super.replace(fb, offset, length, text, attrs); // Aceptar
        } else {
            // (Opcional) sonar un "beep"
            java.awt.Toolkit.getDefaultToolkit().beep();
        }
    }
}