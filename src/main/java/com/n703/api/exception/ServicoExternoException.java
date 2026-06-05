package com.n703.api.exception;

public class ServicoExternoException extends RuntimeException {

    private final String servico;

    public ServicoExternoException(String servico) {
        super("Serviço externo indisponível: " + servico);
        this.servico = servico;
    }

    public String getServico() {
        return servico;
    }
}
