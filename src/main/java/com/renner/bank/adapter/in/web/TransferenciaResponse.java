package com.renner.bank.adapter.in.web;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransferenciaResponse(
        UUID idTransferenciaAprovada,
        BigDecimal valorTotalProcessado,
        LocalDateTime momentoDoComprovante
) {
}
