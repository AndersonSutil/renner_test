package com.renner.bank.adapter.out.persistence.repository;

import com.renner.bank.adapter.out.persistence.entity.ContaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

public interface ContaJpaRepository extends JpaRepository<ContaEntity, UUID> {
    
    /**
     * @implNote Implementa O Pessimistic Write Lock. A thread Java envia no PostgreSQL
     * um "SELECT ... FOR UPDATE". Outras Virtual Threads tentando buscar essa mesma conta 
     * ficarão em bloqueio I/O enxuto esperando a transação anterior finalizar (Commit/Rollback).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM ContaEntity c WHERE c.id = :id")
    Optional<ContaEntity> findByIdWithPessimisticLock(@Param("id") UUID id);
}
