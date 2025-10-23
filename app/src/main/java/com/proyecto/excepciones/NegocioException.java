package com.proyecto.excepciones;

/**
 * Excepción base para todas las reglas de negocio del sistema.
 * * Al heredar de RuntimeException, no estamos forzados a usar 
 * "try-catch" en todos lados (checked exceptions), lo cual limpia el código.
 * * El GlobalExceptionHandler se encargará de capturarlas si nadie más lo hace,
 * y mostrará el 'message' de esta excepción directamente al usuario como un Aviso.
 * * @autor Joel Delcompare
 */
public class NegocioException extends RuntimeException {

    public NegocioException(String message) {
        super(message);
    }

    public NegocioException(String message, Throwable cause) {
        super(message, cause);
    }
}
