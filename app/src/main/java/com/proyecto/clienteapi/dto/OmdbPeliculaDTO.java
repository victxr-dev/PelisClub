package com.proyecto.clienteapi.dto;

/**
 * DTO que representa la respuesta JSON de OMDb.
 * * @autor Joel Delcompare
 */
public class OmdbPeliculaDTO {

    private String titulo;
    private int anio;
    private String clasificacion;
    private int duracion;
    private String genero;
    private String director;
    private String actores;
    private String sinopsis;
    private String urlPoster;
    private String imdbRating;
    private boolean respuestaExitosa;

    // Getters y Setters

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

    public String getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(String clasificacion) {
        this.clasificacion = clasificacion;
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        this.duracion = duracion;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public String getActores() {
        return actores;
    }

    public void setActores(String actores) {
        this.actores = actores;
    }

    public String getSinopsis() {
        return sinopsis;
    }

    public void setSinopsis(String sinopsis) {
        this.sinopsis = sinopsis;
    }

    public String getUrlPoster() {
        return urlPoster;
    }

    public void setUrlPoster(String urlPoster) {
        this.urlPoster = urlPoster;
    }

    public String getImdbRating() {
        return imdbRating;
    }

    public void setImdbRating(String imdbRating) {
        this.imdbRating = imdbRating;
    }

    public boolean esRespuestaExitosa() {
        return respuestaExitosa;
    }

    public void setRespuestaExitosa(boolean respuestaExitosa) {
        this.respuestaExitosa = respuestaExitosa;
    }
}
