package com.proyecto.util;

import com.proyecto.excepciones.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase que gestiona la conexión a la base de datos MySQL.
 * Utiliza el patrón Singleton para asegurar una única instancia
 * y gestionar el driver de la BD de forma centralizada.
 * * @autor Joel Delcompare
 */
public class ConexionDB {
    private static final Properties properties = new Properties();
    private static final String PROPERTIES_FILE = "config.properties";

    // Carga las propiedades UNA SOLA VEZ al iniciar la clase
    static {
        try (InputStream input = ConexionDB.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                // Si el archivo no se encuentra, es un error fatal.
                throw new DataAccessException(
                        "No se pudo encontrar el archivo " + PROPERTIES_FILE + " en el classpath.");
            }
            // Cargar el archivo de propiedades
            properties.load(input);
        } catch (IOException | DataAccessException e) {
            // Si hay un error de I/O, es un error fatal.
            ExceptionInInitializerError eie = new ExceptionInInitializerError(
                    "Error fatal al cargar la configuración de la BD: " + e.getMessage());
            // Adjuntamos la causa (la excepción original 'e') manualmente
            eie.initCause(e);
            throw eie;

        }
    }

    // --- Implementación del Singleton ---

    // Instancia única (volatile para thread-safety)
    private static volatile ConexionDB instancia;

    /**
     * Constructor privado para prevenir instanciación externa.
     * Carga el driver de la base de datos.
     */
    private ConexionDB() {
        try {
            // Cargar el driver de MySQL
            Class.forName(properties.getProperty("db.driver"));
        } catch (ClassNotFoundException e) {
            // Error fatal: el driver no está en el classpath.
            // Lanzamos una RuntimeException para detener la app.
            throw new DataAccessException("Error fatal: No se encontró el driver JDBC de MySQL.", e);
        }
    }

    /**
     * Obtiene la instancia única de la clase (Patrón Singleton).
     * 
     * @return La instancia de ConexionDB.
     */
    public static synchronized ConexionDB getInstancia() {
        if (instancia == null) {
            instancia = new ConexionDB();
        }
        return instancia;
    }

    // --- Métodos de Gestión de Conexión ---

    /**
     * Establece y devuelve una nueva conexión con la base de datos.
     * 
     * @return Un objeto Connection.
     * @throws SQLException Si ocurre un error al conectar.
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(properties.getProperty("db.url"), properties.getProperty("db.user"),
                properties.getProperty("db.password"));
    }

    // --- Métodos de Cierre de Recursos ---
    // (Helpers para evitar código repetitivo en los DAOs)

    /**
     * Cierra un Connection.
     * 
     * @param conn La conexión a cerrar.
     */
    public static void close(Connection conn) {
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            // No podemos hacer mucho aquí, solo registrar el error
            System.err.println("Error al cerrar Connection: " + e.getMessage());
        }
    }

    /**
     * Cierra un Connection y un PreparedStatement.
     * 
     * @param conn La conexión a cerrar.
     * @param stmt El PreparedStatement a cerrar.
     */
    public static void close(Connection conn, PreparedStatement stmt) {
        try {
            if (stmt != null) {
                stmt.close();
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar PreparedStatement: " + e.getMessage());
        }
        close(conn);
    }

    /**
     * Cierra un Connection, PreparedStatement y ResultSet.
     * 
     * @param conn La conexión a cerrar.
     * @param stmt El PreparedStatement a cerrar.
     * @param rs   El ResultSet a cerrar.
     */
    public static void close(Connection conn, PreparedStatement stmt, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar ResultSet: " + e.getMessage());
        }
        close(conn, stmt);
    }
}
