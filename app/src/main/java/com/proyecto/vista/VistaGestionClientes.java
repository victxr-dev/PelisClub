package com.proyecto.vista;

import com.proyecto.controlador.ClienteControlador;
import com.proyecto.modelo.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Implementación del JPanel para la pestaña "Gestión de Clientes".
 * Esta clase implementa IClienteView y contiene todos los componentes de Swing.
 * *@author Joel Delcompare
 */
public class VistaGestionClientes extends JPanel implements IClienteView {

    // Componentes del Formulario
    private JTextField txtIdCliente;
    private JTextField txtNombre;
    private JTextField txtDireccion;
    private JTextField txtTelefono;
    private JTextField txtEmail;
    private JComboBox<String> comboEstado;
    private JButton btnGuardar;
    private JButton btnLimpiar;

    // Componentes de Búsqueda y Tabla
    private JTextField txtBuscar;
    private JButton btnBuscar;
    private JButton btnListarTodos;
    private JTable tablaClientes;
    private DefaultTableModel tableModel;
    private JButton btnEditar;
    private JButton btnEliminar;

    // Referencia al Controlador
    private ClienteControlador controlador;

    public VistaGestionClientes() {
        // Inicializa los componentes visuales
        initComponents();
        // Configura los Action Listeners
        initListeners();
    }

