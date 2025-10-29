package com.proyecto.modelo;

/**
 * POJO que representa la entidad Pelicula.
 * Corresponde a la tabla 'Peliculas' de la base de datos.
 * * @autor Joel Delcompare
 */
public class Pelicula {

    private int codigoPelicula;
    private String titulo;
    private int anio;
    private int duracion; // en minutos
    private String clasificacion;
    private String actores;
    private String director;
    private String sinopsis;
    private String genero;
    private int ejemplares; // Requisito para préstamos

    // Constructor vacío
    public Pelicula() {
    }

    public Pelicula(int codigoPelicula, String titulo, int anio, int duracion, String clasificacion, String actores, String director, int ejemplares) {
        this.codigoPelicula = codigoPelicula;
        this.titulo = titulo;
        this.anio = anio;
        this.duracion = duracion;
        this.clasificacion = clasificacion;
        this.actores = actores;
        this.director = director;
        this.ejemplares = ejemplares;
    }

    // Getters y Setters
    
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

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        this.duracion = duracion;
    }

    public String getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(String clasificacion) {
        this.clasificacion = clasificacion;
    }

    public String getActores() {
        return actores;
    }

    public void setActores(String actores) {
        this.actores = actores;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public String getSinopsis() {
        return sinopsis;
    }

    public void setSinopsis(String sinopsis) {
        this.sinopsis = sinopsis;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public int getEjemplares() {
        return ejemplares;
    }

    public void setEjemplares(int ejemplares) {
        this.ejemplares = ejemplares;
    }

    @Override
    public String toString() {
        return "Pelicula{" +
                "codigoPelicula=" + codigoPelicula +
                ", titulo='" + titulo + '\'' +
                ", anio=" + anio +
                '}';
    }
}
