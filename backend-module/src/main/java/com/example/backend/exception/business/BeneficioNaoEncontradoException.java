package com.example.backend.exception.business;

public class BeneficioNaoEncontradoException extends RuntimeException {
    
    public BeneficioNaoEncontradoException(Long beneficioId) {
        super(String.format("Benefício com ID %d não foi encontrado", beneficioId));
    }
}
