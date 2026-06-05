package com.n703.api.controller;

import com.n703.api.dto.response.ClimaResponse;
import com.n703.api.service.ClimaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller do endpoint de dados climáticos.
 * GET /api/v1/clima/{nome_cidade}
 */
@RestController
@RequestMapping("/api/v1")
public class ClimaController {

    private final ClimaService climaService;

    public ClimaController(ClimaService climaService) {
        this.climaService = climaService;
    }

    @GetMapping("/clima/{nome_cidade}")
    public ResponseEntity<ClimaResponse> buscarClima(
            @PathVariable("nome_cidade") String nomeCidade) {
        ClimaResponse response = climaService.buscarClima(nomeCidade);
        return ResponseEntity.ok(response);
    }
}
