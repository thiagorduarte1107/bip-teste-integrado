package com.example.ejb;

import com.example.ejb.entity.Beneficio;
import com.example.ejb.exception.BeneficioInativoException;
import com.example.ejb.exception.BeneficioNaoEncontradoException;
import com.example.ejb.exception.SaldoInsuficienteException;
import com.example.ejb.exception.ValorInvalidoException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para o BeneficioEjbService.
 * Testa a lógica de negócio e validações da transferência.
 */
@ExtendWith(MockitoExtension.class)
class BeneficioEjbServiceTest {

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private BeneficioEjbService service;

    private Beneficio beneficioOrigem;
    private Beneficio beneficioDestino;

    @BeforeEach
    void setUp() {
        beneficioOrigem = new Beneficio();
        beneficioOrigem.setId(1L);
        beneficioOrigem.setNome("Beneficio A");
        beneficioOrigem.setValor(new BigDecimal("1000.00"));
        beneficioOrigem.setAtivo(true);

        beneficioDestino = new Beneficio();
        beneficioDestino.setId(2L);
        beneficioDestino.setNome("Beneficio B");
        beneficioDestino.setValor(new BigDecimal("500.00"));
        beneficioDestino.setAtivo(true);
    }

    @Test
    void deveRealizarTransferenciaComSucesso() {
        // Arrange
        when(entityManager.find(eq(Beneficio.class), eq(1L), any(LockModeType.class)))
                .thenReturn(beneficioOrigem);
        when(entityManager.find(eq(Beneficio.class), eq(2L), any(LockModeType.class)))
                .thenReturn(beneficioDestino);

        BigDecimal valorTransferencia = new BigDecimal("200.00");

        // Act
        service.transfer(1L, 2L, valorTransferencia);

        // Assert
        assertEquals(new BigDecimal("800.00"), beneficioOrigem.getValor());
        assertEquals(new BigDecimal("700.00"), beneficioDestino.getValor());
        verify(entityManager).merge(beneficioOrigem);
        verify(entityManager).merge(beneficioDestino);
    }

    @Test
    void deveLancarExcecaoQuandoValorNulo() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            service.transfer(1L, 2L, null);
        });
    }

    @Test
    void deveLancarExcecaoQuandoValorZero() {
        // Act & Assert
        assertThrows(ValorInvalidoException.class, () -> {
            service.transfer(1L, 2L, BigDecimal.ZERO);
        });
    }

    @Test
    void deveLancarExcecaoQuandoValorNegativo() {
        // Act & Assert
        assertThrows(ValorInvalidoException.class, () -> {
            service.transfer(1L, 2L, new BigDecimal("-100.00"));
        });
    }

    @Test
    void deveLancarExcecaoQuandoIDsIguais() {
        // Act & Assert
        assertThrows(ValorInvalidoException.class, () -> {
            service.transfer(1L, 1L, new BigDecimal("100.00"));
        });
    }

    @Test
    void deveLancarExcecaoQuandoBeneficioOrigemNaoExiste() {
        // Arrange
        when(entityManager.find(eq(Beneficio.class), eq(1L), any(LockModeType.class)))
                .thenReturn(null);

        // Act & Assert
        assertThrows(BeneficioNaoEncontradoException.class, () -> {
            service.transfer(1L, 2L, new BigDecimal("100.00"));
        });
    }

    @Test
    void deveLancarExcecaoQuandoBeneficioDestinoNaoExiste() {
        // Arrange
        when(entityManager.find(eq(Beneficio.class), eq(1L), any(LockModeType.class)))
                .thenReturn(beneficioOrigem);
        when(entityManager.find(eq(Beneficio.class), eq(2L), any(LockModeType.class)))
                .thenReturn(null);

        // Act & Assert
        assertThrows(BeneficioNaoEncontradoException.class, () -> {
            service.transfer(1L, 2L, new BigDecimal("100.00"));
        });
    }

    @Test
    void deveLancarExcecaoQuandoBeneficioOrigemInativo() {
        // Arrange
        beneficioOrigem.setAtivo(false);
        when(entityManager.find(eq(Beneficio.class), eq(1L), any(LockModeType.class)))
                .thenReturn(beneficioOrigem);
        when(entityManager.find(eq(Beneficio.class), eq(2L), any(LockModeType.class)))
                .thenReturn(beneficioDestino);

        // Act & Assert
        assertThrows(BeneficioInativoException.class, () -> {
            service.transfer(1L, 2L, new BigDecimal("100.00"));
        });
    }

    @Test
    void deveLancarExcecaoQuandoBeneficioDestinoInativo() {
        // Arrange
        beneficioDestino.setAtivo(false);
        when(entityManager.find(eq(Beneficio.class), eq(1L), any(LockModeType.class)))
                .thenReturn(beneficioOrigem);
        when(entityManager.find(eq(Beneficio.class), eq(2L), any(LockModeType.class)))
                .thenReturn(beneficioDestino);

        // Act & Assert
        assertThrows(BeneficioInativoException.class, () -> {
            service.transfer(1L, 2L, new BigDecimal("100.00"));
        });
    }

    @Test
    void deveLancarExcecaoQuandoSaldoInsuficiente() {
        // Arrange
        when(entityManager.find(eq(Beneficio.class), eq(1L), any(LockModeType.class)))
                .thenReturn(beneficioOrigem);
        when(entityManager.find(eq(Beneficio.class), eq(2L), any(LockModeType.class)))
                .thenReturn(beneficioDestino);

        // Act & Assert
        assertThrows(SaldoInsuficienteException.class, () -> {
            service.transfer(1L, 2L, new BigDecimal("1500.00")); // Mais que o saldo
        });
    }

    @Test
    void deveUsarPessimisticLocking() {
        // Arrange
        when(entityManager.find(eq(Beneficio.class), eq(1L), any(LockModeType.class)))
                .thenReturn(beneficioOrigem);
        when(entityManager.find(eq(Beneficio.class), eq(2L), any(LockModeType.class)))
                .thenReturn(beneficioDestino);

        // Act
        service.transfer(1L, 2L, new BigDecimal("100.00"));

        // Assert - Verifica que usou PESSIMISTIC_WRITE
        verify(entityManager).find(Beneficio.class, 1L, LockModeType.PESSIMISTIC_WRITE);
        verify(entityManager).find(Beneficio.class, 2L, LockModeType.PESSIMISTIC_WRITE);
    }

    @Test
    void deveTransferirValorExatoDoSaldo() {
        // Arrange
        when(entityManager.find(eq(Beneficio.class), eq(1L), any(LockModeType.class)))
                .thenReturn(beneficioOrigem);
        when(entityManager.find(eq(Beneficio.class), eq(2L), any(LockModeType.class)))
                .thenReturn(beneficioDestino);

        // Act - Transfere todo o saldo
        service.transfer(1L, 2L, new BigDecimal("1000.00"));

        // Assert
        assertEquals(0, beneficioOrigem.getValor().compareTo(BigDecimal.ZERO));
        assertEquals(0, beneficioDestino.getValor().compareTo(new BigDecimal("1500.00")));
    }
}
