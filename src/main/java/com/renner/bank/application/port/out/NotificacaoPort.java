package com.renner.bank.application.port.out;

import com.renner.bank.domain.Transferencia;

/**
 * Porta de Saída (Driven Port) para mensageria / notificação ao usuário.
 */
public interface NotificacaoPort {
    void notificarTransferenciaConcluida(Transferencia transferencia);
}
