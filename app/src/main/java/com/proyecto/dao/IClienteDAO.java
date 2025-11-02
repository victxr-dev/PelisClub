package com.proyecto.dao;

import com.proyecto.excepciones.DataAccessException;
import com.proyecto.excepciones.EntidadNoEncontradaException;
import com.proyecto.excepciones.IntegridadDatosException;
import com.proyecto.modelo.Cliente;

import javax.xml.crypto.Data;
import java.util.List;

/**
 * Contrato específico para el acceso a datos de Clientes.
 * Hereda las operaciones CRUD de IDAO.
 * * Aquí se podrían añadir métodos específicos si fuesen necesarios,
 * por ejemplo: List<Cliente> buscarPorNombre(String nombre);
 * * @autor Joel Delcompare
 */
public interface IClienteDAO extends IDAO<Cliente, Integer> {
    // Por ahora no necesitamos métodos adicionales a los del CRUD genérico.
    List<Cliente> obtenerClientesActivos() throws DataAccessException;

    List<Cliente> buscarSugerenciaPorNombre(String nombre) throws DataAccessException;
}
