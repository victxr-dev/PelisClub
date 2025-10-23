package com.proyecto.util;

import com.proyecto.excepciones.NegocioException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase GlobalExceptionHandler.
 * * Implementa Thread.UncaughtExceptionHandler para actuar como un "catch-all" 
 * para cualquier excepción no capturada en la aplicación (especialmente en el 
 * Event Dispatch Thread de Swing).
 * * Su propósito es:
 * 1. Prevenir que la aplicación se cierre abruptamente.
 * 2. Registrar el error completo (stack trace) para el desarrollador.
 * 3. Mostrar un mensaje amigable y limpio al usuario.
 * * @autor Joel Delcompare
 */
public class GlobalExceptionHandler implements Thread.UncaughtExceptionHandler {

    // Usamos el logger de Java. En un proyecto real, esto se configuraría
    // para escribir a un archivo (ej. cinegest-error.log)
    private static final Logger logger = Logger.getLogger(GlobalExceptionHandler.class.getName());

    @Override
    public void uncaughtException(Thread t, Throwable e) {
        // 1. REGISTRAR EL ERROR COMPLETO (para el desarrollador)
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        String stackTrace = sw.toString();
        
        logger.log(Level.SEVERE, "Excepción no capturada en el hilo " + t.getName() + ":\n" + stackTrace);

        // 2. PREPARAR Y MOSTRAR MENSAJE AL USUARIO
        String tituloError;
        String mensajeUsuario;
        int tipoIcono = JOptionPane.ERROR_MESSAGE;

        if (e instanceof NegocioException) {
            // Es una "excepción esperada" (regla de negocio) destinada al usuario.
            tituloError = "Aviso";
            mensajeUsuario = e.getMessage();
            tipoIcono = JOptionPane.WARNING_MESSAGE; // Es un aviso, no un error crítico

        } else if (e instanceof NumberFormatException) {
            // Requerimiento 1: Validar tipos de datos.
            tituloError = "Error de Formato";
            mensajeUsuario = "Error de tipo de dato: Por favor, ingrese un número válido.";
        
        } else if (e.getCause() instanceof java.sql.SQLException) {
            // Si es un error de SQL genérico (ej. conexión perdida)
            tituloError = "Error de Base de Datos";
            mensajeUsuario = "No se pudo completar la operación.\nRevise la conexión a la base de datos.";
        
        } else {
            // Es un error inesperado (NullPointerException, etc.), no mostramos detalles técnicos.
            tituloError = "Error Inesperado";
            mensajeUsuario = "Ha ocurrido un error inesperado en el sistema.\n" +
                             "Por favor, contacte al administrador.";
        }

        // 3. MOSTRAR EL DIÁLOGO DE ERROR
        // Aseguramos que el diálogo se muestre en el hilo de Swing (EDT)
        final String tituloFinal = tituloError;
        final String mensajeFinal = mensajeUsuario;
        final int iconoFinal = tipoIcono;
        
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(null, // 'null' como padre lo centra
                    mensajeFinal, 
                    tituloFinal, 
                    iconoFinal);
        });
    }

    /**
     * Método estático para "instalar" este manejador en la aplicación.
     * Debe ser llamado UNA SOLA VEZ al inicio de la aplicación (ej. en el main).
     */
    public static void install() {
        Thread.setDefaultUncaughtExceptionHandler(new GlobalExceptionHandler());
        logger.info("GlobalExceptionHandler instalado correctamente.");
    }
}


