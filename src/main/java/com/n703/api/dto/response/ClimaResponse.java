package com.n703.api.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Resposta do endpoint GET /api/v1/clima/{nome_cidade}
 */
public class ClimaResponse {

    private String nome;
    private String estado;
    private ClimaDadosDTO clima;

    @JsonProperty("consultado_em")
    private String consultadoEm;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public ClimaDadosDTO getClima() { return clima; }
    public void setClima(ClimaDadosDTO clima) { this.clima = clima; }

    public String getConsultadoEm() { return consultadoEm; }
    public void setConsultadoEm(String consultadoEm) { this.consultadoEm = consultadoEm; }
}
