package com.renner.bank.application.service;

import com.renner.bank.application.port.out.NotificacaoPort;
import com.renner.bank.domain.TransferenciaConcluidaEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class TransferenciaNotificationListener {

    private final NotificacaoPort notificacaoPort;

    public TransferenciaNotificationListener(NotificacaoPort notificacaoPort) {
        this.notificacaoPort = notificacaoPort;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(TransferenciaConcluidaEvent event) {
        notificacaoPort.notificarTransferenciaConcluida(event.transferencia());
    }
}
