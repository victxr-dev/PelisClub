package com.proyecto.modelo;

import java.time.LocalDateTime;

public class PrestamoClientePelicula {
    private int idPrestamo;
    private String cliente;
    private int codigoPelicula;
    private String titulo;
    private LocalDateTime fechaPrestamo;
    private LocalDateTime fechaDevolucion;
    private String estadoPrestamo;

    public PrestamoClientePelicula(int idPrestamo, String cliente, int codigoPelicula, String titulo, LocalDateTime fechaPrestamo, LocalDateTime fechaDevolucion, String estadoPrestamo) {
        this.idPrestamo = idPrestamo;
        this.cliente = cliente;
        this.codigoPelicula = codigoPelicula;
        this.titulo = titulo;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
        this.estadoPrestamo = estadoPrestamo;
    }

    public int getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(int idPrestamo) {
        this.idPrestamo = idPrestamo;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public int getCodigoPelicula() {
        return codigoPelicula;
    }

    public void setCodigoPelicula(int codigoPelicula) {
        this.codigoPelicula = codigoPelicula;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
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
}
