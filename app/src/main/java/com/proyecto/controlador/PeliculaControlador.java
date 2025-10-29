package com.proyecto.controlador;

import com.proyecto.clienteapi.IOmdbApiClient;
import com.proyecto.clienteapi.dto.OmdbPeliculaDTO;
import com.proyecto.dao.IPeliculaDAO;
import com.proyecto.excepciones.ApiClienteException;
import com.proyecto.excepciones.EntidadDuplicadaException;
import com.proyecto.excepciones.ValidacionDatosException;
import com.proyecto.modelo.Pelicula;
import com.proyecto.vista.IPeliculaView;

import java.util.List;

/**
 * Controlador para la gestión de Películas.
 * Orquesta la comunicación entre la Vista (IPeliculaView),
 * el Modelo (IPeliculaDAO) y el Cliente API (IOmdbApiClient).
 * * @author Joel Delcompare
 */
public class PeliculaControlador {

    private final IPeliculaDAO peliculaDAO;
    private final IOmdbApiClient apiClient;
    private final IPeliculaView view;

    /**
     * Constructor para Inyección de Dependencias.
     */
    public PeliculaControlador(IPeliculaDAO peliculaDAO, IOmdbApiClient apiClient, IPeliculaView view) {
        this.peliculaDAO = peliculaDAO;
        this.apiClient = apiClient;
        this.view = view;
    }

    /**
     * Método de inicialización.
     * Carga la lista inicial de películas en la tabla de la vista.
     */
    public void iniciar() {
        view.limpiarFormulario();
        cargarPeliculas();
    }

    /**
     * Obtiene todas las películas del DAO y le pide a la vista
     * que refresque la tabla.
     */
    private void cargarPeliculas() {
        try {
            List<Pelicula> peliculas = peliculaDAO.obtenerTodos();
            view.refrescarTabla(peliculas);
        } catch (Exception e) {
            // Un error al cargar la lista de películas
            view.mostrarError("Error al cargar la lista de películas: " + e.getMessage());
        }
    }

    /**
     * Llama al cliente API para buscar una película por título.
     * Muestra el resultado en la vista.
     * @param titulo Título a buscar en OMDb.
     */
    public void buscarPeliculaApi(String titulo) {
        try {
            if (titulo == null || titulo.trim().isEmpty()) {
                throw new ValidacionDatosException("Debe ingresar un título para buscar.");
            }
            
            OmdbPeliculaDTO dto = apiClient.buscarPeliculaPorTitulo(titulo);
            
            if (!dto.esRespuestaExitosa()) {
                throw new ApiClienteException("Película no encontrada en OMDb.");
            }
            
            // Si todo sale bien, poblar el formulario de la vista
            view.mostrarDatosApiEnFormulario(dto);
            
        } catch (ValidacionDatosException | ApiClienteException e) {
            // Errores esperados (API, validación)
            view.mostrarError(e.getMessage());
        }
        // Errores inesperados (RuntimeException) son capturados por GlobalExceptionHandler
    }

    /**
     * Valida y guarda una película (nueva o actualizada) en la base de datos.
     */
    public void guardarPelicula(String codigo, String titulo, String anio, String duracion,
                                String clasificacion, String director, String actores,
                                String sinopsis, int ejemplares) {
        
        try {
            // 1. Validar datos de entrada
            if (codigo == null || codigo.trim().isEmpty()) {
                throw new ValidacionDatosException("El 'Código Película' es obligatorio.");
            }
            if (titulo == null || titulo.trim().isEmpty()) {
                throw new ValidacionDatosException("El 'Título' es obligatorio.");
            }

            // 2. Parsear números
            int codigoInt, anioInt, duracionInt;
            try {
                codigoInt = Integer.parseInt(codigo);
            } catch (NumberFormatException e) {
                throw new ValidacionDatosException("El 'Código Película' debe ser un número entero.");
            }
            try {
                anioInt = Integer.parseInt(anio);
            } catch (NumberFormatException e) {
                throw new ValidacionDatosException("El 'Año' debe ser un número entero.");
            }
            try {
                // OMDb devuelve "115 min". Limpiamos eso.
                String duracionLimpia = duracion.replaceAll("[^0-9]", "");
                if(duracionLimpia.isEmpty()) duracionLimpia = "0"; // Default
                duracionInt = Integer.parseInt(duracionLimpia);
            } catch (NumberFormatException e) {
                throw new ValidacionDatosException("La 'Duración' debe ser un número entero.");
            }

            // 3. Crear el objeto Modelo
            Pelicula pelicula = new Pelicula();
            pelicula.setCodigoPelicula(codigoInt);
            pelicula.setTitulo(titulo);
            pelicula.setAnio(anioInt);
            pelicula.setDuracion(duracionInt);
            pelicula.setClasificacion(clasificacion);
            pelicula.setDirector(director);
            pelicula.setActores(actores);
            pelicula.setSinopsis(sinopsis);
            pelicula.setEjemplares(ejemplares);

            // 4. Intentar guardar
            // NOTA: Si existe, actualiza. Si no, crea.
            Pelicula existente = null;
            try {
                existente = peliculaDAO.obtenerPorId(codigoInt);
            } catch (Exception e) {
                // Ignorar si no se encuentra
            }

            if (existente != null) {
                peliculaDAO.actualizar(pelicula);
                view.mostrarExito("Película actualizada correctamente.");
            } else {
                peliculaDAO.crear(pelicula);
                view.mostrarExito("Película creada correctamente.");
            }
            
            view.limpiarFormulario();
            cargarPeliculas(); 
            
        } catch (ValidacionDatosException | EntidadDuplicadaException e) {
            // Errores de negocio controlados
            view.mostrarError(e.getMessage());
        }
        // Errores inesperados (RuntimeException) son capturados por GlobalExceptionHandler
    }

    public void limpiarFormulario(){
        this.view.limpiarFormulario();
    }
}

