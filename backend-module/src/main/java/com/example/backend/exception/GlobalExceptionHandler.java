package com.example.backend.exception;

import com.example.backend.dto.ErrorResponse;
import com.example.backend.exception.business.*;
import com.example.ejb.exception.*;
import jakarta.persistence.OptimisticLockException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    // Handlers para exceções do Backend Module
    @ExceptionHandler(com.example.backend.exception.business.BeneficioNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleBackendBeneficioNaoEncontrado(
            com.example.backend.exception.business.BeneficioNaoEncontradoException ex) {
        ErrorResponse error = new ErrorResponse(
            "BENEFICIO_NAO_ENCONTRADO",
            ex.getMessage(),
            HttpStatus.NOT_FOUND.value()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    // Handlers para exceções do EJB Module
    @ExceptionHandler(com.example.ejb.exception.ValorInvalidoException.class)
    public ResponseEntity<ErrorResponse> handleEjbValorInvalido(com.example.ejb.exception.ValorInvalidoException ex) {
        ErrorResponse error = new ErrorResponse(
            "VALOR_INVALIDO",
            ex.getMessage(),
            HttpStatus.BAD_REQUEST.value()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(com.example.ejb.exception.SaldoInsuficienteException.class)
    public ResponseEntity<ErrorResponse> handleEjbSaldoInsuficiente(com.example.ejb.exception.SaldoInsuficienteException ex) {
        ErrorResponse error = new ErrorResponse(
            "SALDO_INSUFICIENTE",
            ex.getMessage(),
            HttpStatus.BAD_REQUEST.value()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(com.example.ejb.exception.BeneficioNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleEjbBeneficioNaoEncontrado(com.example.ejb.exception.BeneficioNaoEncontradoException ex) {
        ErrorResponse error = new ErrorResponse(
            "BENEFICIO_NAO_ENCONTRADO",
            ex.getMessage(),
            HttpStatus.NOT_FOUND.value()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    @ExceptionHandler(com.example.ejb.exception.BeneficioInativoException.class)
    public ResponseEntity<ErrorResponse> handleEjbBeneficioInativo(com.example.ejb.exception.BeneficioInativoException ex) {
        ErrorResponse error = new ErrorResponse(
            "BENEFICIO_INATIVO",
            ex.getMessage(),
            HttpStatus.BAD_REQUEST.value()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(OptimisticLockException.class)
    public ResponseEntity<ErrorResponse> handleOptimisticLock(OptimisticLockException ex) {
        ErrorResponse error = new ErrorResponse(
            "CONCURRENT_UPDATE",
            "O registro foi modificado por outro usuário. Por favor, recarregue e tente novamente.",
            HttpStatus.CONFLICT.value()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        ErrorResponse error = new ErrorResponse(
            "INTERNAL_SERVER_ERROR",
            "Ocorreu um erro inesperado: " + ex.getMessage(),
            HttpStatus.INTERNAL_SERVER_ERROR.value()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
