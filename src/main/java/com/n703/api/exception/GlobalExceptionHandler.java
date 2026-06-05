package com.n703.api.exception;

import com.n703.api.dto.response.ErroResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Handler global de exceções.
 * Transforma exceções de negócio em respostas HTTP padronizadas.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CidadeNaoEncontradaException.class)
    public ResponseEntity<ErroResponse> handleCidadeNaoEncontrada(CidadeNaoEncontradaException ex) {
        ErroResponse erro = new ErroResponse();
        erro.setCodigo("CIDADE_NAO_ENCONTRADA");
        erro.setMensagem("Nenhuma cidade encontrada com o nome informado");
        erro.setNomeInformado(ex.getNome());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(NomeInvalidoException.class)
    public ResponseEntity<ErroResponse> handleNomeInvalido(NomeInvalidoException ex) {
        ErroResponse erro = new ErroResponse();
        erro.setCodigo("NOME_INVALIDO");
        erro.setMensagem("O nome da cidade deve conter pelo menos 2 caracteres");
        erro.setNomeInformado(ex.getNome());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(ServicoExternoException.class)
    public ResponseEntity<ErroResponse> handleServicoExterno(ServicoExternoException ex) {
        ErroResponse erro = new ErroResponse();
        erro.setCodigo("SERVICO_EXTERNO_INDISPONIVEL");
        erro.setMensagem("Não foi possível obter dados do serviço externo. Tente novamente em alguns instantes");
        erro.setServico(ex.getServico());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(erro);
    }

    @ExceptionHandler(UfNaoEncontradaException.class)
    public ResponseEntity<ErroResponse> handleUfNaoEncontrada(UfNaoEncontradaException ex) {
        ErroResponse erro = new ErroResponse();
        erro.setCodigo("UF_NAO_ENCONTRADA");
        erro.setMensagem("Estado com a sigla informada não foi encontrado");
        erro.setSiglaUfInformada(ex.getSiglaUf());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(SiglaUfInvalidaException.class)
    public ResponseEntity<ErroResponse> handleSiglaUfInvalida(SiglaUfInvalidaException ex) {
        ErroResponse erro = new ErroResponse();
        erro.setCodigo("SIGLA_UF_INVALIDA");
        erro.setMensagem("A sigla do estado deve conter exatamente 2 letras");
        erro.setSiglaUfInformada(ex.getSiglaUf());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }
}
