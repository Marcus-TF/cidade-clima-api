package com.n703.api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * DTO de resposta do Health Check.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HealthResponse {

    private String status;
    private String versao;
    private String timestamp;
    private String motivo;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getVersao() { return versao; }
    public void setVersao(String versao) { this.versao = versao; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}
