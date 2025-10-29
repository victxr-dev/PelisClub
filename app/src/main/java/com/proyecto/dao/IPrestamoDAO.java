package com.proyecto.dao;

import com.proyecto.modelo.Prestamo;

/**
 * Contrato específico para el acceso a datos de Prestamos.
 * Hereda las operaciones CRUD de IDAO.
 * * Aquí se podrían añadir métodos específicos si fuesen necesarios,
 * por ejemplo: List<Prestamo> buscarPrestamosActivos();
 * * @autor Joel Delcompare
 */
public interface IPrestamoDAO extends IDAO<Prestamo, Integer> {
    // Por ahora no necesitamos métodos adicionales a los del CRUD genérico.
    void devolucionEjemplar(int codigoPrestamo);
}
