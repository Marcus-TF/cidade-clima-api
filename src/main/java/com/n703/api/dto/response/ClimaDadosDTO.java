package com.n703.api.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Dados climáticos da cidade.
 */
public class ClimaDadosDTO {

    @JsonProperty("temperatura_min")
    private double temperaturaMin;

    @JsonProperty("temperatura_max")
    private double temperaturaMax;

    private String condicao;

    private UnidadesDTO unidades;

    public double getTemperaturaMin() { return temperaturaMin; }
    public void setTemperaturaMin(double temperaturaMin) { this.temperaturaMin = temperaturaMin; }

    public double getTemperaturaMax() { return temperaturaMax; }
    public void setTemperaturaMax(double temperaturaMax) { this.temperaturaMax = temperaturaMax; }

    public String getCondicao() { return condicao; }
    public void setCondicao(String condicao) { this.condicao = condicao; }

    public UnidadesDTO getUnidades() { return unidades; }
    public void setUnidades(UnidadesDTO unidades) { this.unidades = unidades; }
}
