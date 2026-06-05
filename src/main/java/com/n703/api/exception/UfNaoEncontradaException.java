package com.n703.api.exception;

public class UfNaoEncontradaException extends RuntimeException {

    private final String siglaUf;

    public UfNaoEncontradaException(String siglaUf) {
        super("UF não encontrada: " + siglaUf);
        this.siglaUf = siglaUf;
    }

    public String getSiglaUf() {
        return siglaUf;
    }
}
