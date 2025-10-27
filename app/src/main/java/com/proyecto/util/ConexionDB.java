package com.proyecto.util;

import com.proyecto.excepciones.DataAccessException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Clase que gestiona la conexión a la base de datos MySQL.
 * Utiliza el patrón Singleton para asegurar una única instancia
 * y gestionar el driver de la BD de forma centralizada.
 * * @autor Joel Delcompare
 */
public class ConexionDB {

    // --- Configuración de la Conexión ---
    // (Ajustar estos valores según configuración local)
    private static final String DB_URL = "jdbc:mysql://localhost:3306/PeliClub?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "mysql_victor"; //root
    private static final String DB_PASS = "admin.victor"; //claveuser1124
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver"; //com.mysql.cj.jdbc.Driver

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
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException e) {
            // Error fatal: el driver no está en el classpath.
            // Lanzamos una RuntimeException para detener la app.
            throw new DataAccessException("Error fatal: No se encontró el driver JDBC de MySQL.", e);
        }
    }

    /**
     * Obtiene la instancia única de la clase (Patrón Singleton).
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
     * @return Un objeto Connection.
     * @throws SQLException Si ocurre un error al conectar.
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // --- Métodos de Cierre de Recursos ---
    // (Helpers para evitar código repetitivo en los DAOs)

    /**
     * Cierra un Connection.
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
     * @param conn La conexión a cerrar.
     * @param stmt El PreparedStatement a cerrar.
     * @param rs El ResultSet a cerrar.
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
