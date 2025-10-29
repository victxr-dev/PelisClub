package com.proyecto.vista;

import com.proyecto.controlador.ClienteControlador;
import com.proyecto.modelo.Cliente;
import java.util.List;

/**
 * Interfaz para la Vista de Gestión de Clientes
 * El Controlador (ClienteControlador) dependerá de esta interfaz,
 * 
 * @author Joel Delcompare
 */
public interface IClienteView {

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
     * Actualiza la Table con una nueva lista de clientes.
     * 
     * @param clientes La lista de clientes a mostrar.
     */
    void mostrarClientes(List<Cliente> clientes);

    /**
     * Rellena el formulario con los datos de un cliente (para edición).
     * 
     * @param cliente El cliente a editar.
     */
    void mostrarClienteEnFormulario(Cliente cliente);

    void setControlador(ClienteControlador controlador);

    /**
     * Obtiene el ID del cliente seleccionado en la tabla.
     * 
     * @return El ID del cliente, o null si no hay selección.
     */
    int obtenerIdClienteSeleccionado();

    /**
     * Obtiene el texto del campo ID Cliente.
     * 
     * @return El ID del cliente.
     */
    String getIdCliente();

    /**
     * Obtiene el texto del campo Nombre.
     * 
     * @return El Nombre del cliente.
     */
    String getNombre();

    /**
     * Obtiene el texto del campo Dirección.
     * 
     * @return La Dirección del cliente.
     */
    String getDireccion();

    /**
     * Obtiene el texto del campo Teléfono.
     * 
     * @return El Teléfono del cliente.
     */
    String getTelefono();

    /**
     * Obtiene el texto del campo Email.
     * 
     * @return El Email del cliente.
     */
    String getEmail();

    /**
     * Obtiene el ítem seleccionado del ComboBox Estado.
     * 
     * @return El Estado (ej. "Activo" o "Inactivo").
     */
    String getEstado();
}
