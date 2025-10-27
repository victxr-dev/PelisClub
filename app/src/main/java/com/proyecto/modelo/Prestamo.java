package com.proyecto.modelo;

import java.time.LocalDateTime;

/**
 * POJO que representa la entidad Prestamo.
 * Corresponde a la tabla 'Prestamos' de la base de datos.
 * * @autor Joel Delcompare
 */
public class Prestamo {

    private int idPrestamo;
    private int idCliente; // Clave foránea a Cliente
    private int codigoPelicula; // Clave foránea a Pelicula
    private LocalDateTime fechaPrestamo;
    private LocalDateTime fechaDevolucion;
    private String estadoPrestamo; // "A" (Activo), "I" (Inactivo)

    // Constructor vacío
    public Prestamo() {
    }

    public Prestamo(int idPrestamo, int idCliente, int codigoPelicula, LocalDateTime fechaPrestamo, LocalDateTime fechaDevolucion, String estadoPrestamo) {
        this.idPrestamo = idPrestamo;
        this.idCliente = idCliente;
        this.codigoPelicula = codigoPelicula;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
        this.estadoPrestamo = estadoPrestamo;
    }

    // Getters y Setters

    public int getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(int idPrestamo) {
        this.idPrestamo = idPrestamo;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getCodigoPelicula() {
        return codigoPelicula;
    }

    public void setCodigoPelicula(int codigoPelicula) {
        this.codigoPelicula = codigoPelicula;
    }

    public LocalDateTime getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(LocalDateTime fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }

    public LocalDateTime getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDateTime fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public String getEstadoPrestamo() {
        return estadoPrestamo;
    }

    public void setEstadoPrestamo(String estadoPrestamo) {
        this.estadoPrestamo = estadoPrestamo;
    }
    
    @Override
    public String toString() {
        return "Prestamo{" +
                "idPrestamo=" + idPrestamo +
                ", idCliente=" + idCliente +
                ", codigoPelicula=" + codigoPelicula +
                ", estadoPrestamo='" + estadoPrestamo + '\'' +
                '}';
    }
}
