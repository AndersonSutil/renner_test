package com.renner.bank.application.port.in;

import com.renner.bank.domain.Conta;

import java.util.UUID;

/**
 * Porta de Entrada (Driver Port) / Use Case.
 * Usada por controladores REST para a simples visualização e leitura de dados de uma conta,
 * sem transação de escrita ou modificação.
 */
public interface ConsultarContaUseCase {
    Conta consultar(UUID contaId);
}
