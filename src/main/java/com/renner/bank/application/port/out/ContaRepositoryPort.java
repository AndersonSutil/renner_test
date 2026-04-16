package com.renner.bank.application.port.out;

import com.renner.bank.domain.Conta;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de Saída (Driven Port).
 * O Core Domain usa este contrato para interagir com a persistência de contas,
 * sem jamais precisar saber que por trás existe um PostgreSQL ou um ORM Hibernate.
 */
public interface ContaRepositoryPort {
    
    /**
     * Busca uma conta aplicando um travamento transacional (Lock) para prevenir leituras e escritas concorrentes.
     */
    Optional<Conta> buscarPorIdComLock(UUID id);
    
    Optional<Conta> buscarPorId(UUID id);
    
    Conta salvar(Conta conta);
}
