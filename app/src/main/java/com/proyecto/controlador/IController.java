package com.proyecto.controlador;

public interface IController {
    void iniciar();

    void cargarEntidades();

    void agregarEntidad();


    void actualizarEntidad();

    void eliminarEntidad();

    void buscarEtidad(String id);

    void cargarEntidadParaEdicion(String id);
}
