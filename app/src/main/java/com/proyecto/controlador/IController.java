package com.proyecto.controlador;

import java.util.List;

public interface IController {
    void iniciar();

    void cargarEntidades();

    void agregarEntidad();


    void actualizarEntidad();

    void eliminarEntidad();

    void buscarEtidad(String id);

    void cargarEntidadParaEdicion(String id);

}
