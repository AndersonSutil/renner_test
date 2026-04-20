package com.renner.notification.receiver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v1")
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);
    
    // Mapa de SseEmitters por ContaID para enviar notificações em tempo real para o navegador
    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    @PostMapping("/webhook/receive")
    public void receive(@RequestBody NotificationPayload payload) {
        log.info("📥 [RECEIVER] Webhook recebido! Transferência {} de {} para {}", 
                payload.id(), payload.de(), payload.paraNome());
        
        SseEmitter emitter = emitters.get(payload.paraId());
        if (emitter != null) {
            try {
                emitter.send(payload);
                log.info("📱 [RECEIVER] Notificação enviada para o dispositivo do usuário {}", payload.paraNome());
            } catch (Exception e) {
                emitters.remove(payload.paraId());
                log.error("⚠️ [RECEIVER] Falha ao enviar notificação SSE: {}", e.getMessage());
            }
        } else {
            log.warn("⚠️ [RECEIVER] Usuário {} não está conectado/logado no simulador.", payload.paraNome());
        }
    }

    @GetMapping("/notifications/stream/{clientId}")
    public SseEmitter stream(@PathVariable String clientId) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        this.emitters.put(clientId, emitter);
        
        emitter.onCompletion(() -> this.emitters.remove(clientId));
        emitter.onTimeout(() -> this.emitters.remove(clientId));
        
        log.info("🔌 [RECEIVER] Novo dispositivo conectado ao stream (ID: {})", clientId);
        return emitter;
    }

    public record NotificationPayload(
            String id,
            String de,
            String paraId,
            String paraNome,
            String valor,
            String dataHora
    ) {}
}
