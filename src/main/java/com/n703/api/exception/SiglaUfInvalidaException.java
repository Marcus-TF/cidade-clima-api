package com.n703.api.exception;

public class SiglaUfInvalidaException extends RuntimeException {

    private final String siglaUf;

    public SiglaUfInvalidaException(String siglaUf) {
        super("Sigla UF inválida: " + siglaUf);
        this.siglaUf = siglaUf;
    }

    public String getSiglaUf() {
        return siglaUf;
    }
}
