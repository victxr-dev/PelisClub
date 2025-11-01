package com.proyecto.dao;

import com.proyecto.excepciones.DataAccessException;
import com.proyecto.excepciones.EntidadNoEncontradaException;
import com.proyecto.modelo.Pelicula;
import java.util.List;

/**
 * Contrato específico para el acceso a datos de Peliculas.
 * Hereda las operaciones CRUD de IDAO.
 * * Aquí se podrían añadir métodos específicos si fuesen necesarios,
 * por ejemplo: List<Pelicula> buscarPorTitulo(String titulo);
 * * @autor Joel Delcompare
 */
public interface IPeliculaDAO extends IDAO<Pelicula, Integer> {
    // Por ahora no necesitamos métodos adicionales a los del CRUD genérico.
    List<Pelicula> buscarPorTitulo(String titulo) throws  EntidadNoEncontradaException,DataAccessException;
    List<Pelicula> buscarSugerenciaPorTitulo(String titulo) throws DataAccessException;
}
