package com.n703.api.exception;

public class NomeInvalidoException extends RuntimeException {

    private final String nome;

    public NomeInvalidoException(String nome) {
        super("Nome inválido: " + nome);
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}
