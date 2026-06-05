package com.n703.api.exception;

public class CidadeNaoEncontradaException extends RuntimeException {

    private final String nome;

    public CidadeNaoEncontradaException(String nome) {
        super("Cidade não encontrada: " + nome);
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}
