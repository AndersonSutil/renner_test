package com.renner.bank.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferenciaTest {

    @Test
    void naoDevePermitirTransferenciaParaMesmaConta() {
        Conta conta = new Conta(UUID.randomUUID(), "Origem e Destino", new BigDecimal("1000.00"));

        // Assert de Auto-Transferencia nula
        assertThrows(IllegalArgumentException.class, () ->
                new Transferencia(conta, conta, new BigDecimal("100.00"))
        );
    }

    @Test
    void deveCriarTransferenciaComSucessoGarantindoImutabilidade() {
        Conta origem = new Conta(UUID.randomUUID(), "Origem", new BigDecimal("1000.00"));
        Conta destino = new Conta(UUID.randomUUID(), "Destino", new BigDecimal("500.00"));

        Transferencia t = new Transferencia(origem, destino, new BigDecimal("200.00"));

        assertNotNull(t.getId());
        assertEquals(origem, t.getContaOrigem());
        assertEquals(destino, t.getContaDestino());
        assertEquals(new BigDecimal("200.00"), t.getValor());
        assertNotNull(t.getDataHora());
    }

    @Test
    void naoDevePermitirTransferenciaDeValorNegativoOuZero() {
        Conta origem = new Conta(UUID.randomUUID(), "Origem", new BigDecimal("100.00"));
        Conta destino = new Conta(UUID.randomUUID(), "Destino", new BigDecimal("100.00"));

        assertThrows(IllegalArgumentException.class, () ->
                new Transferencia(origem, destino, new BigDecimal("-50.00"))
        );
        assertThrows(IllegalArgumentException.class, () ->
                new Transferencia(origem, destino, BigDecimal.ZERO)
        );
    }
}
