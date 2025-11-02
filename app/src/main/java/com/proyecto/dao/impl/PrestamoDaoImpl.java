package com.proyecto.dao.impl;

import com.proyecto.dao.IPrestamoDAO;
import com.proyecto.excepciones.*;

import com.proyecto.modelo.Pelicula;
import com.proyecto.modelo.Prestamo;
import com.proyecto.modelo.PrestamoClientePelicula;
import com.proyecto.util.ConexionDB;
import com.proyecto.util.HelperInt;

import java.sql.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDaoImpl implements IPrestamoDAO {

    private static final String SQL_SELECT = "SELECT idPrestamo,idCliente,codigoPelicula,fechaPrestamo,fechaDevolucion,estadoPrestamo FROM Prestamos";
    private static final String SQL_SELECT_BY_ID = SQL_SELECT + " WHERE idPrestamo = ?";
    private static final String SQL_INSERT = "INSERT INTO Prestamos (idPrestamo,idCliente,codigoPelicula,fechaPrestamo,fechaDevolucion,estadoPrestamo) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE Prestamos SET idCliente = ?, codigoPelicula = ?,fechaPrestamo = ?, fechaDevolucion = ?, estadoPrestamo = ? WHERE idPrestamo = ?";
    private static final String SQL_DELETE = "DELETE FROM Prestamos WHERE idPrestamo = ?";
    private static final String SQL_CHECK_EXISTS_PRESTAMO_CODIGO_CLIENTE = "SELECT 1 FROM Prestamos WHERE idPrestamo = ?";
    private static final String SQL_CHECK_STOCK_BY_EJEMPLARES = "SELECT CASE " +
            "WHEN COUNT(prest.codigoPelicula) >= peli.ejemplares THEN TRUE " +
            "ELSE FALSE " +
            "END AS estadoAgotado " +
            "FROM Peliculas peli LEFT JOIN Prestamos prest ON prest.codigoPelicula = peli.codigoPelicula AND prest.estadoPrestamo = 'A' WHERE peli.codigoPelicula = ?";

    // private static final String SQL_UPDATE_DEVOLUCION = "UPDATE Prestamos SET
    // fechaDevolucion = ?,estadoPrestamo = ? WHERE idPrestamo = ?";
    private static final String SQL_UPDATE_DEVOLUCION = "UPDATE Prestamos p " +
            "JOIN Peliculas pel ON p.codigoPelicula = pel.codigoPelicula " +
            "SET p.fechaDevolucion = ?, " +
            "    p.estadoPrestamo = ?, " +
            "    pel.ejemplares = pel.ejemplares + 1 " +
            "WHERE p.idPrestamo = ? " +
            "AND pel.codigoPelicula = ?";
    private static final String SQL_CHECK_EXISTS_CLIENTE_PELICULA_PRESTAMO = "SELECT 1 FROM Prestamos WHERE idCliente = ? AND codigoPelicula = ?  AND fechaDevolucion IS NULL";
    private static final String SQL_SELECT_CLIENT_MOVIE_LOANS_JOIN = "SELECT p.idPrestamo,c.nombre as cliente,m.codigoPelicula,m.titulo as titulo,p.fechaPrestamo,p.fechaDevolucion,p.estadoPrestamo FROM Prestamos p"
            +
            " INNER JOIN Clientes c ON p.idCliente = c.idCliente INNER JOIN Peliculas m ON p.codigoPelicula = m.codigoPelicula order by  p.estadoPrestamo,  p.fechaPrestamo desc";
    private static final String SQL_SELECT_BY_CLIENT_JOIN = "SELECT p.idPrestamo,c.nombre as cliente,m.codigoPelicula,m.titulo as titulo,p.fechaPrestamo,p.fechaDevolucion,p.estadoPrestamo FROM Prestamos p"
            +
            " INNER JOIN Clientes c ON p.idCliente = c.idCliente INNER JOIN Peliculas m ON p.codigoPelicula = m.codigoPelicula WHERE c.nombre LIKE ?";

    private static final String SQL_SELECT_BY_ID_JOIN = "SELECT p.idPrestamo,c.nombre as cliente,m.codigoPelicula,m.titulo as titulo,p.fechaPrestamo,p.fechaDevolucion,p.estadoPrestamo FROM Prestamos p"
            +
            " INNER JOIN Clientes c ON p.idCliente = c.idCliente INNER JOIN Peliculas m ON p.codigoPelicula = m.codigoPelicula WHERE p.idPrestamo = ?";

    private static final String SQL_DISCOUNT_EJEMPLARES = "UPDATE Peliculas SET ejemplares = ejemplares-1  WHERE codigoPelicula = ?";

    private Prestamo mapResultSetToPrestamo(ResultSet rs) throws SQLException {
        int idPrestamo = rs.getInt("idPrestamo");
        int idCliente = rs.getInt("idCliente");
        int codigoPelicula = rs.getInt("codigoPelicula");
        LocalDateTime fechaPrestamo = rs.getTimestamp("fechaPrestamo").toLocalDateTime();
        String estadoPrestamo = rs.getString("estadoPrestamo");
        Timestamp tsDevolucion = rs.getTimestamp("fechaDevolucion");
        if (tsDevolucion != null) {
            LocalDateTime fechaDevolucion = tsDevolucion.toLocalDateTime();
            return new Prestamo(idPrestamo, idCliente, codigoPelicula, fechaPrestamo, fechaDevolucion, estadoPrestamo);
        }
        return new Prestamo(idPrestamo, idCliente, codigoPelicula, fechaPrestamo, null, estadoPrestamo);
    }

    private PrestamoClientePelicula mapResultSetToPcp(ResultSet rs) throws SQLException {
        int idPrestamo = rs.getInt("idPrestamo");
        String cliente = rs.getString("cliente");
        int codigoPelicula = rs.getInt("codigoPelicula");
        String titulo = rs.getString("titulo");
        LocalDateTime fechaPrestamo = rs.getTimestamp("fechaPrestamo").toLocalDateTime();
        String estadoPrestamo = rs.getString("estadoPrestamo");
        Timestamp tsDevolucion = rs.getTimestamp("fechaDevolucion");
        if (tsDevolucion != null) {
            LocalDateTime fechaDevolucion = tsDevolucion.toLocalDateTime();
            return new PrestamoClientePelicula(idPrestamo, cliente, codigoPelicula, titulo, fechaPrestamo,
                    fechaDevolucion, estadoPrestamo);
        }
        return new PrestamoClientePelicula(idPrestamo, cliente, codigoPelicula, titulo, fechaPrestamo, null,
                estadoPrestamo);
    }

    private Connection getConexion() {
        try {
            return ConexionDB.getInstancia().getConnection();
        } catch (SQLException e) {
            throw new DataAccessException("Error al tener la conexion con la base de datos ", e);
        }

    }

    public boolean descontarEjemplares(int codigoPelicula) throws DataAccessException {
        String sql = SQL_DISCOUNT_EJEMPLARES;
        boolean actualizado = false;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConexion();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, codigoPelicula);
            int filasAfectadas = ps.executeUpdate();
            return actualizado = filasAfectadas > 0;

        } catch (SQLException e) {
            throw new DataAccessException("Error al descontar ejemplar en base de datos");
        }
    }

    @Override
    public void crear(Prestamo prestamo) throws EntidadDuplicadaException, StockInsuficienteException,
            DataAccessException, ValidacionDatosException {
        String sql = SQL_INSERT;
        Connection conn = null;
        PreparedStatement pstmt = null;

        if (!stockInsuficienteEjemplaresPeliculas(prestamo.getCodigoPelicula())) {
            throw new StockInsuficienteException("Ejemplares de pelicula insuficiente");
        }
        if (existePrestamo(prestamo.getIdCliente(), prestamo.getCodigoPelicula())) {
            throw new EntidadDuplicadaException("Se ha hecho un prestamo al ID cliente " + prestamo.getIdCliente()
                    + " y peliculad con ID " + prestamo.getCodigoPelicula());
        }
        if (existePrestamoPorId(prestamo.getIdPrestamo())) {
            throw new EntidadDuplicadaException("El ID prestamo ha sido creado anteriormente");
        }

        try {
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, prestamo.getIdPrestamo());
            pstmt.setInt(2, prestamo.getIdCliente());
            pstmt.setInt(3, prestamo.getCodigoPelicula());
            if (prestamo.getFechaPrestamo() == null)
                throw new ValidacionDatosException("La fecha es requerida");
            pstmt.setTimestamp(4, Timestamp.valueOf(prestamo.getFechaPrestamo()));
            if (prestamo.getFechaDevolucion() != null)
                pstmt.setTimestamp(5, Timestamp.valueOf(prestamo.getFechaDevolucion()));
            else
                pstmt.setNull(5, java.sql.Types.TIMESTAMP);
            pstmt.setString(6, prestamo.getEstadoPrestamo());
            if (descontarEjemplares(prestamo.getCodigoPelicula()))
                pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DataAccessException("Error al crear un prestamo");
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public Prestamo obtenerPorId(Integer id) throws EntidadNoEncontradaException, DataAccessException {
        String sql = SQL_SELECT_BY_ID;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            try (ResultSet rs = pstmt.executeQuery()) {
                return mapResultSetToPrestamo(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al buscar prestamo por ID", e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    private boolean existePrestamoPorId(Integer idPrestamo) throws DataAccessException {
        String sql = SQL_CHECK_EXISTS_PRESTAMO_CODIGO_CLIENTE;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idPrestamo);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error de prestamo existente por ID " + idPrestamo);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public void actualizar(Prestamo prestamo) throws EntidadNoEncontradaException, DataAccessException {
        String sql = SQL_UPDATE;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {

            if (!existePrestamoPorId(prestamo.getIdPrestamo())) {
                throw new EntidadNoEncontradaException("No existe el prestamo con ID " + prestamo.getIdPrestamo());
            }

            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, prestamo.getIdCliente());
            pstmt.setInt(2, prestamo.getCodigoPelicula());
            if (prestamo.getFechaPrestamo() == null)
                throw new ValidacionDatosException("La fecha es requerida");
            pstmt.setTimestamp(3, Timestamp.valueOf(prestamo.getFechaPrestamo()));
            if (prestamo.getFechaDevolucion() != null)
                pstmt.setTimestamp(4, Timestamp.valueOf(prestamo.getFechaDevolucion()));
            else
                pstmt.setNull(4, java.sql.Types.TIMESTAMP);
            pstmt.setString(5, prestamo.getEstadoPrestamo());
            pstmt.setInt(6, prestamo.getIdPrestamo());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar Prestamo", e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public void eliminar(Integer idPrestamo) throws EntidadNoEncontradaException, DataAccessException {
        String sql = SQL_DELETE;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {

            if (!existePrestamoPorId(idPrestamo)) {
                throw new EntidadNoEncontradaException("No existe el prestamo con ID " + idPrestamo);
            }
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idPrestamo);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al elimianr prestamo", e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public List<Prestamo> obtenerTodos() throws DataAccessException {
        List<Prestamo> prestamos = new ArrayList<>();
        String sql = SQL_SELECT;
        Connection conn = null;
        try {
            conn = getConexion();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                prestamos.add(mapResultSetToPrestamo(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al obtener la lista de préstamos de la base de datos", e);
        } finally {
            ConexionDB.close(conn);
        }
        return prestamos;
    }

    private boolean existePrestamo(int idCliente, int codigPelicula) throws DataAccessException {
        String sql = SQL_CHECK_EXISTS_CLIENTE_PELICULA_PRESTAMO;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idCliente);
            pstmt.setInt(2, codigPelicula);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error de verificacion de prestamo existente");
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    private boolean stockInsuficienteEjemplaresPeliculas(int codigoPelicula) throws DataAccessException {
        String sql = SQL_CHECK_STOCK_BY_EJEMPLARES;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, codigoPelicula);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al obtener el stock de ejemplares", e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public void devolucionEjemplar(int idPrestamo, int codigoPelicula) throws DataAccessException {

        if (!existePrestamoPorId(idPrestamo)) {
            throw new DataAccessException("No existe el préstamo con ID " + idPrestamo);
        }

        String sql = SQL_UPDATE_DEVOLUCION;

        try (Connection conn = getConexion();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            LocalDateTime fechaActual = LocalDateTime.now();
            char estadoPrestamo = 'I';

            pstmt.setTimestamp(1, Timestamp.valueOf(fechaActual));
            pstmt.setString(2, String.valueOf(estadoPrestamo));
            pstmt.setInt(3, idPrestamo);
            pstmt.setInt(4, codigoPelicula);

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas == 0) {
                throw new DataAccessException("No se actualizó ningún registro. Verifica los IDs.");
            }

        } catch (SQLException e) {
            throw new DataAccessException("Error al devolver un ejemplar", e);
        }
    }

    @Override
    public List<PrestamoClientePelicula> obtenerPrestamoClientePelicula() {
        List<PrestamoClientePelicula> pcp = new ArrayList<>();
        String sql = SQL_SELECT_CLIENT_MOVIE_LOANS_JOIN;
        Connection conn = null;
        try {
            conn = getConexion();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                pcp.add(mapResultSetToPcp(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new DataAccessException("Error al obtener la lista de préstamos de la base de datos", e);
        } finally {
            ConexionDB.close(conn);
        }
        return pcp;
    }

    @Override
    public List<PrestamoClientePelicula> buscarPorClienteOporId(String busqueda) {
        List<PrestamoClientePelicula> pcp = new ArrayList<>();
        String sql = SQL_SELECT_BY_CLIENT_JOIN;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConexion();
            if (HelperInt.tryParseInt(busqueda)) {
                pstmt = conn.prepareStatement(SQL_SELECT_BY_ID_JOIN);
                pstmt.setInt(1, Integer.parseInt(busqueda));

            } else {
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, "%" + busqueda + "%");
            }
            try (ResultSet rs = pstmt.executeQuery();) {
                while (rs.next()) {
                    pcp.add(mapResultSetToPcp(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al buscar el nombre " + busqueda, e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
        return pcp;
    }
}
