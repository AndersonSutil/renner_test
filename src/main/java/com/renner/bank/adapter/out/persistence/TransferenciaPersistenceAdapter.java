package com.renner.bank.adapter.out.persistence;

import com.renner.bank.application.port.out.TransferenciaRepositoryPort;
import com.renner.bank.domain.Transferencia;
import com.renner.bank.adapter.out.persistence.repository.TransferenciaJpaRepository;
import com.renner.bank.adapter.out.persistence.mapper.TransferenciaMapper;
import org.springframework.stereotype.Service;

@Service
public class TransferenciaPersistenceAdapter implements TransferenciaRepositoryPort {
    
    private final TransferenciaJpaRepository repository;
    private final TransferenciaMapper mapper;

    public TransferenciaPersistenceAdapter(TransferenciaJpaRepository repository, TransferenciaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Transferencia salvar(Transferencia transferencia) {
        repository.save(mapper.toEntity(transferencia));
        return transferencia;
    }
}
