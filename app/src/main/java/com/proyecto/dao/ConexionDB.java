package com.proyecto.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static ConexionDB instancia;

    private Connection conexion;

    public ConexionDB(){

    }

    public static ConexionDB getInstance(){
        if(instancia == null){
            instancia = new ConexionDB();
        }
        return instancia;
    }

    public Connection getConexion() throws SQLException {
        if(conexion == null ||  conexion.isClosed()){
                conexion = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/peliculas",
                        "mysql_victor",
                        "admin.victor"
                );
        }
        return conexion;
    }
}
