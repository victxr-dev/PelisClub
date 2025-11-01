package com.proyecto.controlador;

import com.proyecto.dao.IPrestamoDAO;

import com.proyecto.dao.impl.ClienteDaoImpl;
import com.proyecto.dao.impl.PeliculaDaoImpl;
import com.proyecto.excepciones.*;
import com.proyecto.modelo.Cliente;
import com.proyecto.modelo.Pelicula;
import com.proyecto.modelo.Prestamo;

import com.proyecto.vista.IPrestamoView;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.lang.ref.Cleaner;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PrestamoControlador implements IController{

    private final  IPrestamoDAO prestamoDAO;
    private final IPrestamoView view;
    private final ClienteDaoImpl clienteDao;
    private final PeliculaDaoImpl peliculaDao;

    /**
     * Constructor para Inyección de Dependencias.
     */

    public PrestamoControlador(IPrestamoDAO prestamoDAO, IPrestamoView view) {
        this.prestamoDAO = prestamoDAO;
        this.view = view;
        clienteDao = new ClienteDaoImpl();
        peliculaDao = new PeliculaDaoImpl();
        configurarEventosComboboxCliente();
        configurarEventosComboboxPelicula();
        view.setControlador(this);
    }

    private void configurarEventosComboboxCliente(){
        JComboBox<Cliente> combo = view.getComboboxCliente();
        JTextComponent editor = (JTextComponent) combo.getEditor().getEditorComponent();
        editor.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String texto = editor.getText();
                actualizarSugerenciasClientes(combo,texto);
            }
        });
    }
    private void actualizarSugerenciasClientes(JComboBox<Cliente> combo,String texto){
        DefaultComboBoxModel<Cliente> model = new DefaultComboBoxModel<>();
        if(texto.length() >= 1){
            List<Cliente> clientesSugerencia = clienteDao.buscarSugerenciaPorNombre(texto);
            for (Cliente c: clientesSugerencia){
                model.addElement(c);
            }
        }
        combo.setModel(model);
        combo.getEditor().setItem(texto);
        combo.setMaximumRowCount(10);
        SwingUtilities.invokeLater(combo::showPopup);
    }

    private void configurarEventosComboboxPelicula(){
        JComboBox<Pelicula> combo = view.getComboboxPelicula();
        JTextComponent editor = (JTextComponent) combo.getEditor().getEditorComponent();
        editor.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String texto = editor.getText();
                actualizarSugerenciasPeliculas(combo,texto);
            }
        });
    }
    private void actualizarSugerenciasPeliculas(JComboBox<Pelicula> combo,String texto){
        DefaultComboBoxModel<Pelicula> model = new DefaultComboBoxModel<>();
        if(texto.length() >= 1){
            List<Pelicula> peliculasSugerencia = peliculaDao.buscarSugerenciaPorTitulo(texto);
            for (Pelicula c: peliculasSugerencia){
                model.addElement(c);
            }
        }
        combo.setModel(model);
        combo.getEditor().setItem(texto);
        combo.setMaximumRowCount(10);
        SwingUtilities.invokeLater(combo::showPopup);

    }
    /**
     * Método de inicialización.
     * Carga la lista inicial de películas en la tabla de la vista.
     */
    public void iniciar() {
        cargarEntidades();
    }

    @Override
    public void cargarEntidades() {
        try {
            List<Prestamo> prestamos = prestamoDAO.obtenerTodos();
            view.mostrarPrestamos(prestamos);

        } catch (DataAccessException e) {
            System.out.println(e.getMessage());
            view.mostrarError("Error de base de datos al cargar clientes: " + e.getMessage());
        } catch (Exception e) {
            System.out.println(e.getMessage());
            view.mostrarError("Error inesperado al cargar clientes: " + e.getMessage());
        }
    }

    private Prestamo obtenerYValidarDatosDeLaVista(boolean esActualizacion) throws ValidacionDatosException {
        // 1. Obtener datos de la Vista usando los getters
        String idPrestamoRaw = view.getIdPrestamo();
        String idClienteRaw = view.getIdCliente();
        String codigoPeliculaRaw = view.getCodigoPelicula();
        String fechaPrestamoRaw = view.getFechaPrestamo();
        String fechaDevolucionRaw = view.getFechaDevolucion();
        String estadoPrestamoRaw = view.getEstadoPrestamo();

        int idPrestamo;
        int codigoPelicula;
        int idCliente;
        LocalDateTime fechaPestamo;
        String estadoPrestamo = "";

        // 2.Validar codigo Prestamo
        if (idPrestamoRaw == null || idPrestamoRaw.trim().isEmpty()) {
            throw new ValidacionDatosException("El ID Prestamo no puede estar vacío.");
        }
        if (Integer.MAX_VALUE < Long.parseLong(idPrestamoRaw)) {
            throw new ValidacionDatosException("El numero maximo para ID Prestamo es de: " + Integer.MAX_VALUE);
        }
        idPrestamo = Integer.parseInt(idPrestamoRaw);

        // 3.Validar ID cliente
        if (idClienteRaw == null || idClienteRaw.trim().isEmpty()) {
            throw new ValidacionDatosException("El ID Cliente no puede estar vacío.");
        }
        if (Integer.MAX_VALUE < Long.parseLong(idPrestamoRaw)) {
            throw new ValidacionDatosException("El numero maximo para ID Prestamo es de: " + Integer.MAX_VALUE);
        }
        idCliente = Integer.parseInt(idClienteRaw);

        // 4.Validar codigo pelicula
        if (codigoPeliculaRaw == null || codigoPeliculaRaw.trim().isEmpty()) {
            throw new ValidacionDatosException("El Codigo Pelicula no puede estar vacío.");
        }
        if (Integer.MAX_VALUE < Long.parseLong(codigoPeliculaRaw)) {
            throw new ValidacionDatosException("El numero maximo para Codigo Pelicula es de: " + Integer.MAX_VALUE);
        }
        codigoPelicula = Integer.parseInt(codigoPeliculaRaw);

        //5.Validar titulo de Prestamo

        if (fechaPrestamoRaw == null || fechaPrestamoRaw.trim().isEmpty()) {
            throw new ValidacionDatosException("El la fecha no puede estar vacío.");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate fechaPrestamoFormat = LocalDate.parse(fechaPrestamoRaw,formatter);
        int anioActual = LocalDate.now().getYear();

        // Validar año
        if (fechaPrestamoFormat.getYear() > anioActual) {
            throw new ValidacionDatosException("La fecha no puede ser de un año futuro");
        }

        if (fechaPrestamoFormat.getYear() < anioActual) {
            throw new ValidacionDatosException("La fecha no puede ser de un año anterior");
        }

        //validar que no sea una fecha posterior al día actual
        if (fechaPrestamoFormat.isAfter(LocalDate.now())) {
            throw new ValidacionDatosException("La fecha no puede ser posterior a la actual");
        }

        fechaPestamo = fechaPrestamoFormat.atStartOfDay();
        
        if(estadoPrestamoRaw == null || estadoPrestamoRaw.trim().isEmpty()){
            estadoPrestamo = estadoPrestamoRaw.equals("Activo") ? "A" : "I";
        }

        //7. Crear el objeto modelo
        Prestamo p = new Prestamo(idPrestamo,idCliente,codigoPelicula,fechaPestamo,null,estadoPrestamo);
        if (esActualizacion) {
            p.setIdPrestamo(view.obtenerIdPrestamoSeleccionado());
        }
        return p;
    }


    @Override
    public void agregarEntidad() {
        try {
            Prestamo nuevaEntidad = obtenerYValidarDatosDeLaVista(false);
            prestamoDAO.crear(nuevaEntidad);
            view.mostrarExito("Prestamo agregado exitosamente.");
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
            int idPrestamo = view.obtenerIdPrestamoSeleccionado();

            if (idPrestamo == -1) {
                view.mostrarError("Por favor, seleccione una Prestamo de la tabla para actualizar.");
                return;
            }

            // 2. Obtener y validar datos de la vista
            Prestamo PrestamoEditado = obtenerYValidarDatosDeLaVista(true);

            // 3. Enviar al DAO
            prestamoDAO.actualizar(PrestamoEditado);

            // 5. Mostrar éxito y refrescar
            view.mostrarExito("¡Prestamo actualizado exitosamente!");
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
            int idPrestamo = view.obtenerIdPrestamoSeleccionado();
            System.out.println("CODIGO Prestamo PARA ELIMINAR " + idPrestamo);
            if (idPrestamo == -1) {
                view.mostrarError("Por favor, seleccione una Prestamo de la tabla para eliminar.");
            }
            // 2. Enviar al DAO
            prestamoDAO.eliminar(idPrestamo);

            // 4. Mostrar éxito y refrescar
            view.mostrarExito("¡Prestamo eliminada!");
            view.limpiarFormulario();
            cargarEntidades();
        }
        catch (DataAccessException e) {
            e.printStackTrace();
            view.mostrarError("Error al eliminar la Prestamo: " + e.getMessage());
        }
    }

    @Override
    public void buscarEtidad(String titulo) {
        /*try {
            if (titulo == null || titulo.trim().isEmpty()) {
                throw new ValidacionDatosException("El campo de búsqueda de Campo no puede estar vacío.");
            }
            List<Prestamo> prestamos = prestamoDAO.buscarPorTitulo(titulo);

            // Muestra solo ese cliente en la tabla
            view.mostrarPrestamos(prestamos);
        } catch (ValidacionDatosException | EntidadNoEncontradaException e) {
            view.mostrarError(e.getMessage());
        } catch (DataAccessException e) {
            view.mostrarError("Error de base de datos al buscar: " + e.getMessage());
        } catch (Exception e) {
            view.mostrarError("Error inesperado al buscar: " + e.getMessage());
        }*/

    }

    @Override
    public void cargarEntidadParaEdicion(String idPrestamoRaw) {
        try {
            if (idPrestamoRaw == null) {
                throw new ValidacionDatosException("Por favor, seleccione un ID prestamo de la tabla.");
            }
            int id = Integer.parseInt(idPrestamoRaw);
            Prestamo Prestamo = prestamoDAO.obtenerPorId(id);
            view.mostrarDatosDBPersonalFormulario(Prestamo);
        } catch (ValidacionDatosException | EntidadNoEncontradaException e) {
            System.out.println(e.getMessage());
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
    private void cargarPrestamos() {
        try {
            List<Prestamo> Prestamos = prestamoDAO.obtenerTodos();
            view.refrescarTabla(Prestamos);
        } catch (Exception e) {
            // Un error al cargar la lista de películas
            view.mostrarError("Error al cargar la lista de películas: " + e.getMessage());
        }
    }


    public void limpiarFormulario(){
        this.view.limpiarFormulario();
    }
}
