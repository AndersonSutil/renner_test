package com.renner.bank.adapter.out.persistence;

import com.renner.bank.adapter.out.persistence.mapper.ContaMapper;
import com.renner.bank.adapter.out.persistence.repository.ContaJpaRepository;
import com.renner.bank.application.port.out.ContaRepositoryPort;
import com.renner.bank.domain.Conta;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * Persistense Adapter: Age acoplando o Spring Data (Infra) com as Portas Hexagonais.
 */
@Service
public class ContaPersistenceAdapter implements ContaRepositoryPort {

    private final ContaJpaRepository repository;
    private final ContaMapper mapper;

    public ContaPersistenceAdapter(ContaJpaRepository repository, ContaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Conta> buscarPorIdComLock(UUID id) {
        // Delegação para o JpaRepository que aplica explicitamente "SELECT ... FOR UPDATE" na infra.
        return repository.findByIdWithPessimisticLock(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Conta> buscarPorId(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Conta salvar(Conta conta) {
        var savedEntity = repository.save(mapper.toEntity(conta));
        return mapper.toDomain(savedEntity);
    }
}
