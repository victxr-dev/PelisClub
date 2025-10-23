package com.proyecto.excepciones;

/**
 * Lanzada cuando se intenta insertar un cliente o película que ya existe
 * (Requerimientos 2 y 3 del proyecto).
 * * Hereda de NegocioException, por lo que el GlobalExceptionHandler
 * la tratará como un Aviso para el usuario.
 * * @autor Joel Delcompare
 */
public class EntidadDuplicadaException extends NegocioException {

    public EntidadDuplicadaException(String message) {
        super(message);
    }
}
