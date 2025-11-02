package com.proyecto.controlador;

import com.google.protobuf.Internal.IntList;
import com.proyecto.dao.IClienteDAO;
import com.proyecto.excepciones.DataAccessException;
import com.proyecto.excepciones.EntidadDuplicadaException;
import com.proyecto.excepciones.EntidadNoEncontradaException;
import com.proyecto.excepciones.ValidacionDatosException;
import com.proyecto.modelo.Cliente;
import com.proyecto.util.HelpeLength;
import com.proyecto.util.HelperInt;
import com.proyecto.vista.IClienteView;

import java.awt.Component;
import java.util.Collections;
import java.util.List;

import javax.swing.JOptionPane;

/**
 * Controlador para la gestión de Clientes.
 * Conecta la Vista (PanelGestionClientes) con el Modelo (IClienteDAO).
 * No contiene código de Swing.
 */
public class ClienteControlador implements IController {

    private final IClienteDAO dao;
    private final IClienteView vista;
    private final String REGEX_EMAIL = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
    private final String REGEX_PHONE = "^\\+?[0-9]{1,3}?[-.\\s]?\\(?[0-9]{1,4}?\\)?[-.\\s]?[0-9]{1,4}[-.\\s]?[0-9]{1,9}$";

    /**
     * Constructor para Inyección de Dependencias.
     *
     * @param clienteDAO La implementación del DAO (Modelo).
     * @param vista      La implementación de la Vista.
     */
    public ClienteControlador(IClienteDAO clienteDAO, IClienteView vista) {
        this.dao = clienteDAO;
        this.vista = vista;
        vista.setControlador(this);
    }

    /**
     * Carga inicial de todos los clientes en la tabla.
     */
    @Override
    public void iniciar() {
        cargarEntidades();
    }

    @Override
    public void cargarEntidades() {
        try {
            List<Cliente> clientes = dao.obtenerTodos();
            vista.mostrarClientes(clientes);
        } catch (DataAccessException e) {
            System.out.println(e.getMessage());
            vista.mostrarError("Error de base de datos al cargar clientes: " + e.getMessage());
        } catch (Exception e) {
            System.out.println(e.getMessage());
            vista.mostrarError("Error inesperado al cargar clientes: " + e.getMessage());
        }
    }

