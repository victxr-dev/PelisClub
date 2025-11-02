package com.proyecto.dao.impl;

import com.proyecto.dao.IPeliculaDAO;
import com.proyecto.excepciones.DataAccessException;
import com.proyecto.excepciones.EntidadDuplicadaException;
import com.proyecto.excepciones.EntidadNoEncontradaException;
import com.proyecto.excepciones.IntegridadDatosException;
import com.proyecto.excepciones.ValidacionDatosException;
import com.proyecto.modelo.Pelicula;
import com.proyecto.util.ConexionDB;
import com.proyecto.util.HelperInt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PeliculaDaoImpl implements IPeliculaDAO {

    private static final String SQL_SELECT = "SELECT codigoPelicula, titulo, anio, duracion, clasificacion,actores,director,ejemplares FROM Peliculas";
    private static final String SQL_SELECT_ORDERED = SQL_SELECT + " order by codigoPelicula desc";
    private static final String SQL_SELECT_BY_CODE_PELICULA = SQL_SELECT + " WHERE codigoPelicula = ?";
    private static final String SQL_INSERT = "INSERT INTO Peliculas (codigoPelicula,titulo,anio, duracion, clasificacion,actores,director,ejemplares) VALUES (?,?, ?, ?, ?, ?,?,?)";
    private static final String SQL_UPDATE = "UPDATE Peliculas SET titulo = ?, anio = ?, duracion = ?, clasificacion = ?, actores = ?,director = ?,ejemplares = ? WHERE codigoPelicula = ?";
    private static final String SQL_DELETE = "DELETE FROM Peliculas WHERE codigoPelicula = ?";
    private static final String SQL_CHECK_EXISTS = "SELECT 1 FROM Peliculas WHERE codigoPelicula = ?";
    private static final String SQL_CHECK_EXISTS_CODE_MOVIE_TITLE = "SELECT 1 FROM Peliculas WHERE titulo = ? AND director = ?";
    private static final String SQL_SELECT_BY_TITLE = SQL_SELECT + " WHERE titulo LIKE  ?";
    private static final String SQL_SELECT_BY_TITLE_SUGGESTION = SQL_SELECT + "  WHERE titulo LIKE  ? LIMIT 10";

    private Connection getConexion() {
        try {
            return ConexionDB.getInstancia().getConnection();
        } catch (SQLException e) {
            throw new DataAccessException("Error al obtener la conexion con la base de datos");
        }
    }

    @Override
    public List<Pelicula> buscarPorTitulo(String titulo) throws EntidadNoEncontradaException, DataAccessException {
        List<Pelicula> peliculas = new ArrayList<>();
        String sql = SQL_SELECT_BY_TITLE;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + titulo + "%");
            try (ResultSet rs = pstmt.executeQuery();) {
                while (rs.next()) {
                    peliculas.add(mapResultSetToPelicula(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al buscar el título " + titulo + " de la pelicula ", e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
        return peliculas;
    }

    private Pelicula mapResultSetToPelicula(ResultSet rs) throws SQLException {
        String codigoPeliculaRaw = rs.getString("codigoPelicula");
        int codigoPelicula = Integer.parseInt(codigoPeliculaRaw);
        String titulo = rs.getString("titulo");
        int anio = rs.getInt("anio");
        int duracion = rs.getInt("duracion");
        String clasificacion = rs.getString("clasificacion");
        String actores = rs.getString("actores");
        String director = rs.getString("director");
        int ejemplares = rs.getInt("ejemplares");
        return new Pelicula(codigoPelicula, titulo, anio, duracion, clasificacion, actores, director, ejemplares);
    }

    @Override
    public void crear(Pelicula pelicula) throws EntidadDuplicadaException, DataAccessException {
        String sql = SQL_INSERT;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {

            if (existePorTituloYDirector(pelicula.getTitulo(), pelicula.getDirector())) {
                throw new EntidadDuplicadaException(
                        "La Pelicula " + pelicula.getTitulo() + " ha sido registrada anteriormente");
            }

            if (existePorCodigoPelicula(pelicula.getCodigoPelicula())) {
                throw new EntidadDuplicadaException(
                        "Ya existe una película con registrada con este código de película");
            }

            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, pelicula.getCodigoPelicula());
            pstmt.setString(2, pelicula.getTitulo());
            pstmt.setInt(3, pelicula.getAnio());
            pstmt.setInt(4, pelicula.getDuracion());
            pstmt.setString(5, pelicula.getClasificacion());
            pstmt.setString(6, pelicula.getActores());
            pstmt.setString(7, pelicula.getDirector());
            pstmt.setInt(8, pelicula.getEjemplares());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Error al crear una Pelicula", e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public Pelicula obtenerPorId(Integer codigPelicula) throws EntidadNoEncontradaException, DataAccessException {
        String sql = SQL_SELECT_BY_CODE_PELICULA;
        Connection connection = null;
        PreparedStatement pstmt = null;
        try {
            Connection conexion = getConexion();
            pstmt = conexion.prepareStatement(sql);
            pstmt.setInt(1, codigPelicula);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPelicula(rs);
                } else {
                    throw new EntidadDuplicadaException("Pelicula no encontrada con ID " + codigPelicula);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al verificar la existencia de la Pelicula por ID");
        } finally {
            ConexionDB.close(connection, pstmt);
        }
    }

    @Override
    public void actualizar(Pelicula pelicula) throws EntidadDuplicadaException, DataAccessException {
        String sql = SQL_UPDATE;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {

            if (!existePorCodigoPelicula(pelicula.getCodigoPelicula())) {
                throw new EntidadDuplicadaException("Pelicula no encontrada con ID " + pelicula.getCodigoPelicula());
            }

            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, pelicula.getTitulo());
            pstmt.setInt(2, pelicula.getAnio());
            pstmt.setInt(3, pelicula.getDuracion());
            pstmt.setString(4, pelicula.getClasificacion());
            pstmt.setString(5, pelicula.getActores());
            pstmt.setString(6, pelicula.getDirector());
            pstmt.setInt(7, pelicula.getEjemplares());
            pstmt.setInt(8, pelicula.getCodigoPelicula());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar la pelicula", e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public void eliminar(Integer codigoPelicula)
            throws EntidadNoEncontradaException, DataAccessException, IntegridadDatosException {
        String sql = SQL_DELETE;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {

            if (!existePorCodigoPelicula(codigoPelicula)) {
                throw new EntidadNoEncontradaException("Pelicula no encontrada con ID " + codigoPelicula);
            }

            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, codigoPelicula);
            pstmt.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException se) {
            throw new IntegridadDatosException(
                    "No puede eliminar la pélicula " + codigoPelicula + " tiene registro de préstamos", se);
        } catch (SQLException e) {
            throw new DataAccessException("Error al eliminar la pelicula con ID " + codigoPelicula, e);
        }

        finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public List<Pelicula> obtenerTodos() throws DataAccessException {
        List<Pelicula> peliculas = new ArrayList<>();
        String sql = SQL_SELECT_ORDERED;
        Connection conn = null;
        try {
            conn = getConexion();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                peliculas.add(mapResultSetToPelicula(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al obtener la pelicula");
        } finally {
            ConexionDB.close(conn);
        }
        return peliculas;
    }

    private boolean existePorCodigoPelicula(int codigoPelicula) throws DataAccessException {
        String sql = SQL_CHECK_EXISTS;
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
            throw new DataAccessException("Error al verificar la existencia de la película con ID " + codigoPelicula);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    private boolean existePorTituloYDirector(String titulo, String director) throws DataAccessException {
        String sql = SQL_CHECK_EXISTS_CODE_MOVIE_TITLE;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConexion();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, titulo);
            pstmt.setString(2, director);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al verificar la existencia de la película", e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
    }

    @Override
    public List<Pelicula> buscarSugerenciaPorTitulo(String busqueda)
            throws EntidadNoEncontradaException, DataAccessException {
        List<Pelicula> peliculas = new ArrayList<>();
        String sql = SQL_SELECT_BY_TITLE_SUGGESTION;
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConexion();
            if (HelperInt.tryParseInt(busqueda)) {
                pstmt = conn.prepareStatement(SQL_SELECT_BY_CODE_PELICULA);
                pstmt.setInt(1, Integer.parseInt(busqueda));
            } else {
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, "%" + busqueda + "%");
            }
            try (ResultSet rs = pstmt.executeQuery();) {
                while (rs.next()) {
                    peliculas.add(mapResultSetToPelicula(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al buscar el título " + busqueda + " de la pelicula ", e);
        } finally {
            ConexionDB.close(conn, pstmt);
        }
        return peliculas;
    }
}
