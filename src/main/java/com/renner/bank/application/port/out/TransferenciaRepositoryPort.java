package com.renner.bank.application.port.out;

import com.renner.bank.domain.Transferencia;

/**
 * Porta de Saída (Driven Port).
 * Para registrar de fato o histórico final da transferência.
 */
public interface TransferenciaRepositoryPort {
    Transferencia salvar(Transferencia transferencia);
}
