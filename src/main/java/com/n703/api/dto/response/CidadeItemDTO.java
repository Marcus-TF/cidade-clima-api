package com.n703.api.dto.response;

/**
 * Item de cidade na lista de cidades por estado.
 */
public class CidadeItemDTO {

    private String nome;

    public CidadeItemDTO() {}

    public CidadeItemDTO(String nome) {
        this.nome = nome;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
}
