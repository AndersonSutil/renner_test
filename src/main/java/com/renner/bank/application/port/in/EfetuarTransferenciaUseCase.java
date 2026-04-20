package com.renner.bank.application.port.in;

import com.renner.bank.domain.Transferencia;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Porta de Entrada (Driver Port) / Use Case.
 * Define a interface primária para a ação de uma transferência que a borda externa (O Controlador REST) consumirá.
 */
public interface EfetuarTransferenciaUseCase {
    Transferencia executar(UUID contaOrigemId, UUID contaDestinoId, BigDecimal valor, String chaveIdempotencia);
}
