package com.proyecto.vista;

import com.proyecto.controlador.PrestamoControlador;
import com.proyecto.modelo.Cliente;
import com.proyecto.modelo.Pelicula;
import com.proyecto.modelo.Prestamo;
import com.proyecto.modelo.PrestamoClientePelicula;

import javax.swing.*;
import java.time.LocalDateTime;
import java.util.List;

public interface IPrestamoView{

        /**
         * Muestra un mensaje de error al usuario.
         *
         * @param mensaje El texto del error.
         */
        void mostrarError(String mensaje);

        /**
         * Muestra un mensaje de éxito/información al usuario.
         *
         * @param mensaje El texto del mensaje.
         */
        void mostrarExito(String mensaje);

        /**
         * Limpia todos los campos del formulario de ingreso/edición.
         */
        void limpiarFormulario();

        /**
         * Actualiza la Table con una nueva lista de Prestamos.
         *
         * @param Prestamos La lista de Prestamos a mostrar.
         */
        void mostrarPrestamos(List<PrestamoClientePelicula> pcp);

        void mostrarDatosDBPersonalFormulario(Prestamo pelicula);

        void refrescarTabla(List<Prestamo> prestamos);


        void setControlador(PrestamoControlador prestamoControlador);

        JComboBox<Cliente> getComboboxCliente();

        JComboBox<Pelicula> getComboboxPelicula();
        /**
         * Obtiene el ID del Prestamo seleccionado en la tabla.
         *
         * @return El ID del Prestamo, o null si no hay selección.
         */
        int obtenerIdPrestamoSeleccionado();

        /**
         * Obtiene el ID del préstamo.
         *
         * @return El ID del préstamo.
         */
        String getIdPrestamo();

        /**
         * Obtiene el ID del cliente asociado al préstamo.
         *
         * @return El ID del cliente.
         */
        String getIdCliente();

        /**
         * Obtiene el código de la película asociada al préstamo.
         *
         * @return El código de la película.
         */
        String getCodigoPelicula();

        /**
         * Obtiene la fecha en que se realizó el préstamo.
         *
         * @return La fecha del préstamo.
         */
        String getFechaPrestamo();

        /**
         * Obtiene la fecha en que debe realizarse la devolución.
         *
         * @return La fecha de devolución.
         */
        String getFechaDevolucion();

        /**
         * Obtiene el estado actual del préstamo.
         *
         * @return El estado del préstamo (por ejemplo, "A" para activo).
         */
        String getEstadoPrestamo();

        void deshabiligarDevolucion();

        void habiligarDevolucion(String prestamoInfo);
    }
