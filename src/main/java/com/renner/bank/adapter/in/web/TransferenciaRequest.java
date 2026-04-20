package com.renner.bank.adapter.in.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferenciaRequest(
        @NotNull(message = "O ID da conta origem é inteiramente obrigatório na rede REST.") UUID origemId,
        @NotNull(message = "O ID da conta destino não pode ser nulo.") UUID destinoId,
        @NotNull(message = "O valor financeiro é requerido.")
        @DecimalMin(value = "0.01", message = "É vedada tentativa de transferência nula ou negativa. Insira o mínimo de 0.01 em transição.")
        BigDecimal valor
) {
}
