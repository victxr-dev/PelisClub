package com.proyecto.dao;

import com.proyecto.excepciones.DataAccessException;
import com.proyecto.excepciones.EntidadDuplicadaException;
import com.proyecto.excepciones.EntidadNoEncontradaException;

import java.util.List;

/**
 * Interfaz genérica para operaciones CRUD (Create, Read, Update, Delete).
 * Define el contrato base que todos los DAOs concretos deben implementar.
 *
 * @param <T> El tipo de la entidad (ej. Cliente, Pelicula)
 * @param <K> El tipo de la clave primaria (ej. Integer)
 * * @autor Joel Delcompare
 */
public interface IDAO<T, K> {

    /**
     * Inserta una nueva entidad en la base de datos.
     * @param entidad El objeto a insertar.
     * @throws EntidadDuplicadaException Si la entidad ya existe (basado en PK o UNIQUE key).
     */
    void crear(T entidad) throws EntidadDuplicadaException;

    /**
     * Busca y devuelve una entidad por su clave primaria.
     * @param id La clave primaria de la entidad.
     * @return La entidad encontrada.
     * @throws EntidadNoEncontradaException Si no se encuentra ninguna entidad con ese id.
     */
    T obtenerPorId(K id) throws EntidadNoEncontradaException;

    /**
     * Actualiza una entidad existente en la base de datos.
     * @param entidad El objeto con los datos actualizados.
     * @throws EntidadNoEncontradaException Si la entidad a actualizar no existe.
     */
    void actualizar(T entidad) throws EntidadNoEncontradaException;

    /**
     * Elimina una entidad de la base de datos por su clave primaria.
     * @param id La clave primaria de la entidad a eliminar.
     * @throws EntidadNoEncontradaException Si la entidad a eliminar no existe.
     */
    void eliminar(K id) throws EntidadNoEncontradaException;

    /**
     * Devuelve una lista con todas las entidades de la tabla.
     * @return Una lista de entidades (puede estar vacía).
     */
    List<T> obtenerTodos() throws DataAccessException;
}
