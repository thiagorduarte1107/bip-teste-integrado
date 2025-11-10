package com.example.backend.exception.business;

public class ValorInvalidoException extends RuntimeException {
    
    public ValorInvalidoException(String mensagem) {
        super(mensagem);
    }
}
