package com.n703.api.dto.external;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO para municípios retornados pela API BrasilAPI IBGE.
 * Endpoint: GET https://brasilapi.com.br/api/ibge/municipios/v1/{siglaUF}
 */
public class IbgeMunicipioDTO {

    private String nome;

    @JsonProperty("codigo_ibge")
    private String codigoIbge;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCodigoIbge() { return codigoIbge; }
    public void setCodigoIbge(String codigoIbge) { this.codigoIbge = codigoIbge; }
}
