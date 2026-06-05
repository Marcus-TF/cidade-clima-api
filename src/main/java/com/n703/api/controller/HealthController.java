package com.n703.api.controller;

import com.n703.api.dto.response.HealthResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;

/**
 * Controller do endpoint de Health Check.
 * GET /api/v1/health
 */
@RestController
@RequestMapping("/api/v1")
public class HealthController {

    private final RestTemplate restTemplate;

    public HealthController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        HealthResponse response = new HealthResponse();
        response.setVersao("1.0.0");
        response.setTimestamp(Instant.now().toString());

        try {
            // Verifica a disponibilidade das APIs externas com requisições rápidas de cabeçalho
            restTemplate.getForEntity("https://brasilapi.com.br/api/cptec/v1/cidade/Fortaleza", String.class);
            restTemplate.getForEntity("https://geocoding-api.open-meteo.com/v1/search?name=Fortaleza&count=1", String.class);
            
            response.setStatus("healthy");
        } catch (Exception e) {
            response.setStatus("degraded");
            response.setMotivo("Serviço externo indisponível");
        }

        return ResponseEntity.ok(response);
    }
}

