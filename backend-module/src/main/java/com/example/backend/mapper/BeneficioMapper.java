package com.example.backend.mapper;

import com.example.backend.dto.BeneficioDTO;
import com.example.ejb.entity.Beneficio;
import org.springframework.stereotype.Component;

@Component
public class BeneficioMapper {
    
    public BeneficioDTO toDTO(Beneficio entity) {
        if (entity == null) {
            return null;
        }
        return new BeneficioDTO(
            entity.getId(),
            entity.getNome(),
            entity.getDescricao(),
            entity.getValor(),
            entity.getAtivo(),
            entity.getVersion()
        );
    }
    
    public Beneficio toEntity(BeneficioDTO dto) {
        if (dto == null) {
            return null;
        }
        Beneficio entity = new Beneficio();
        entity.setNome(dto.getNome());
        entity.setDescricao(dto.getDescricao());
        entity.setValor(dto.getValor());
        entity.setAtivo(dto.getAtivo() != null ? dto.getAtivo() : true);
        return entity;
    }
    
    public void updateEntity(BeneficioDTO dto, Beneficio entity) {
        if (dto.getNome() != null) {
            entity.setNome(dto.getNome());
        }
        if (dto.getDescricao() != null) {
            entity.setDescricao(dto.getDescricao());
        }
        if (dto.getValor() != null) {
            entity.setValor(dto.getValor());
        }
        if (dto.getAtivo() != null) {
            entity.setAtivo(dto.getAtivo());
        }
    }
}
