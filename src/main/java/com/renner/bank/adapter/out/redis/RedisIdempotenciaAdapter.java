package com.renner.bank.adapter.out.redis;

import com.renner.bank.application.port.out.IdempotenciaPort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Service
public class RedisIdempotenciaAdapter implements IdempotenciaPort {

    private final StringRedisTemplate redisTemplate;

    public RedisIdempotenciaAdapter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean isChaveNovaEValida(String chaveIdempotencia) {
        if (chaveIdempotencia == null || chaveIdempotencia.isBlank()) {
            return true; // Se não enviou, bypass idempotencia (dependendo da regra de negócio da borda)
        }
        
        // Operação Atômica Distribuída SETNX (Set If Not Exists) com TTL de 10 minutos.
        // Extremamente veloz na memória do Redis, impossibilitando duplo envio.
        Boolean success = redisTemplate.opsForValue()
            .setIfAbsent("idem:transf:" + chaveIdempotencia, "PROCESSING", Duration.ofMinutes(10));
            
        return success != null && success;
    }
}
