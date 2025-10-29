package com.proyecto.dao;

import com.proyecto.excepciones.DataAccessException;
import com.proyecto.excepciones.EntidadNoEncontradaException;
import com.proyecto.modelo.Cliente;

/**
 * Contrato específico para el acceso a datos de Clientes.
 * Hereda las operaciones CRUD de IDAO.
 * * Aquí se podrían añadir métodos específicos si fuesen necesarios,
 * por ejemplo: List<Cliente> buscarPorNombre(String nombre);
 * * @autor Joel Delcompare 
 */
public interface IClienteDAO extends IDAO<Cliente, Integer> {
    // Por ahora no necesitamos métodos adicionales a los del CRUD genérico.
}
