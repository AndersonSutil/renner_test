package com.renner.bank.adapter.in.web;

import java.math.BigDecimal;

public record SaldoResponse(
        BigDecimal saldo,
        String clienteNome
) {
}
