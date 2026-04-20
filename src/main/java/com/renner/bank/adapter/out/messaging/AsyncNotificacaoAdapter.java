package com.renner.bank.adapter.out.messaging;

import com.renner.bank.application.port.out.NotificacaoPort;
import com.renner.bank.domain.Transferencia;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class AsyncNotificacaoAdapter implements NotificacaoPort {

    private static final Logger log = LoggerFactory.getLogger(AsyncNotificacaoAdapter.class);
    private final RestClient restClient;
    private final String webhookUrl;

    public AsyncNotificacaoAdapter(@Value("${app.webhook.url}") String webhookUrl) {
        this.restClient = RestClient.create();
        this.webhookUrl = webhookUrl;
    }

    @Async
    @Override
    public void notificarTransferenciaConcluida(Transferencia transferencia) {
        log.info("🚀 [WEBHOOK] Iniciando disparo de evento de transferência para o receiver: {}.", transferencia.getId());

        try {
            restClient.post()
                    .uri(webhookUrl)
                    .body(new NotificationPayload(
                            transferencia.getId().toString(),
                            transferencia.getContaOrigem().getClienteNome(),
                            transferencia.getContaDestino().getId().toString(),
                            transferencia.getContaDestino().getClienteNome(),
                            transferencia.getValor().toString(),
                            java.time.LocalDateTime.now().toString()
                    ))
                    .retrieve()
                    .toBodilessEntity();

            log.info("✅ [WEBHOOK] Notificação enviada com sucesso para {}", webhookUrl);
        } catch (Exception e) {
            log.error("❌ [WEBHOOK] Falha ao enviar notificação para {}: {}", webhookUrl, e.getMessage());
        }
    }

    private record NotificationPayload(
            String id,
            String de,
            String paraId,
            String paraNome,
            String valor,
            String dataHora
    ) {
    }
}
