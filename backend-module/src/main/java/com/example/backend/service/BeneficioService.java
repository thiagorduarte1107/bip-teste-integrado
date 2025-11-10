package com.example.backend.service;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.example.ejb.entity.Beneficio;
import com.example.backend.exception.business.BeneficioNaoEncontradoException;
import com.example.backend.mapper.BeneficioMapper;
import com.example.backend.repository.BeneficioRepository;
import com.example.ejb.BeneficioEjbService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class BeneficioService {
    
    private final BeneficioRepository repository;
    private final BeneficioMapper mapper;
    private final BeneficioEjbService ejbService;
    
    public BeneficioService(BeneficioRepository repository, 
                           BeneficioMapper mapper,
                           BeneficioEjbService ejbService) {
        this.repository = repository;
        this.mapper = mapper;
        this.ejbService = ejbService;
    }
    
    public List<BeneficioDTO> findAll() {
        return repository.findAll().stream()
            .map(mapper::toDTO)
            .collect(Collectors.toList());
    }
    
    public List<BeneficioDTO> findAllAtivos() {
        return repository.findAllAtivos().stream()
            .map(mapper::toDTO)
            .collect(Collectors.toList());
    }
    
    public BeneficioDTO findById(Long id) {
        Beneficio entity = repository.findById(id)
            .orElseThrow(() -> new BeneficioNaoEncontradoException(id));
        return mapper.toDTO(entity);
    }
    
    @Transactional
    public BeneficioDTO create(BeneficioDTO dto) {
        Beneficio entity = mapper.toEntity(dto);
        Beneficio saved = repository.save(entity);
        return mapper.toDTO(saved);
    }
    
    @Transactional
    public BeneficioDTO update(Long id, BeneficioDTO dto) {
        Beneficio entity = repository.findById(id)
            .orElseThrow(() -> new BeneficioNaoEncontradoException(id));
        
        mapper.updateEntity(dto, entity);
        Beneficio updated = repository.save(entity);
        return mapper.toDTO(updated);
    }
    
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new BeneficioNaoEncontradoException(id);
        }
        repository.deleteById(id);
    }
    
    @Transactional
    public void softDelete(Long id) {
        Beneficio entity = repository.findById(id)
            .orElseThrow(() -> new BeneficioNaoEncontradoException(id));
        entity.setAtivo(false);
        repository.save(entity);
    }
    
    @Transactional
    public void transfer(TransferenciaDTO dto) {
        ejbService.transfer(dto.getFromId(), dto.getToId(), dto.getAmount());
    }
}