    // Tarea T20: Implementar la Vista
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        // --- Panel Superior: Formulario de Cliente ---
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Cliente"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 1: ID Cliente
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelFormulario.add(new JLabel("ID Cliente (DNI/Cédula):"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        txtIdCliente = new JTextField(20);
        panelFormulario.add(txtIdCliente, gbc);

        // Fila 1: Nombre
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0;
        panelFormulario.add(new JLabel("Nombre Completo:"), gbc);
        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        txtNombre = new JTextField(20);
        panelFormulario.add(txtNombre, gbc);

        // Fila 2: Dirección
        gbc.gridx = 0;
        gbc.gridy = 1;
        panelFormulario.add(new JLabel("Dirección:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 3; // Ocupa 3 columnas
        txtDireccion = new JTextField();
        panelFormulario.add(txtDireccion, gbc);

        // Fila 3: Teléfono
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        panelFormulario.add(new JLabel("Teléfono:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 2;
        txtTelefono = new JTextField();
        panelFormulario.add(txtTelefono, gbc);

        // Fila 3: Email
        gbc.gridx = 2;
        gbc.gridy = 2;
        panelFormulario.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3;
        gbc.gridy = 2;
        txtEmail = new JTextField();
        panelFormulario.add(txtEmail, gbc);

        // Fila 4: Estado
        gbc.gridx = 0;
        gbc.gridy = 3;
        panelFormulario.add(new JLabel("Estado:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 3;
        comboEstado = new JComboBox<>(new String[] { "Activo", "Inactivo" });
        panelFormulario.add(comboEstado, gbc);

        // Fila 5: Botones del Formulario
        JPanel panelBotonesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnGuardar = new JButton("Guardar");
        btnGuardar.setBackground(new java.awt.Color(51, 153, 255));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setIcon(new javax.swing.ImageIcon(
                getClass().getResource("/com/proyecto/vista/resources/icons/save_20X20.png"))); // NOI18N

        btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setBackground(new java.awt.Color(255, 51, 255));
        btnLimpiar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnLimpiar.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setIcon(new javax.swing.ImageIcon(
                getClass().getResource("/com/proyecto/vista/resources/icons/clean_20X20.png"))); // NOI18N

        panelBotonesForm.add(btnGuardar);
        panelBotonesForm.add(btnLimpiar);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        panelFormulario.add(panelBotonesForm, gbc);

        add(panelFormulario, BorderLayout.NORTH);

        // --- Panel Central: Búsqueda y Tabla ---
        JPanel panelTabla = new JPanel(new BorderLayout(5, 5));
        panelTabla.setBorder(BorderFactory.createTitledBorder("Clientes Registrados"));

        // Barra de Búsqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.add(new JLabel("Buscar por ID o Nombre:"));
        txtBuscar = new JTextField(25);
        btnBuscar = new JButton("Buscar");

        btnBuscar.setBackground(new java.awt.Color(0, 153, 255));
        btnBuscar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnBuscar.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscar.setIcon(new javax.swing.ImageIcon(
                getClass().getResource("/com/proyecto/vista/resources/icons/search_15x15.png"))); // NOI18N

        btnListarTodos = new JButton("Listar Todos");
        btnListarTodos.setBackground(new java.awt.Color(0, 204, 0));
        btnListarTodos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnListarTodos.setForeground(new java.awt.Color(255, 255, 255));
        btnListarTodos.setIcon(new javax.swing.ImageIcon(
                getClass().getResource("/com/proyecto/vista/resources/icons/list_20x20.png"))); // NOI18N

        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnListarTodos);

        panelTabla.add(panelBusqueda, BorderLayout.NORTH);

        // Tabla
        String[] columnas = { "ID Cliente", "Nombre", "Dirección", "Teléfono", "Email", "Estado" };
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hace la tabla no editable
            }
        };
        tablaClientes = new JTable(tableModel);
        tablaClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tablaClientes);

        panelTabla.add(scrollPane, BorderLayout.CENTER);

        // Panel de botones de la Tabla (Editar/Eliminar)
        JPanel panelBotonesTabla = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnEditar = new JButton("Cargar para Editar");
        btnEliminar = new JButton("Eliminar Cliente");
        panelBotonesTabla.add(btnEditar);
        panelBotonesTabla.add(btnEliminar);

        panelTabla.add(panelBotonesTabla, BorderLayout.SOUTH);

        add(panelTabla, BorderLayout.CENTER);
    }

    /**
     * Conecta los eventos de los botones (clics) con los métodos del Controlador.
     */
    private void initListeners() {

        // Botones del Formulario
        btnGuardar.addActionListener(e -> {
            if (this.txtIdCliente.isEnabled()) {
                controlador.agregarEntidad();
            } else {
                controlador.actualizarEntidad();
            }
        });

        btnLimpiar.addActionListener(e -> this.limpiarFormulario());

        // Botones de Búsqueda y Tabla
        btnBuscar.addActionListener(e -> controlador.buscarEtidad(txtBuscar.getText()));

        btnListarTodos.addActionListener(e -> controlador.cargarEntidades());

        btnEditar.addActionListener(e -> {
            int filaSeleccionada = tablaClientes.getSelectedRow();
            if (filaSeleccionada != -1) {
                Integer idCliente = (Integer) tableModel.getValueAt(filaSeleccionada, 0);
                controlador.cargarEntidadParaEdicion(idCliente.toString());
            } else {
                mostrarError("Por favor, seleccione un cliente de la tabla para editar.");
            }
        });

        btnEliminar.addActionListener(e -> {
            int filaSeleccionada = tablaClientes.getSelectedRow();
            if (filaSeleccionada != -1) {
                Integer idCliente = (Integer) tableModel.getValueAt(filaSeleccionada, 0);
                // Pedimos confirmación
                int respuesta = JOptionPane.showConfirmDialog(
                        this,
                        "¿Está seguro de que desea eliminar al cliente " + idCliente + "?",
                        "Confirmar Eliminación",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (respuesta == JOptionPane.YES_OPTION) {
                    controlador.eliminarEntidad();
                }
            } else {
                mostrarError("Por favor, seleccione un cliente de la tabla para eliminar.");
            }
        });
    }

    // --- Implementación de los métodos de la interfaz IClienteView ---

    @Override
    public void mostrarError(String mensaje) {
        // Asegurarnos de que se muestra en el hilo de Swing
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        });
    }

    @Override
    public void mostrarExito(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    @Override
    public void limpiarFormulario() {
        SwingUtilities.invokeLater(() -> {
            txtIdCliente.setText("");
            txtIdCliente.setEnabled(true); // Habilitar ID por si estaba deshabilitado (modo edición)
            txtNombre.setText("");
            txtDireccion.setText("");
            txtTelefono.setText("");
            txtEmail.setText("");
            comboEstado.setSelectedItem("Activo");
            txtBuscar.setText("");
        });
    }

    @Override
    public void mostrarClienteEnFormulario(Cliente cliente) {
        SwingUtilities.invokeLater(() -> {
            txtIdCliente.setText(Integer.toString(cliente.getIdCliente()));
            txtIdCliente.setEnabled(false); // Deshabilitar ID durante la edición
            txtNombre.setText(cliente.getNombre());
            txtDireccion.setText(cliente.getDireccion());
            txtTelefono.setText(cliente.getTelefono());
            txtEmail.setText(cliente.getEmail());
            comboEstado.setSelectedItem(cliente.getEstado().equals("A") ? "Activo" : "Inactivo");
        });
    }

    @Override
    public void mostrarClientes(List<Cliente> clientes) {
        SwingUtilities.invokeLater(() -> {
            // Limpiar tabla actual
            tableModel.setRowCount(0);

            // Llenar tabla con nuevos datos
            for (Cliente cliente : clientes) {
                tableModel.addRow(new Object[] {
                        cliente.getIdCliente(),
                        cliente.getNombre(),
                        cliente.getDireccion(),
                        cliente.getTelefono(),
                        cliente.getEmail(),
                        cliente.getEstado().equals("A") ? "Activo" : "Inactivo"
                });
            }
        });
    }

    @Override
    public void setControlador(ClienteControlador controlador) {
        this.controlador = controlador;

        // Cargamos los clientes iniciales al asignar el controlador
        this.controlador.iniciar();
    }

    @Override
    public int obtenerIdClienteSeleccionado() {
        String idStr = txtIdCliente.getText().trim();
        if (idStr.isEmpty()) {
            return -1; // No hay selección
        }
        try {
            return Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            System.err.println("Error al parsear ID: " + idStr);
            return -1; // ID inválido en el campo
        }
    }

    @Override
    public String getIdCliente() {
        return txtIdCliente.getText();
    }

    @Override
    public String getNombre() {
        return txtNombre.getText();
    }

    @Override
    public String getDireccion() {
        return txtDireccion.getText();
    }

    @Override
    public String getTelefono() {
        return txtTelefono.getText();
    }

    @Override
    public String getEmail() {
        return txtEmail.getText();
    }

    @Override
    public String getEstado() {
        return (String) comboEstado.getSelectedItem();
    }
}
