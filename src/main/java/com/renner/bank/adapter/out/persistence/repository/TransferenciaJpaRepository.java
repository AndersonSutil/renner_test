package com.renner.bank.adapter.out.persistence.repository;

import com.renner.bank.adapter.out.persistence.entity.TransferenciaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface TransferenciaJpaRepository extends JpaRepository<TransferenciaEntity, UUID> {
}
