package com.example.ejb;

import com.example.ejb.entity.Beneficio;
import com.example.ejb.exception.BeneficioInativoException;
import com.example.ejb.exception.BeneficioNaoEncontradoException;
import com.example.ejb.exception.SaldoInsuficienteException;
import com.example.ejb.exception.ValorInvalidoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.Objects;

@Service
@Transactional
public class BeneficioEjbService {

    private static final Logger log = LoggerFactory.getLogger(BeneficioEjbService.class);

    @PersistenceContext
    private EntityManager em;

    /**
     * Realiza transferência de valor entre dois benefícios.
     * Utiliza PESSIMISTIC_WRITE para evitar race conditions e lost updates.
     * O campo @Version na entidade fornece optimistic locking adicional.
     * 
     * @param fromId ID do benefício de origem
     * @param toId ID do benefício de destino
     * @param amount Valor a ser transferido
     * @throws ValorInvalidoException se os parâmetros forem inválidos
     * @throws BeneficioNaoEncontradoException se algum benefício não existir
     * @throws BeneficioInativoException se algum benefício estiver inativo
     * @throws SaldoInsuficienteException se o saldo for insuficiente
     */
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        log.info("Iniciando transferência: {} -> {}, valor: {}", fromId, toId, amount);
        
        // Validação de parâmetros
        validarParametrosTransferencia(fromId, toId, amount);
        
        // Busca com lock pessimista para evitar race conditions
        Beneficio from = buscarComLock(fromId);
        Beneficio to = buscarComLock(toId);
        
        // Validações de negócio
        validarBeneficioAtivo(from);
        validarBeneficioAtivo(to);
        validarSaldoSuficiente(from, amount);
        
        // Executa transferência
        BigDecimal saldoAnteriorFrom = from.getValor();
        BigDecimal saldoAnteriorTo = to.getValor();
        
        from.setValor(from.getValor().subtract(amount));
        to.setValor(to.getValor().add(amount));
        
        em.merge(from);
        em.merge(to);
        
        // Força flush para garantir constraints do banco
        em.flush();
        
        log.info("Transferência concluída com sucesso. Benefício {}: {} -> {}, Benefício {}: {} -> {}", 
                fromId, saldoAnteriorFrom, from.getValor(), 
                toId, saldoAnteriorTo, to.getValor());
    }
    
    private void validarParametrosTransferencia(Long fromId, Long toId, BigDecimal amount) {
        Objects.requireNonNull(fromId, "ID de origem não pode ser nulo");
        Objects.requireNonNull(toId, "ID de destino não pode ser nulo");
        Objects.requireNonNull(amount, "Valor da transferência não pode ser nulo");
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValorInvalidoException("Valor da transferência deve ser positivo");
        }
        
        if (fromId.equals(toId)) {
            throw new ValorInvalidoException("Benefício de origem e destino devem ser diferentes");
        }
    }
    
    private Beneficio buscarComLock(Long id) {
        Beneficio beneficio = em.find(Beneficio.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (beneficio == null) {
            throw new BeneficioNaoEncontradoException(id);
        }
        return beneficio;
    }
    
    private void validarBeneficioAtivo(Beneficio beneficio) {
        if (!beneficio.getAtivo()) {
            throw new BeneficioInativoException(beneficio.getId());
        }
    }
    
    private void validarSaldoSuficiente(Beneficio beneficio, BigDecimal valor) {
        if (beneficio.getValor().compareTo(valor) < 0) {
            throw new SaldoInsuficienteException(
                beneficio.getId(), 
                beneficio.getValor(), 
                valor
            );
        }
    }
}
