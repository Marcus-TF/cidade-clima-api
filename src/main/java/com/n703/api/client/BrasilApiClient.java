package com.n703.api.client;

import com.n703.api.dto.external.CptecCidadeDTO;
import com.n703.api.dto.external.IbgeMunicipioDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente para a BrasilAPI.
 * Consome endpoints de CPTEC (clima) e IBGE (municípios).
 */
@Component
public class BrasilApiClient {

    private static final String BASE_URL = "https://brasilapi.com.br/api";

    private final RestTemplate restTemplate;

    public BrasilApiClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Busca cidades pelo nome via CPTEC/INPE.
     * Retorna array com id, nome e estado da cidade.
     */
    public CptecCidadeDTO[] buscarCidadeCptec(String nomeCidade) {
        String url = BASE_URL + "/cptec/v1/cidade/{nome}";
        return restTemplate.getForObject(url, CptecCidadeDTO[].class, nomeCidade);
    }

    /**
     * Lista municípios de um estado via IBGE.
     *
     * @param siglaUf Sigla do estado em maiúsculas (ex: "CE")
     */
    public IbgeMunicipioDTO[] buscarMunicipios(String siglaUf) {
        String url = BASE_URL + "/ibge/municipios/v1/{uf}";
        return restTemplate.getForObject(url, IbgeMunicipioDTO[].class, siglaUf);
    }
}
