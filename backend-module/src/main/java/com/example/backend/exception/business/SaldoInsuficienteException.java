package com.example.backend.exception.business;

import java.math.BigDecimal;

public class SaldoInsuficienteException extends RuntimeException {
    
    public SaldoInsuficienteException(Long beneficioId, BigDecimal saldoAtual, BigDecimal valorSolicitado) {
        super(String.format("Benefício ID %d possui saldo insuficiente. Saldo atual: %s, Valor solicitado: %s", 
                          beneficioId, saldoAtual, valorSolicitado));
    }
}
