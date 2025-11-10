package com.example.backend.service;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.mapper.BeneficioMapper;
import com.example.backend.repository.BeneficioRepository;
import com.example.backend.exception.business.BeneficioNaoEncontradoException;
import com.example.ejb.entity.Beneficio;
import com.example.ejb.BeneficioEjbService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BeneficioService - Testes Unitários")
class BeneficioServiceTest {
    
    @Mock
    private BeneficioRepository repository;
    
    @Mock
    private BeneficioMapper mapper;
    
    @Mock
    private BeneficioEjbService ejbService;
    
    @InjectMocks
    private BeneficioService service;
    
    private Beneficio beneficio;
    private BeneficioDTO beneficioDTO;
    
    @BeforeEach
    void setUp() {
        beneficio = new Beneficio("Beneficio A", "Descrição A", new BigDecimal("1000.00"), true);
        beneficio.setId(1L);
        
        beneficioDTO = new BeneficioDTO(
            1L, 
            "Beneficio A", 
            "Descrição A", 
            new BigDecimal("1000.00"), 
            true, 
            0L
        );
    }
    
    @Test
    @DisplayName("Deve listar todos os benefícios")
    void deveListarTodosBeneficios() {
        // Arrange
        List<Beneficio> beneficios = Arrays.asList(beneficio);
        when(repository.findAll()).thenReturn(beneficios);
        when(mapper.toDTO(any(Beneficio.class))).thenReturn(beneficioDTO);
        
        // Act
        List<BeneficioDTO> result = service.findAll();
        
        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).hasSize(1);
        verify(repository, times(1)).findAll();
    }
    
    @Test
    @DisplayName("Deve buscar benefício por ID")
    void deveBuscarBeneficioPorId() {
        // Arrange
        when(repository.findById(1L)).thenReturn(Optional.of(beneficio));
        when(mapper.toDTO(beneficio)).thenReturn(beneficioDTO);
        
        // Act
        BeneficioDTO result = service.findById(1L);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNome()).isEqualTo("Beneficio A");
        verify(repository, times(1)).findById(1L);
    }
    
    @Test
    @DisplayName("Deve lançar exceção ao buscar benefício inexistente")
    void deveLancarExcecaoAoBuscarBeneficioInexistente() {
        // Arrange
        when(repository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThatThrownBy(() -> service.findById(999L))
            .isInstanceOf(BeneficioNaoEncontradoException.class)
            .hasMessageContaining("999");
        
        verify(repository, times(1)).findById(999L);
    }
    
    @Test
    @DisplayName("Deve criar novo benefício")
    void deveCriarNovoBeneficio() {
        // Arrange
        BeneficioDTO novoDTO = new BeneficioDTO(
            null, "Novo", "Desc", new BigDecimal("500.00"), true, null
        );
        
        when(mapper.toEntity(novoDTO)).thenReturn(beneficio);
        when(repository.save(any(Beneficio.class))).thenReturn(beneficio);
        when(mapper.toDTO(beneficio)).thenReturn(beneficioDTO);
        
        // Act
        BeneficioDTO result = service.create(novoDTO);
        
        // Assert
        assertThat(result).isNotNull();
        verify(repository, times(1)).save(any(Beneficio.class));
    }
    
    @Test
    @DisplayName("Deve atualizar benefício existente")
    void deveAtualizarBeneficioExistente() {
        // Arrange
        BeneficioDTO updateDTO = new BeneficioDTO(
            1L, "Atualizado", "Nova Desc", new BigDecimal("1500.00"), true, 0L
        );
        
        when(repository.findById(1L)).thenReturn(Optional.of(beneficio));
        when(repository.save(any(Beneficio.class))).thenReturn(beneficio);
        when(mapper.toDTO(beneficio)).thenReturn(updateDTO);
        
        // Act
        BeneficioDTO result = service.update(1L, updateDTO);
        
        // Assert
        assertThat(result).isNotNull();
        verify(repository, times(1)).findById(1L);
        verify(repository, times(1)).save(any(Beneficio.class));
    }
    
    @Test
    @DisplayName("Deve deletar benefício")
    void deveDeletarBeneficio() {
        // Arrange
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);
        
        // Act
        service.delete(1L);
        
        // Assert
        verify(repository, times(1)).existsById(1L);
        verify(repository, times(1)).deleteById(1L);
    }
    
    @Test
    @DisplayName("Deve realizar transferência via EJB")
    void deveRealizarTransferenciaViaEjb() {
        // Arrange
        TransferenciaDTO dto = new TransferenciaDTO(1L, 2L, new BigDecimal("100.00"));
        doNothing().when(ejbService).transfer(1L, 2L, new BigDecimal("100.00"));
        
        // Act
        service.transfer(dto);
        
        // Assert
        verify(ejbService, times(1)).transfer(1L, 2L, new BigDecimal("100.00"));
    }
    
    @Test
    @DisplayName("Deve listar apenas benefícios ativos")
    void deveListarApenasBeneficiosAtivos() {
        // Arrange
        List<Beneficio> beneficiosAtivos = Arrays.asList(beneficio);
        when(repository.findAllAtivos()).thenReturn(beneficiosAtivos);
        when(mapper.toDTO(any(Beneficio.class))).thenReturn(beneficioDTO);
        
        // Act
        List<BeneficioDTO> result = service.findAllAtivos();
        
        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allMatch(dto -> dto.getAtivo());
        verify(repository, times(1)).findAllAtivos();
    }
}
