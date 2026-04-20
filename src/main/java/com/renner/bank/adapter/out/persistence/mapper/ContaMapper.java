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

        // Recria a entidade garantindo o repasse da Versão pelo construtor interno
        return new Conta(entity.getId(), entity.getClienteNome(), entity.getSaldo(), entity.getVersion());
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
