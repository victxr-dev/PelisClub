package com.proyecto.excepciones;

/**
 * Lanzada cuando se intenta buscar, modificar o eliminar una entidad
 * (Cliente, Película) que no existe en la base de datos.
 * * Hereda de NegocioException, por lo que el GlobalExceptionHandler
 * la tratará como un Aviso para el usuario.
 * * @autor Joel Delcompare
 */
public class EntidadNoEncontradaException extends NegocioException {

    public EntidadNoEncontradaException(String message) {
        super(message);
    }
}
