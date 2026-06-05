package com.n703.api.service;

import com.n703.api.client.BrasilApiClient;
import com.n703.api.dto.external.IbgeMunicipioDTO;
import com.n703.api.dto.response.CidadeItemDTO;
import com.n703.api.dto.response.CidadesResponse;
import com.n703.api.exception.ServicoExternoException;
import com.n703.api.exception.SiglaUfInvalidaException;
import com.n703.api.exception.UfNaoEncontradaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço responsável por listar municípios de um estado brasileiro via IBGE.
 */
@Service
public class CidadesService {

    private static final Logger log = LoggerFactory.getLogger(CidadesService.class);

    private final BrasilApiClient brasilApiClient;

    public CidadesService(BrasilApiClient brasilApiClient) {
        this.brasilApiClient = brasilApiClient;
    }

    public CidadesResponse buscarCidades(String siglaUf, int limite) {
        // Etapa 1: Validar sigla UF (exatamente 2 letras)
        if (siglaUf == null || siglaUf.length() != 2 || !siglaUf.matches("[a-zA-Z]{2}")) {
            throw new SiglaUfInvalidaException(siglaUf);
        }

        // Garantir que limite esteja dentro dos limites permitidos (1-100)
        int limiteValido = Math.min(Math.max(limite, 1), 100);
        String siglaUfUpper = siglaUf.toUpperCase();

        // Etapa 2: Buscar municípios via BrasilAPI IBGE
        IbgeMunicipioDTO[] municipios;
        try {
            log.info("Buscando municípios do estado '{}'", siglaUfUpper);
            municipios = brasilApiClient.buscarMunicipios(siglaUfUpper);
        } catch (HttpClientErrorException.NotFound e) {
            throw new UfNaoEncontradaException(siglaUf);
        } catch (ResourceAccessException | HttpClientErrorException e) {
            log.error("Erro ao acessar BrasilAPI IBGE: {}", e.getMessage());
            throw new ServicoExternoException("IBGE");
        } catch (Exception e) {
            log.error("Erro inesperado ao acessar BrasilAPI IBGE: {}", e.getMessage());
            throw new ServicoExternoException("IBGE");
        }

        if (municipios == null || municipios.length == 0) {
            throw new UfNaoEncontradaException(siglaUf);
        }

        // Etapa 3: Aplicar limite e mapear para resposta
        List<CidadeItemDTO> cidades = Arrays.stream(municipios)
                .limit(limiteValido)
                .map(m -> new CidadeItemDTO(m.getNome()))
                .collect(Collectors.toList());

        CidadesResponse response = new CidadesResponse();
        response.setUf(siglaUfUpper);
        response.setQuantidadeRetornada(cidades.size());
        response.setCidades(cidades);
        response.setConsultadoEm(Instant.now().toString());

        log.info("Retornando {} municípios do estado '{}'", cidades.size(), siglaUfUpper);
        return response;
    }
}
