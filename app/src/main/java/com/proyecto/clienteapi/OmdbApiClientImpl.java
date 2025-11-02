package com.proyecto.clienteapi;

import com.proyecto.clienteapi.dto.OmdbPeliculaDTO;
import com.proyecto.excepciones.ApiClienteException;
import com.proyecto.excepciones.ValidacionDatosException;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

// Dependencia Externa: org.json
// Necesitas añadir la biblioteca org.json (json-java.jar) a tu proyecto.
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Implementación concreta de IOmdbApiClient.
 * Utiliza el HttpClient de Java 11+ para peticiones HTTP
 * y la biblioteca org.json para parsear el JSON.
 * * @autor Joel Delcompare
 */
public class OmdbApiClientImpl implements IOmdbApiClient {

    // --- Configuración ---
    private static final String API_KEY = "4662543f"; // Se deberia cambiar esto de forma seguro, pero por el alcance
                                                      // del proyecto universitario se deja asi
    private static final String BASE_URL = "http://www.omdbapi.com/";
    private final HttpClient httpClient;

    public OmdbApiClientImpl() {
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public OmdbPeliculaDTO buscarPeliculaPorTitulo(String titulo) throws ValidacionDatosException, ApiClienteException {

        // 1. Validar la API Key (¡Importante!), no es ncesario en este caso pero se
        // deja como buena práctica

        if (!API_KEY.equals("4662543f")) {
            throw new ApiClienteException("Error de configuración: La API Key de OMDb no ha sido configurada.");
        }

        try {
            // 2. Construir la URL de forma segura (codificando el título)
            String encodedTitulo = URLEncoder.encode(titulo, StandardCharsets.UTF_8);
            String url = BASE_URL + "?t=" + encodedTitulo + "&apikey=" + API_KEY;

            // 3. Crear y enviar la petición HTTP
            HttpRequest request = HttpRequest.newBuilder()
                    .GET()
                    .uri(URI.create(url))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            // 4. Manejar errores de servidor (ej. 500, 401)
            if (response.statusCode() != 200) {
                throw new ApiClienteException("Error en la API de OMDb. Código de estado: " + response.statusCode());
            }

            // 5. Parsear la respuesta JSON
            return parsearRespuestaJson(response.body());

        } catch (IOException | InterruptedException e) {
            // Error de red o conexión
            Thread.currentThread().interrupt(); // Restablecer la interrupción
            throw new ApiClienteException("Error de red al conectar con OMDb: " + e.getMessage(), e);
        } catch (JSONException e) {
            // Error si el JSON recibido es inválido
            throw new ApiClienteException("Error al parsear la respuesta de OMDb: " + e.getMessage(), e);
        }
    }

    /**
     * Método helper para parsear el string JSON a nuestro DTO.
     */
    private OmdbPeliculaDTO parsearRespuestaJson(String jsonBody) throws JSONException, ValidacionDatosException {

        JSONObject json = new JSONObject(jsonBody);

        // 6. Verificar si OMDb encontró la película
        if (!json.getBoolean("Response")) {
            // OMDb devuelve {"Response":"False","Error":"Movie not found!"}
            String error = json.optString("Error", "Error desconocido de OMDb.");
            error = error.replace("Movie not found!", "Película no encontrada!");
            throw new ValidacionDatosException(error);
        }

        // 7. Mapear el JSON al DTO
        OmdbPeliculaDTO dto = new OmdbPeliculaDTO();

        dto.setRespuestaExitosa(json.getBoolean("Response"));
        dto.setTitulo(json.optString("Title", "N/A"));
        dto.setAnio(parsearAnio(json.optString("Year", "0")));
        dto.setClasificacion(json.optString("Rated", "N/A"));
        dto.setDuracion(parsearDuracion(json.optString("Runtime", "0 min")));
        dto.setGenero(json.optString("Genre", "N/A"));
        dto.setDirector(json.optString("Director", "N/A"));
        dto.setActores(json.optString("Actors", "N/A"));
        dto.setSinopsis(json.optString("Plot", "N/A"));
        dto.setUrlPoster(json.optString("Poster", "N/A"));
        dto.setImdbRating(json.optString("imdbRating", "N/A"));

        return dto;
    }

    /**
     * Helper para convertir "2004" a 2004.
     */
    private int parsearAnio(String anioStr) {
        try {
            // OMDb a veces devuelve rangos (ej. "2005-2010"). Tomamos el primer año.
            if (anioStr.contains("–")) {
                anioStr = anioStr.substring(0, anioStr.indexOf('–'));
            }
            return Integer.parseInt(anioStr);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Helper para convertir "115 min" a 115.
     */
    private int parsearDuracion(String runtimeStr) {
        try {
            // Quita " min" y espacios
            String duracion = runtimeStr.replaceAll("[^\\d]", "").trim();
            if (duracion.isEmpty()) {
                return 0;
            }
            return Integer.parseInt(duracion);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
