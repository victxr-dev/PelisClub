package com.proyecto.clienteapi;

import com.proyecto.clienteapi.dto.OmdbPeliculaDTO;
import com.proyecto.excepciones.ApiClienteException;
import com.proyecto.excepciones.ValidacionDatosException;

/**
 * Interfaz que define el contrato para un cliente de la API OMDb.
 * Abstrae la lógica de conexión y parseo de la API externa.
 * * @autor Joel Delcompare
 */
public interface IOmdbApiClient {

    /**
     * Busca una película en OMDb por su título.
     *
     * @param titulo El título de la película a buscar.
     * @return Un OmdbPeliculaDTO con la información encontrada.
     * @throws ValidacionDatosException Si la película no se encuentra (Respuesta API "False").
     * @throws ApiClienteException Si ocurre un error de red, de parseo,
     * o un error del servidor de OMDb (ej. 500, 401).
     */
    OmdbPeliculaDTO buscarPeliculaPorTitulo(String titulo) throws ValidacionDatosException, ApiClienteException;

}
