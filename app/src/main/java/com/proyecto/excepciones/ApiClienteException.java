package com.proyecto.excepciones;

/**
 * Lanzada cuando ocurre un error al comunicarse con una API externa,
 * como OMDb (ej. error de red, 500, 401, timeout, etc.).
 * * Hereda de NegocioException, por lo que el GlobalExceptionHandler
 * la tratará como un Aviso para el usuario, mostrando este mensaje.
 * * @autor Joel Delcompare
 */
public class ApiClienteException extends NegocioException {

    public ApiClienteException(String message) {
        super(message);
    }

    /**
     * Constructor para envolver la excepción original (ej. IOException)
     * que causó el problema.
     * @param message Mensaje para el usuario.
     * @param cause Excepción original.
     */
    public ApiClienteException(String message, Throwable cause) {
        super(message, cause);
    }
}
