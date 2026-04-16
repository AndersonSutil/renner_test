package com.renner.bank.adapter.out.messaging;

import com.renner.bank.application.port.out.NotificacaoPort;
import com.renner.bank.domain.Transferencia;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AsyncNotificacaoAdapter implements NotificacaoPort {

    private static final Logger log = LoggerFactory.getLogger(AsyncNotificacaoAdapter.class);

    /**
     * @implNote Delegação extrema para execução assíncrona. 
     * Pelo springboot 3.2+/Java 21, as anotações @Async disparam nativamente em uma Virtual Thread (Project Loom).
     * Essa notificação Fire N' Forget não prende e não bloqueia a resposta 200 HTTP transacional do usuário final.
     */
    @Async
    @Override
    public void notificarTransferenciaConcluida(Transferencia transferencia) {
        log.info("🔔 [VT-BACKGROUND-MOCK] Processo de transferência concluído para ID_Transf {}. Origem -> Destino no valor de R$ {}.",
                transferencia.getId(),
                transferencia.getValor());
        
        // Simulação de "Ida custosa" a I/O, como enviar um e-mail ou AWS SQS.
        // A Virtual Thread dormirá silenciosamente e incrivelmente barata sem sobrecarregar a OS Thread primária.
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
