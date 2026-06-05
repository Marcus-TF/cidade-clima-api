package com.n703.api.service;

import com.n703.api.client.BrasilApiClient;
import com.n703.api.client.OpenMeteoClient;
import com.n703.api.dto.external.CptecCidadeDTO;
import com.n703.api.dto.external.OpenMeteoGeoDTO;
import com.n703.api.dto.external.OpenMeteoGeoResultDTO;
import com.n703.api.dto.external.OpenMeteoWeatherDTO;
import com.n703.api.dto.response.ClimaDadosDTO;
import com.n703.api.dto.response.ClimaResponse;
import com.n703.api.dto.response.UnidadesDTO;
import com.n703.api.exception.CidadeNaoEncontradaException;
import com.n703.api.exception.NomeInvalidoException;
import com.n703.api.exception.ServicoExternoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.time.Instant;

/**
 * Serviço responsável por buscar e combinar dados climáticos e geográficos.
 *
 * Fluxo:
 * 1. Valida o nome da cidade (mínimo 2 caracteres)
 * 2. Busca a cidade via BrasilAPI CPTEC → obtém nome oficial e estado (UF)
 * 3. Busca coordenadas via Open-Meteo Geocoding → latitude e longitude dinâmicas
 * 4. Busca clima via Open-Meteo Forecast → temperatura e condição do tempo
 * 5. Combina e retorna a resposta padronizada
 */
@Service
public class ClimaService {

    private static final Logger log = LoggerFactory.getLogger(ClimaService.class);

    private final BrasilApiClient brasilApiClient;
    private final OpenMeteoClient openMeteoClient;

    public ClimaService(BrasilApiClient brasilApiClient, OpenMeteoClient openMeteoClient) {
        this.brasilApiClient = brasilApiClient;
        this.openMeteoClient = openMeteoClient;
    }

    public ClimaResponse buscarClima(String nomeCidade) {
        // Etapa 1: Validar entrada
        if (nomeCidade == null || nomeCidade.trim().length() < 2) {
            throw new NomeInvalidoException(nomeCidade);
        }

        // Etapa 2: Buscar cidade via BrasilAPI CPTEC
        CptecCidadeDTO[] cidades;
        try {
            log.info("Buscando cidade '{}' na BrasilAPI CPTEC", nomeCidade);
            cidades = brasilApiClient.buscarCidadeCptec(nomeCidade.trim());
        } catch (HttpClientErrorException.NotFound e) {
            throw new CidadeNaoEncontradaException(nomeCidade);
        } catch (ResourceAccessException | HttpClientErrorException e) {
            log.error("Erro ao acessar BrasilAPI CPTEC: {}", e.getMessage());
            throw new ServicoExternoException("CPTEC");
        } catch (Exception e) {
            log.error("Erro inesperado ao acessar BrasilAPI CPTEC: {}", e.getMessage());
            throw new ServicoExternoException("CPTEC");
        }

        if (cidades == null || cidades.length == 0) {
            throw new CidadeNaoEncontradaException(nomeCidade);
        }

        CptecCidadeDTO cidade = cidades[0];
        log.info("Cidade encontrada: {} - {}", cidade.getNome(), cidade.getEstado());

        // Etapa 3: Buscar coordenadas via Open-Meteo Geocoding (dinâmico!)
        OpenMeteoGeoDTO geoResult;
        try {
            log.info("Buscando coordenadas para '{}'", cidade.getNome());
            geoResult = openMeteoClient.buscarCoordenadas(cidade.getNome());
        } catch (Exception e) {
            log.error("Erro ao acessar Open-Meteo Geocoding: {}", e.getMessage());
            throw new ServicoExternoException("OPEN_METEO");
        }

        if (geoResult == null || geoResult.getResults() == null || geoResult.getResults().isEmpty()) {
            throw new CidadeNaoEncontradaException(nomeCidade);
        }

        OpenMeteoGeoResultDTO geoData = geoResult.getResults().get(0);
        log.info("Coordenadas obtidas: lat={}, lon={}", geoData.getLatitude(), geoData.getLongitude());

        // Etapa 4: Buscar dados climáticos via Open-Meteo Forecast
        OpenMeteoWeatherDTO weather;
        try {
            log.info("Buscando clima para lat={}, lon={}", geoData.getLatitude(), geoData.getLongitude());
            weather = openMeteoClient.buscarClima(geoData.getLatitude(), geoData.getLongitude());
        } catch (Exception e) {
            log.error("Erro ao acessar Open-Meteo Forecast: {}", e.getMessage());
            throw new ServicoExternoException("OPEN_METEO");
        }

        if (weather == null || weather.getDaily() == null) {
            throw new ServicoExternoException("OPEN_METEO");
        }

        // Etapa 5: Combinar dados e montar resposta
        double tempMax = weather.getDaily().getTemperature2mMax().get(0);
        double tempMin = weather.getDaily().getTemperature2mMin().get(0);
        int weatherCode = weather.getDaily().getWeathercode().get(0);

        UnidadesDTO unidades = new UnidadesDTO();
        unidades.setTemperatura("°C");

        ClimaDadosDTO climaDados = new ClimaDadosDTO();
        climaDados.setTemperaturaMin(Math.round(tempMin * 10.0) / 10.0);
        climaDados.setTemperaturaMax(Math.round(tempMax * 10.0) / 10.0);
        climaDados.setCondicao(traduzirCodigoClima(weatherCode));
        climaDados.setUnidades(unidades);

        ClimaResponse response = new ClimaResponse();
        response.setNome(cidade.getNome());
        response.setEstado(cidade.getEstado());
        response.setClima(climaDados);
        response.setConsultadoEm(Instant.now().toString());

        return response;
    }

    /**
     * Traduz o código WMO de clima para português.
     * Referência: https://open-meteo.com/en/docs (WMO Weather Codes)
     */
    private String traduzirCodigoClima(int code) {
        if (code == 0)                    return "Céu limpo";
        if (code == 1)                    return "Principalmente limpo";
        if (code == 2)                    return "Parcialmente nublado";
        if (code == 3)                    return "Nublado";
        if (code == 45 || code == 48)     return "Névoa";
        if (code >= 51 && code <= 55)     return "Garoa";
        if (code >= 56 && code <= 57)     return "Garoa com geada";
        if (code >= 61 && code <= 65)     return "Chuva";
        if (code >= 66 && code <= 67)     return "Chuva com geada";
        if (code >= 71 && code <= 75)     return "Neve";
        if (code == 77)                   return "Grãos de neve";
        if (code >= 80 && code <= 82)     return "Pancadas de chuva";
        if (code >= 85 && code <= 86)     return "Pancadas de neve";
        if (code == 95)                   return "Trovoada";
        if (code == 96 || code == 99)     return "Trovoada com granizo";
        return "Condição não identificada";
    }
}
