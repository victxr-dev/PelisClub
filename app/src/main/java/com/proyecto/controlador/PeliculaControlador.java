package com.proyecto.controlador;

import com.proyecto.clienteapi.IOmdbApiClient;
import com.proyecto.clienteapi.dto.OmdbPeliculaDTO;
import com.proyecto.dao.IPeliculaDAO;
import com.proyecto.excepciones.*;
import com.proyecto.modelo.Pelicula;

import com.proyecto.util.HelpeLength;
import com.proyecto.util.HelperInt;
import com.proyecto.vista.IPeliculaView;

import java.util.List;

/**
 * Controlador para la gestión de Películas.
 * Orquesta la comunicación entre la Vista (IPeliculaView),
 * el Modelo (IPeliculaDAO) y el Cliente API (IOmdbApiClient).
 * * @author Joel Delcompare
 */
public class PeliculaControlador implements IController {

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
        view.setControlador(this);
    }

    /**
     * Método de inicialización.
     * Carga la lista inicial de películas en la tabla de la vista.
     */
    public void iniciar() {
        // view.limpiarFormulario();
        cargarEntidades();
        // cargarPeliculas();
    }

    @Override
    public void cargarEntidades() {
        try {
            List<Pelicula> peliculas = peliculaDAO.obtenerTodos();
            view.mostrarDatosDBPersonal(peliculas);
        } catch (DataAccessException e) {
            System.out.println(e.getMessage());
            view.mostrarError("Error de base de datos al cargar clientes: " + e.getMessage());
        } catch (Exception e) {
            System.out.println(e.getMessage());
            view.mostrarError("Error inesperado al cargar clientes: " + e.getMessage());
        }
    }

    private Pelicula obtenerYValidarDatosDeLaVista(boolean esActualizacion) throws ValidacionDatosException {
        // 1. Obtener datos de la Vista usando los getters
        String codigoPeliculaRaw = view.getCodigoPelicula();
        String titulo = view.getTitulo();
        String anioRaw = view.getAnio();
        String duracionRaw = view.getDuracion();
        String clasificacion = view.getClasificacion();
        String actores = view.getActores(); // "Activo" o "Inactivo"
        String director = view.getDirector();
        String ejemplaresRaw = view.getEjemplares();

        int codigoPelicula;
        int anio;
        int duracion;
        int ejemplares;

        // 2.Validar codigo pelicula
        if (codigoPeliculaRaw == null || codigoPeliculaRaw.trim().isEmpty()) {
            throw new ValidacionDatosException("El Codigo Pelicula no puede estar vacío.");
        }
        if (!HelperInt.tryParseInt(codigoPeliculaRaw)) {
            throw new ValidacionDatosException("El numero maximo para Codigo Pelicula es de: " + Integer.MAX_VALUE);
        }
        codigoPelicula = Integer.parseInt(codigoPeliculaRaw);

        // 3.Validar titulo de pelicula

        if (titulo == null || titulo.trim().isEmpty()) {
            throw new ValidacionDatosException("El titulo no puede estar vacío.");
        }

        if (titulo.length() > HelpeLength.MOVIE_TITLE_LENGTH) {
            throw new ValidacionDatosException("El titulo excede del tamaño permitido");
        }
        // 4.Validar anio
        if (anioRaw == null || anioRaw.trim().isEmpty()) {
            throw new ValidacionDatosException("El anio no puede estar vacio");
        }
        if (anioRaw.length() != 4) {
            throw new ValidacionDatosException("El anio debe ser completo");
        }
        anio = Integer.parseInt(anioRaw);

        // 5.Validar duracion
        if (duracionRaw == null || duracionRaw.trim().isEmpty()) {
            throw new ValidacionDatosException("La duracion no puede estar vacia");
        }
        duracion = Integer.parseInt(duracionRaw);

        if (duracion <= 0) {
            throw new ValidacionDatosException("La dureacion debe ser mayor a cero");
        }

        // 6.Validar clasificacion
        if (clasificacion == null || clasificacion.trim().isEmpty()) {
            throw new ValidacionDatosException("La clasificacion no puede estar vacia");
        }
        if (clasificacion.length() > HelpeLength.MOVIE_CLASIFICATION) {
            throw new ValidacionDatosException("La clasificación excede del tamaño permitido");
        }

        if (actores == null || actores.trim().isEmpty()) {
            throw new ValidacionDatosException("Los actores no puede estar vacio");
        }
        if (actores.length() > HelpeLength.MOVIE_ACTORES_LENGTH) {
            throw new ValidacionDatosException("Los actores excede del tamaño permitido");
        }
        // 7.Validar
        if (director == null || director.trim().isEmpty()) {
            throw new ValidacionDatosException("El director no puede estar vacio");
        }
        if (director.length() > HelpeLength.MOVIE_DIRECTOR_LENGTH) {
            throw new ValidacionDatosException("El director excede del tamaño permitido");
        }
        // 8.Validar ejemplares

        if (ejemplaresRaw == null || ejemplaresRaw.trim().isEmpty()) {
            throw new ValidacionDatosException("Los ejemplares excede del tamaño permitido");
        }
        if (!HelperInt.tryParseInt(ejemplaresRaw)) {
            throw new ValidacionDatosException(
                    "La cantidad de ejemplares no debe superear el valor de: " + Integer.MAX_VALUE);
        }
        ejemplares = Integer.parseInt(ejemplaresRaw);

        if (ejemplares < 0) {
            throw new ValidacionDatosException(
                    "La cantidad de ejemplares no debe ser menor a cero");
        }

        // 7. Crear el objeto modelo
        Pelicula p = new Pelicula(codigoPelicula, titulo, anio, duracion, clasificacion, actores, director, ejemplares);
        if (esActualizacion) {
            p.setCodigoPelicula(view.obtenerCodigoPeliculaSeleccionado());
        }
        return p;
    }

    @Override
    public void agregarEntidad() {
        try {
            Pelicula nuevaEntidad = obtenerYValidarDatosDeLaVista(false);
            peliculaDAO.crear(nuevaEntidad);
            view.mostrarExito("Pelicula agregado exitosamente.");
            view.limpiarFormulario();
            cargarEntidades(); // Recargar la tabla
        } catch (ValidacionDatosException | EntidadDuplicadaException | DataAccessException e) {
            view.mostrarError(e.getMessage());
        }
    }

    @Override
    public void actualizarEntidad() {
        try {
            // 1. Obtener Codigo seleccionado
            int codigPelicula = view.obtenerCodigoPeliculaSeleccionado();
            System.out.println("CODIGO PELICULA");
            System.out.println(codigPelicula);
            if (codigPelicula == -1) {
                view.mostrarError("Por favor, seleccione una pelicula de la tabla para actualizar.");
                return;
            }

            // 2. Obtener y validar datos de la vista
            Pelicula peliculaEditado = obtenerYValidarDatosDeLaVista(true);
            System.out.println("ACTUALIZAR CONTROLADOR PELICULA");
            System.out.println(peliculaEditado.getTitulo());
            // 3. Enviar al DAO
            peliculaDAO.actualizar(peliculaEditado);

            // 5. Mostrar éxito y refrescar
            view.mostrarExito("¡Pelicula actualizado exitosamente!");
            view.limpiarFormulario();
            cargarEntidades();

        } catch (ValidacionDatosException | DataAccessException e) {
            view.mostrarError(e.getMessage());
        }
    }

    @Override
    public void eliminarEntidad() {
        try {
            // 1. Obtener ID seleccionado
            int codigoPelicula = view.obtenerCodigoPeliculaSeleccionado();
            System.out.println("CODIGO PELICULA PARA ELIMINAR " + codigoPelicula);
            if (codigoPelicula == -1) {
                view.mostrarError("Por favor, seleccione una pelicula de la tabla para eliminar.");
            }
            // 2. Enviar al DAO
            peliculaDAO.eliminar(codigoPelicula);

            // 4. Mostrar éxito y refrescar
            view.mostrarExito("¡Pelicula eliminada!");
            view.limpiarFormulario();
            cargarEntidades();
        } catch (DataAccessException e) {
            e.printStackTrace();
            view.mostrarError("Error al eliminar la pelicula: " + e.getMessage());
        }
    }

    @Override
    public void buscarEtidad(String titulo) {
        System.out.println("SI FUNCIONA");
        try {
            if (titulo == null || titulo.trim().isEmpty()) {
                throw new ValidacionDatosException("El campo de búsqueda de Campo no puede estar vacío.");
            }
            List<Pelicula> peliculas = peliculaDAO.buscarPorTitulo(titulo);
            System.out.println("PELICULAS LIST");
            for (Pelicula p : peliculas) {
                System.out.println(p.getTitulo() + " " + p.getDirector());
            }
            // Muestra solo ese cliente en la tabla
            view.mostrarDatosDBPersonal(peliculas);
        } catch (ValidacionDatosException | EntidadNoEncontradaException e) {
            view.mostrarError(e.getMessage());
        } catch (DataAccessException e) {
            view.mostrarError("Error de base de datos al buscar: " + e.getMessage());
        } catch (Exception e) {
            view.mostrarError("Error inesperado al buscar: " + e.getMessage());
        }

    }

    @Override
    public void cargarEntidadParaEdicion(String codigoPeliculaRaw) {
        try {
            if (codigoPeliculaRaw == null) {
                throw new ValidacionDatosException("Por favor, seleccione un cliente de la tabla.");
            }
            int id = Integer.parseInt(codigoPeliculaRaw);
            Pelicula pelicula = peliculaDAO.obtenerPorId(id);
            view.mostrarDatosDBPersonalFormulario(pelicula);
        } catch (ValidacionDatosException | EntidadNoEncontradaException e) {
            view.mostrarError(e.getMessage());
        } catch (DataAccessException e) {
            System.out.println(e.getMessage());
            view.mostrarError("Error de base de datos al cargar cliente: " + e.getMessage());
        } catch (Exception e) {
            System.out.println(e.getMessage());
            view.mostrarError("Error inesperado al cargar cliente: " + e.getMessage());
        }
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
     * 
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
        // Errores inesperados (RuntimeException) son capturados por
        // GlobalExceptionHandler
    }

    /**
     * Valida y guarda una película (nueva o actualizada) en la base de datos.
     */
    public void guardarPelicula(String codigo, String titulo, String anio, String duracion,
            String clasificacion, String director, String actores, int ejemplares) {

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
                if (duracionLimpia.isEmpty())
                    duracionLimpia = "0"; // Default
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
        // Errores inesperados (RuntimeException) son capturados por
        // GlobalExceptionHandler
    }

    public void limpiarFormulario() {
        this.view.limpiarFormulario();
    }
}
