package com.example.ejb.exception;

public class SaldoInsuficienteException extends RuntimeException {
    
    public SaldoInsuficienteException(Long beneficioId, java.math.BigDecimal saldoAtual, java.math.BigDecimal valorSolicitado) {
        super(String.format("Benefício ID %d possui saldo insuficiente. Saldo atual: %s, Valor solicitado: %s", 
                          beneficioId, saldoAtual, valorSolicitado));
    }
}
