package com.proyecto.excepciones;

/**
 * Una excepción de tipo "unchecked" (RuntimeException) para errores
 * fatales de acceso a datos de los que la aplicación no puede
 * recuperarse (ej. driver de BD no encontrado, configuración errónea).
 * * A diferencia de NegocioException, esta no está pensada para ser
 * mostrada al usuario como un "aviso", sino para detener la ejecución
 * y alertar al desarrollador sobre un problema de configuración.
 * * @autor Joel Delcompare
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
