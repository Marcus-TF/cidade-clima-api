package com.n703.api.controller;

import com.n703.api.dto.response.CidadesResponse;
import com.n703.api.service.CidadesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller do endpoint de listagem de cidades por estado.
 * GET /api/v1/cidades/{sigla_uf}?limite=10
 */
@RestController
@RequestMapping("/api/v1")
public class CidadesController {

    private final CidadesService cidadesService;

    public CidadesController(CidadesService cidadesService) {
        this.cidadesService = cidadesService;
    }

    @GetMapping("/cidades/{sigla_uf}")
    public ResponseEntity<CidadesResponse> buscarCidades(
            @PathVariable("sigla_uf") String siglaUf,
            @RequestParam(value = "limite", defaultValue = "10") int limite) {
        CidadesResponse response = cidadesService.buscarCidades(siglaUf, limite);
        return ResponseEntity.ok(response);
    }
}
