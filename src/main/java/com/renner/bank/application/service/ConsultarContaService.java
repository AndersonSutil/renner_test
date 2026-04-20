package com.renner.bank.application.service;

import com.renner.bank.application.port.in.ConsultarContaUseCase;
import com.renner.bank.application.port.out.ContaRepositoryPort;
import com.renner.bank.domain.Conta;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ConsultarContaService implements ConsultarContaUseCase {

    private final ContaRepositoryPort contaRepository;

    public ConsultarContaService(ContaRepositoryPort contaRepository) {
        this.contaRepository = contaRepository;
    }

    @Override
    public Conta consultar(UUID contaId) {
        return contaRepository.buscarPorId(contaId)
                .orElseThrow(() -> new IllegalArgumentException("Conta com ID fornecido não encontrada no sistema."));
    }
}
