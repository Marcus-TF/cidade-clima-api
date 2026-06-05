package com.n703.api.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Resposta do endpoint GET /api/v1/cidades/{sigla_uf}
 */
public class CidadesResponse {

    private String uf;

    @JsonProperty("quantidade_retornada")
    private int quantidadeRetornada;

    private List<CidadeItemDTO> cidades;

    @JsonProperty("consultado_em")
    private String consultadoEm;

    public String getUf() { return uf; }
    public void setUf(String uf) { this.uf = uf; }

    public int getQuantidadeRetornada() { return quantidadeRetornada; }
    public void setQuantidadeRetornada(int quantidadeRetornada) { this.quantidadeRetornada = quantidadeRetornada; }

    public List<CidadeItemDTO> getCidades() { return cidades; }
    public void setCidades(List<CidadeItemDTO> cidades) { this.cidades = cidades; }

    public String getConsultadoEm() { return consultadoEm; }
    public void setConsultadoEm(String consultadoEm) { this.consultadoEm = consultadoEm; }
}
