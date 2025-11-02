package com.proyecto.dao.impl;

import com.proyecto.dao.IClienteDAO;
import com.proyecto.excepciones.DataAccessException;
import com.proyecto.excepciones.EntidadDuplicadaException;
import com.proyecto.excepciones.EntidadNoEncontradaException;
import com.proyecto.excepciones.IntegridadDatosException;
import com.proyecto.modelo.Cliente;
import com.proyecto.modelo.Pelicula;
import com.proyecto.util.ConexionDB;
import com.proyecto.util.HelperInt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación concreta de IClienteDAO utilizando JDBC para MySQL.
 * Se encarga de todas las operaciones CRUD (Crear, Leer, Actualizar, Eliminar)
 * para la entidad Cliente en la base de datos.
 * 
 * @author VICTOR MEJIA
 */
public class ClienteDaoImpl implements IClienteDAO {

    // Consultas SQL predefinidas para evitar SQL Injection
    private static final String SQL_SELECT = "SELECT idCliente, nombre, direccion, telefono, email, estado FROM Clientes ";
    private static final String SQL_SELECT_ORDERED = SQL_SELECT + " order by idCliente desc";
    private static final String SQL_SELECT_BY_ID = SQL_SELECT + " WHERE idCliente = ?";
    private static final String SQL_INSERT = "INSERT INTO Clientes (idCliente,nombre, direccion, telefono, email, estado) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE Clientes SET nombre = ?, direccion = ?, telefono = ?, email = ?, estado = ? WHERE idCliente = ?";
    private static final String SQL_DELETE = "DELETE FROM Clientes WHERE idCliente = ?";
    private static final String SQL_CHECK_EXISTS = "SELECT 1 FROM Clientes WHERE idCliente = ?";
    private static final String SQL_SELECT_BY_NAME_TELEPHONE = "SELECT 1 FROM Clientes WHERE idCliente = ? OR telefono = ?";
    private static final String SQL_SELECT_STATUS_ACTIVE = SQL_SELECT + " WHERE estado = 'A' ";
    private static final String SQL_SELECT_BY_NAME_SUGGESTION = SQL_SELECT + "  WHERE nombre LIKE  ? LIMIT 10";

    // Constante para el código de error de FK de MySQL
    private static final int MYSQL_FK_VIOLATION_CODE = 1451;
    // Constante para el código de error de PK duplicada de MySQL
    private static final int MYSQL_PK_DUPLICATE_CODE = 1062;

    /**
     * Obtiene una conexión a la base de datos desde el Singleton ConexionDB.
     *
     * @return una conexión JDBC.
     * @throws DataAccessException si ocurre un error al obtener la conexión.
     */
    private Connection getConexion() {
        try {
            return ConexionDB.getInstancia().getConnection();
        } catch (SQLException e) {
            // Lanza nuestra excepción personalizada de runtime si la conexión falla
            throw new DataAccessException("Error al obtener la conexión con la base de datos", e);
        }
    }

    /**
     * Mapea un ResultSet a un objeto Cliente.
     * Método de utilidad interno.
     */
    private Cliente mapResultSetToCliente(ResultSet rs) throws SQLException {
        String idClienteRaw = rs.getString("idCliente");
        int idCliente = Integer.parseInt(idClienteRaw);
        String nombre = rs.getString("nombre");
        String direccion = rs.getString("direccion");
        String telefono = rs.getString("telefono");
        String email = rs.getString("email");
        String estado = rs.getString("estado");
        return new Cliente(idCliente, nombre, direccion, telefono, email, estado);
    }

