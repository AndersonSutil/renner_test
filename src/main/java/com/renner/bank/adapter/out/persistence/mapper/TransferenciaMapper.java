package com.renner.bank.adapter.out.persistence.mapper;

import com.renner.bank.adapter.out.persistence.entity.TransferenciaEntity;
import com.renner.bank.domain.Transferencia;
import org.springframework.stereotype.Component;

@Component
public class TransferenciaMapper {

    private final ContaMapper contaMapper;

    public TransferenciaMapper(ContaMapper contaMapper) { 
        this.contaMapper = contaMapper; 
    }

    public TransferenciaEntity toEntity(Transferencia domain) {
        if (domain == null) return null;
        TransferenciaEntity entity = new TransferenciaEntity();
        entity.setId(domain.getId());
        entity.setContaOrigem(contaMapper.toEntity(domain.getContaOrigem()));
        entity.setContaDestino(contaMapper.toEntity(domain.getContaDestino()));
        entity.setValor(domain.getValor());
        entity.setDataHora(domain.getDataHora());
        return entity;
    }
}
