package com.proyecto.excepciones;

/**
 * Lanzada cuando los datos ingresados por el usuario no pasan una regla 
 * de validación (ej. campos vacíos, formatos incorrectos como emails,
 * o tipos de datos erróneos).
 * * Requerimiento #1 del proyecto.
 * * Hereda de NegocioException, por lo que el GlobalExceptionHandler
 * la tratará como un Aviso para el usuario.
 * * @autor Joel Delcompare
 */
public class ValidacionDatosException extends NegocioException {

    public ValidacionDatosException(String message) {
        super(message);
    }
}