    @Override
    public void crear(Cliente cliente) throws EntidadDuplicadaException, DataAccessException {
        // TODO: Requisito 2: Validar que un cliente sea ingresado solo una vez.
        // TODO: capturar la excepcion SQLExcepion
        // TODO: lanzar EntidadDuplicadaException cuando de un error de llave duplicaada
        // TODO: lanzar DataAccessException si no se actualizo ningun registro (no
        // deberia pasar pero es buuena práctica)
        String sql = SQL_INSERT;
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {

            if (existsPorIdCliente(cliente.getIdCliente())) {
                throw new EntidadDuplicadaException("Ya existe un cliente con codigo " + cliente.getIdCliente());
            }
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, cliente.getIdCliente());
            pstmt.setString(2, cliente.getNombre());
            pstmt.setString(3, cliente.getDireccion());
            pstmt.setString(4, cliente.getTelefono());
            pstmt.setString(5, cliente.getEmail());
            pstmt.setString(6, cliente.getEstado());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al guardar un cliente", e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public Cliente obtenerPorId(Integer idCliente) throws EntidadNoEncontradaException {
        String sql = SQL_SELECT_BY_ID;
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idCliente);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToCliente(rs);
            } else {
                throw new EntidadNoEncontradaException("Cliente no encontrado con ID" + idCliente);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al buscar Cliente por ID", e);
        } finally {
            ConexionDB.close(conn, pstmt, rs);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws EntidadNoEncontradaException, DataAccessException {
        // TODO: Primero verificar que exista para lanzar la excepción correcta
        // EntidadNoEncontradaException
        // TODO: tambien si no se logra actualizar nada lanzar
        // EntidadNoEncontradaException
        // TODO: capturar la excepcion SQLExcepion y relanzarla como DataAccessException
        String sql = SQL_UPDATE;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            if (!existe(cliente.getIdCliente())) {
                throw new EntidadNoEncontradaException("Cliente con ID " + cliente.getIdCliente() + " no encontrado");
            }
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, cliente.getNombre());
            pstmt.setString(2, cliente.getDireccion());
            pstmt.setString(3, cliente.getTelefono());
            pstmt.setString(4, cliente.getEmail());
            pstmt.setString(5, cliente.getEstado());
            pstmt.setInt(6, cliente.getIdCliente());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar el cliente");
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public void eliminar(Integer idCliente) throws EntidadNoEncontradaException, IntegridadDatosException {
        String sql = SQL_DELETE;
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            if (!existe(idCliente)) {
                throw new EntidadNoEncontradaException("Cliente con ID " + idCliente + " no encontrado");
            }
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idCliente);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == MYSQL_FK_VIOLATION_CODE) {
                throw new IntegridadDatosException(
                        "No se puede eliminar el cliente con ID " + idCliente + ". tiene registro de prestamos.");
            } else {
                throw new DataAccessException("Error de base de datos al intentar eliminar cliente: " + e.getMessage(),
                        e);
            }
        } finally {
            ConexionDB.close(conn, pstmt);
        }

    }

    private boolean existsPorIdCliente(int idCliente) throws DataAccessException {
        String sql = SQL_SELECT_BY_ID;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idCliente);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al buscar cliente por Nombre y Telefono");
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public List<Cliente> obtenerTodos() throws DataAccessException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = SQL_SELECT_ORDERED;
        Connection conn = getConexion();
        try (
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                clientes.add(mapResultSetToCliente(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al obtener la lista de clientes de la base de datos", e);
        }

        return clientes;
    }

    /**
     * Método de utilidad interna para verificar la existencia de un cliente.
     * se puede usar en crear() y actualizar() para lanzar las excepciones
     * correctas.
     */
    private boolean existe(int idCliente) throws DataAccessException {
        String sql = SQL_CHECK_EXISTS;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idCliente);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next(); // Retorna true si encuentra al menos un registro
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al verificar la existencia del cliente", e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public List<Cliente> obtenerClientesActivos() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = SQL_SELECT_STATUS_ACTIVE;
        Connection conn = null;

        try {
            conn = getConexion();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                clientes.add(mapResultSetToCliente(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al obtener la lista de clientes de la base de datos", e);
        } finally {
            ConexionDB.close(conn);
        }
        return clientes;
    }

    @Override
    public List<Cliente> buscarSugerenciaPorNombre(String busqueda) throws DataAccessException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = SQL_SELECT_BY_NAME_SUGGESTION;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConexion();
            if (HelperInt.tryParseInt(busqueda)) {
                pstmt = conn.prepareStatement(SQL_SELECT_BY_ID);
                pstmt.setInt(1, Integer.parseInt(busqueda));
            } else {
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, "%" + busqueda + "%");
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    clientes.add(mapResultSetToCliente(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al buscar el nombre " + busqueda + " del cliente", e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
        return clientes;
    }

}
