package com.example.backend.exception.business;

public class BeneficioInativoException extends RuntimeException {
    
    public BeneficioInativoException(Long beneficioId) {
        super(String.format("Benefício ID %d está inativo e não pode ser usado em transferências", beneficioId));
    }
}
