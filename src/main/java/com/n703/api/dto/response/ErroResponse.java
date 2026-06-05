package com.n703.api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO padrão para respostas de erro.
 * Campos opcionais são omitidos quando nulos.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErroResponse {

    private boolean erro = true;
    private String codigo;
    private String mensagem;

    @JsonProperty("nome_informado")
    private String nomeInformado;

    private String servico;

    @JsonProperty("sigla_uf_informada")
    private String siglaUfInformada;

    public boolean isErro() { return erro; }
    public void setErro(boolean erro) { this.erro = erro; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public String getNomeInformado() { return nomeInformado; }
    public void setNomeInformado(String nomeInformado) { this.nomeInformado = nomeInformado; }

    public String getServico() { return servico; }
    public void setServico(String servico) { this.servico = servico; }

    public String getSiglaUfInformada() { return siglaUfInformada; }
    public void setSiglaUfInformada(String siglaUfInformada) { this.siglaUfInformada = siglaUfInformada; }
}
