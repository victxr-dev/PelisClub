package com.proyecto.excepciones;

/**
 * Excepción que se lanza cuando se intenta violar una regla de integridad
 * de datos (ej. eliminar un padre con hijos).
 * Hereda de NegocioException, por lo que puede ser manejada por el controlador.
 * @author Joel Delcompare
 */
public class IntegridadDatosException extends NegocioException {

    public IntegridadDatosException(String message) {
        super(message);
    }

    public IntegridadDatosException(String message, Throwable cause) {
        super(message, cause);
    }
}
