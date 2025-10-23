package com.proyecto.excepciones;

/**
 * Lanzada cuando se intenta prestar una película de la cual no quedan
 * ejemplares disponibles (Requerimiento 3 de Prestamos).
 * * Hereda de NegocioException, por lo que el GlobalExceptionHandler
 * la tratará como un Aviso para el usuario.
 * * @autor Joel Delcompare
 */
public class StockInsuficienteException extends NegocioException {

    public StockInsuficienteException(String message) {
        super(message);
    }
}
