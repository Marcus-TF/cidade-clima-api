package com.n703.api.dto.external;

import java.util.List;

/**
 * DTO para a resposta da API de Geocoding do Open-Meteo.
 * Endpoint: GET https://geocoding-api.open-meteo.com/v1/search
 */
public class OpenMeteoGeoDTO {

    private List<OpenMeteoGeoResultDTO> results;

    public List<OpenMeteoGeoResultDTO> getResults() { return results; }
    public void setResults(List<OpenMeteoGeoResultDTO> results) { this.results = results; }
}