    @Override
    public void agregarEntidad() {
        try {
            Cliente nuevaEntidad = obtenerYValidarDatosDeLaVista(false);
            dao.crear(nuevaEntidad);
            vista.mostrarExito("Cliente agregado exitosamente.");
            vista.limpiarFormulario();
            cargarEntidades(); // Recargar la tabla
        } catch (ValidacionDatosException | EntidadDuplicadaException | DataAccessException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    @Override
    public void actualizarEntidad() {
        try {
            // 1. Obtener ID seleccionado
            int id = vista.obtenerIdClienteSeleccionado();
            if (id == -1) {
                vista.mostrarError("Por favor, seleccione un cliente de la tabla para actualizar.");
                return;
            }

            // 2. Obtener y validar datos de la vista
            Cliente clienteEditado = obtenerYValidarDatosDeLaVista(true);

            // 3. Enviar al DAO
            dao.actualizar(clienteEditado);

            // 5. Mostrar éxito y refrescar
            vista.mostrarExito("¡Cliente actualizado exitosamente!");
            vista.limpiarFormulario();
            cargarEntidades();

        } catch (ValidacionDatosException | DataAccessException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    @Override
    public void eliminarEntidad() {
        try {
            // 1. Obtener ID seleccionado
            int id = vista.obtenerIdClienteSeleccionado();
            if (id == -1) {
                vista.mostrarError("Por favor, seleccione un cliente de la tabla para eliminar.");
                return;
            }

            // 2. Enviar al DAO
            dao.eliminar(id);

            // 4. Mostrar éxito y refrescar
            vista.mostrarExito("!Cliente eliminado!");
            vista.limpiarFormulario();
            cargarEntidades();

        } catch (DataAccessException e) {
            vista.mostrarError("Error al eliminar el cliente: " + e.getMessage());
        }
    }

    /**
     * Método helper privado que nos pediste.
     * Obtiene los datos de la vista y aplica la lógica de validación.
     *
     * @param esActualizacion Sabiendo si es una actualización (ID deshabilitado)
     * @return Un objeto Cliente listo para ser guardado.
     * @throws ValidacionDatosException si los datos no son válidos.
     */
    private Cliente obtenerYValidarDatosDeLaVista(boolean esActualizacion) throws ValidacionDatosException {
        // 1. Obtener datos de la Vista usando los getters
        String id = vista.getIdCliente();
        String nombre = vista.getNombre();
        String direccion = vista.getDireccion();
        String telefono = vista.getTelefono();
        String email = vista.getEmail();
        String estadoTexto = vista.getEstado(); // "Activo" o "Inactivo"

        // 2.Validar datos (aquí va la lógica de T3)
        if (id == null || id.trim().isEmpty()) {
            throw new ValidacionDatosException("El ID del cliente no puede estar vacío.");
        }
        if (!HelperInt.tryParseInt(id)) {
            throw new ValidacionDatosException("El Id el cliente debe ser un número entre 1 y " + Integer.MAX_VALUE);
        }

        if (Integer.parseInt(id) <= 0) {
            throw new ValidacionDatosException("El Id el cliente debe ser un número entre 1 y " + Integer.MAX_VALUE);
        }

        // 3.validar datos nombre

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionDatosException("El nombre no puede estar vacío.");
        }

        if (nombre.length() > HelpeLength.CLIENT_NAME_LENGTH) {
            throw new ValidacionDatosException("El nombre excede del tamaño permitido");
        }

        // 4.Validar direcion
        if (direccion == null || direccion.trim().isEmpty()) {
            throw new ValidacionDatosException("La direccion no puede estar vacia");
        }
        if (direccion.length() > HelpeLength.CLIENT_DIRECTION_LENGTH) {
            throw new ValidacionDatosException("La direccion excede el tamaño permitido");
        }

        // 5.Validacion de Telefono
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new ValidacionDatosException("El telefono no puede ser vacio");
        }

        if (telefono.length() > HelpeLength.CLIENT_TELEPHONE_LENGTH) {
            throw new ValidacionDatosException("El telefono excede del tamaño permitido");
        }

        // 6.Validación de Email simple (puedes mejorarla con regex)
        if (email == null && email.trim().isEmpty()) {
            throw new ValidacionDatosException("El email no puede quedar vacio");
        }

        if (!email.matches(REGEX_EMAIL)) {
            throw new ValidacionDatosException("El formato del email no es valido");
        }

        if (email.length() > HelpeLength.CLIENT_EMAIL_LENGTH) {
            throw new ValidacionDatosException("El email excede del tamaño permitido");
        }

        if (!telefono.matches(REGEX_PHONE)) {
            throw new ValidacionDatosException("El formato del teléfono no es válido");
        }

        // 7.validar estado
        // Convertir datos
        String estadoBD = "";
        if (estadoTexto != null && !estadoTexto.trim().isEmpty()) {
            estadoBD = estadoTexto.equals("Activo") ? "A" : "I";
        }

        // 8. Crear el objeto modelo
        Cliente c = new Cliente(Integer.parseInt(id), nombre, direccion, telefono, email, estadoBD);
        if (esActualizacion) {
            c.setIdCliente(vista.obtenerIdClienteSeleccionado());
        }
        return c;
    }

    /**
     * Busca un cliente por su ID y actualiza la tabla (o muestra error).
     *
     * @param idCliente El ID a buscar.
     */
    @Override
    public void buscarEtidad(String idCliente) {
        try {
            if (idCliente == null || idCliente.trim().isEmpty()) {
                throw new ValidacionDatosException("El campo de búsqueda de ID no puede estar vacío.");
            }
            List<Cliente> clientes = dao.buscarSugerenciaPorNombre(idCliente);
            vista.mostrarClientes(clientes);
        } catch (ValidacionDatosException | EntidadNoEncontradaException e) {
            vista.mostrarError(e.getMessage());
        } catch (DataAccessException e) {
            vista.mostrarError("Error de base de datos al buscar: " + e.getMessage());
        } catch (Exception e) {
            vista.mostrarError("Error inesperado al buscar: " + e.getMessage());
        }
    }

    /**
     * Carga un cliente (por ID) en el formulario para su edición.
     *
     * @param idCliente El ID del cliente a editar.
     */
    public void cargarEntidadParaEdicion(String idCliente) {
        try {
            if (idCliente == null) {
                throw new ValidacionDatosException("Por favor, seleccione un cliente de la tabla.");
            }
            int id = Integer.parseInt(idCliente);
            Cliente cliente = dao.obtenerPorId(id);
            vista.mostrarClienteEnFormulario(cliente);
        } catch (ValidacionDatosException | EntidadNoEncontradaException e) {
            vista.mostrarError(e.getMessage());
        } catch (DataAccessException e) {
            System.out.println(e.getMessage());
            vista.mostrarError("Error de base de datos al cargar cliente: " + e.getMessage());
        } catch (Exception e) {
            System.out.println(e.getMessage());
            vista.mostrarError("Error inesperado al cargar cliente: " + e.getMessage());
        }
    }

}
