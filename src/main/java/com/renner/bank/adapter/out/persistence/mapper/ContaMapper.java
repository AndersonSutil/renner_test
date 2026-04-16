package com.renner.bank.adapter.out.persistence.mapper;

import com.renner.bank.adapter.out.persistence.entity.ContaEntity;
import com.renner.bank.domain.Conta;
import org.springframework.stereotype.Component;

/**
 * Mapper manual para converter de Entity OMR (JPA) para Entidade de Domínio Pura.
 * Fundamental no DDD e Hexagonal para não poluir o modelo core.
 */
@Component
public class ContaMapper {

    public Conta toDomain(ContaEntity entity) {
        if (entity == null) return null;
        
        // Recria a entidade garantindo que o saldo atual e regras de negocio sigam intactas
        Conta conta = new Conta(entity.getId(), entity.getClienteNome(), entity.getSaldo());
        // Version tracking não é exposto via construtor principal para manter o DDD limpo, poderíamos
        // usar reflexão ou construtor protegido, mas para isolamento manteremos o JPA handling
        return conta;
    }

    public ContaEntity toEntity(Conta domain) {
        if (domain == null) return null;
        
        ContaEntity entity = new ContaEntity();
        entity.setId(domain.getId());
        entity.setClienteNome(domain.getClienteNome());
        entity.setSaldo(domain.getSaldo());
        entity.setVersion(domain.getVersion());
        return entity;
    }
}
