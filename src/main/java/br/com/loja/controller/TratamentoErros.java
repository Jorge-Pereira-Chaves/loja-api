package br.com.loja.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TratamentoErros {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail dadosInvalidos(MethodArgumentNotValidException ex) {
        var erro = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Confira os campos da requisição.");
        erro.setProperty("campos", ex.getBindingResult().getFieldErrors().stream()
                .map(campo -> new CampoInvalido(campo.getField(), campo.getDefaultMessage()))
                .toList());
        return erro;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflitoDeDados() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "A operação conflita com dados já cadastrados.");
    }

    private record CampoInvalido(String campo, String mensagem) {}
}
