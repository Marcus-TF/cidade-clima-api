package com.n703.api.client;

import com.n703.api.dto.external.OpenMeteoGeoDTO;
import com.n703.api.dto.external.OpenMeteoWeatherDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente para as APIs do Open-Meteo.
 * Consome o endpoint de geocoding (para obter lat/lon dinamicamente)
 * e o endpoint de forecast (para obter dados climáticos).
 *
 * IMPORTANTE: As coordenadas NÃO são fixas no código — são obtidas
 * em tempo de execução a partir do nome da cidade.
 */
@Component
public class OpenMeteoClient {

    private static final String GEO_URL    = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String WEATHER_URL = "https://api.open-meteo.com/v1/forecast";

    private final RestTemplate restTemplate;

    public OpenMeteoClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Busca coordenadas geográficas de uma cidade via Open-Meteo Geocoding API.
     * As coordenadas são resolvidas dinamicamente pelo nome da cidade.
     */
    public OpenMeteoGeoDTO buscarCoordenadas(String nomeCidade) {
        String url = GEO_URL + "?name={name}&count=1&language=pt&format=json&countryCode=BR";
        return restTemplate.getForObject(url, OpenMeteoGeoDTO.class, nomeCidade);
    }

    /**
     * Busca dados climáticos usando as coordenadas obtidas dinamicamente.
     *
     * @param latitude  Latitude da cidade (obtida via geocoding)
     * @param longitude Longitude da cidade (obtida via geocoding)
     */
    public OpenMeteoWeatherDTO buscarClima(double latitude, double longitude) {
        String url = WEATHER_URL
                + "?latitude={lat}&longitude={lon}"
                + "&daily=temperature_2m_max,temperature_2m_min,weathercode"
                + "&timezone=auto&forecast_days=1";
        return restTemplate.getForObject(url, OpenMeteoWeatherDTO.class, latitude, longitude);
    }
}
