package com.proyecto.vista;

import com.proyecto.controlador.PeliculaControlador;
import com.proyecto.modelo.Pelicula;

import java.util.List;

import com.proyecto.clienteapi.dto.OmdbPeliculaDTO;

/**
 * Interfaz para la Vista de Gestión de Películas.
 * Define el "contrato" de lo que el Controlador puede
 * pedirle a la Vista que haga (mostrar datos, errores, etc.),
 * sin que el Controlador sepa nada de Swing.
 */
public interface IPeliculaView {

    /**
     * Inyecta el controlador en la vista.
     */
    void setControlador(PeliculaControlador controlador);

    /**
     * Muestra un mensaje de error genérico al usuario.
     * @param mensaje El texto del error a mostrar.
     */
    void mostrarError(String mensaje);

    /**
     * Muestra un mensaje de éxito/información al usuario.
     * @param mensaje El texto del mensaje a mostrar.
     */
    void mostrarExito(String mensaje);

    /**
     * Limpia todos los campos del formulario.
     */
    void limpiarFormulario();

    /**
     * Toma los datos de un DTO de OMDb y los
     * coloca en los campos del formulario.
     * @param dto El DTO con los datos de la película.
     */
    void mostrarDatosApiEnFormulario(OmdbPeliculaDTO dto);

     /**
     * Actualiza la tabla de inventario de películas.
     * @param peliculas La lista de películas a mostrar.
     */
    void refrescarTabla(List<Pelicula> peliculas);

    void mostrarDatosDBPersonal(List<Pelicula> pelicula);

    void mostrarDatosDBPersonalFormulario(Pelicula pelicula);

    int obtenerCodigoPeliculaSeleccionado();

    String getCodigoPelicula();
    String getTitulo();
    String getAnio();
    String getDuracion();
    String getClasificacion();
    String getActores();
    String getDirector();
    String getEjemplares();



}
